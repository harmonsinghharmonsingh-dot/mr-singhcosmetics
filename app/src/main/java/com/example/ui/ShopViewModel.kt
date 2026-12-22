package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BundledImages
import com.example.data.CartItem
import com.example.data.CosmeticCategories
import com.example.data.CosmeticProduct
import com.example.data.CosmeticsRepository
import com.example.data.CustomerOrder
import com.example.data.OrderWithItems
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    STOREFRONT,
    BAG,
    ORDER_CONFIRMED,
    ADMIN
}

enum class AdminTab {
    ORDERS,
    PUBLISH
}

data class StorefrontUiState(
    val products: List<CosmeticProduct> = emptyList(),
    val filteredProducts: List<CosmeticProduct> = emptyList(),
    val selectedCategory: String = CosmeticCategories.ALL,
    val orders: List<OrderWithItems> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val currentScreen: AppScreen = AppScreen.STOREFRONT,
    val adminTab: AdminTab = AdminTab.ORDERS,
    val showPasswordDialog: Boolean = false,
    val passwordError: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val selectedProduct: CosmeticProduct? = null,
    val confirmedOrder: CustomerOrder? = null,
    val feedbackMessage: String? = null
) {
    val cartItemCount: Int get() = cart.sumOf { it.quantity }
    val cartSubtotalCents: Long get() = cart.sumOf { it.lineTotalCents }
    val pendingOrderCount: Int get() = orders.count { it.order.status == "Pending" }
}

private data class LocalNavState(
    val selectedCategory: String = CosmeticCategories.ALL,
    val cart: List<CartItem> = emptyList(),
    val currentScreen: AppScreen = AppScreen.STOREFRONT,
    val adminTab: AdminTab = AdminTab.ORDERS,
    val showPasswordDialog: Boolean = false,
    val passwordError: Boolean = false,
    val isAdminUnlocked: Boolean = false,
    val selectedProduct: CosmeticProduct? = null,
    val confirmedOrder: CustomerOrder? = null,
    val feedbackMessage: String? = null
)

class ShopViewModel(
    private val repository: CosmeticsRepository
) : ViewModel() {

    private val localState = MutableStateFlow(LocalNavState())

    val uiState: StateFlow<StorefrontUiState> = combine(
        repository.products,
        repository.orders,
        localState
    ) { products, orders, nav ->
        val filtered = if (nav.selectedCategory == CosmeticCategories.ALL) {
            products
        } else {
            products.filter { it.category.equals(nav.selectedCategory, ignoreCase = true) }
        }
        StorefrontUiState(
            products = products,
            filteredProducts = filtered,
            selectedCategory = nav.selectedCategory,
            orders = orders,
            cart = nav.cart,
            currentScreen = nav.currentScreen,
            adminTab = nav.adminTab,
            showPasswordDialog = nav.showPasswordDialog,
            passwordError = nav.passwordError,
            isAdminUnlocked = nav.isAdminUnlocked,
            selectedProduct = nav.selectedProduct,
            confirmedOrder = nav.confirmedOrder,
            feedbackMessage = nav.feedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StorefrontUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeedCatalog()
        }
    }

    fun selectCategory(category: String) {
        localState.update { it.copy(selectedCategory = category) }
    }

    fun openProductDetail(product: CosmeticProduct) {
        localState.update { it.copy(selectedProduct = product) }
    }

    fun closeProductDetail() {
        localState.update { it.copy(selectedProduct = null) }
    }

    fun addToCart(product: CosmeticProduct, quantity: Int = 1) {
        localState.update { state ->
            val existing = state.cart.find { it.product.id == product.id }
            val updatedCart = if (existing != null) {
                state.cart.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it
                }
            } else {
                state.cart + CartItem(product = product, quantity = quantity)
            }
            state.copy(
                cart = updatedCart,
                selectedProduct = null,
                feedbackMessage = "Added ${product.title} to bag"
            )
        }
    }

    fun buyNow(product: CosmeticProduct, quantity: Int = 1) {
        localState.update { state ->
            val existing = state.cart.find { it.product.id == product.id }
            val updatedCart = if (existing != null) {
                state.cart.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it
                }
            } else {
                state.cart + CartItem(product = product, quantity = quantity)
            }
            state.copy(
                cart = updatedCart,
                selectedProduct = null,
                currentScreen = AppScreen.BAG
            )
        }
    }

    fun updateCartQuantity(productId: Long, delta: Int) {
        localState.update { state ->
            val updated = state.cart.mapNotNull { item ->
                if (item.product.id != productId) {
                    item
                } else {
                    val newQty = item.quantity + delta
                    if (newQty <= 0) null else item.copy(quantity = newQty)
                }
            }
            state.copy(cart = updated)
        }
    }

    fun removeFromCart(productId: Long) {
        localState.update { state ->
            state.copy(cart = state.cart.filterNot { it.product.id == productId })
        }
    }

    fun navigateToBag() {
        localState.update { it.copy(currentScreen = AppScreen.BAG) }
    }

    fun navigateBackToStorefront() {
        localState.update {
            it.copy(
                currentScreen = AppScreen.STOREFRONT,
                confirmedOrder = null
            )
        }
    }

    fun onAdminIconClicked() {
        localState.update { state ->
            if (state.isAdminUnlocked) {
                state.copy(currentScreen = AppScreen.ADMIN)
            } else {
                state.copy(showPasswordDialog = true, passwordError = false)
            }
        }
    }

    fun dismissPasswordDialog() {
        localState.update { it.copy(showPasswordDialog = false, passwordError = false) }
    }

    fun clearPasswordError() {
        localState.update { it.copy(passwordError = false) }
    }

    fun verifyAdminPassword(enteredPassword: String): Boolean {
        val isMatch = enteredPassword.trim() == ADMIN_PASSWORD
        localState.update { state ->
            if (isMatch) {
                state.copy(
                    isAdminUnlocked = true,
                    showPasswordDialog = false,
                    passwordError = false,
                    currentScreen = AppScreen.ADMIN,
                    adminTab = AdminTab.ORDERS
                )
            } else {
                state.copy(passwordError = true)
            }
        }
        return isMatch
    }

    fun lockAndExitAdmin() {
        localState.update {
            it.copy(
                isAdminUnlocked = false,
                currentScreen = AppScreen.STOREFRONT,
                feedbackMessage = "Admin session locked"
            )
        }
    }

    fun selectAdminTab(tab: AdminTab) {
        localState.update { it.copy(adminTab = tab) }
    }

    fun placeOrder(
        customerName: String,
        phone: String,
        addressLine: String,
        city: String,
        postalCode: String,
        deliveryNotes: String
    ) {
        val items = localState.value.cart
        if (items.isEmpty()) return
        viewModelScope.launch {
            val savedOrder = repository.placeOrder(
                customerName = customerName,
                phone = phone,
                addressLine = addressLine,
                city = city,
                postalCode = postalCode,
                deliveryNotes = deliveryNotes,
                items = items
            )
            localState.update {
                it.copy(
                    cart = emptyList(),
                    confirmedOrder = savedOrder,
                    currentScreen = AppScreen.ORDER_CONFIRMED
                )
            }
        }
    }

    fun publishCosmetic(
        context: Context,
        title: String,
        priceText: String,
        category: String,
        description: String,
        pickedImageUri: Uri?,
        presetImageRef: String?,
        onComplete: (Boolean, String) -> Unit
    ) {
        val trimmedTitle = title.trim()
        val parsedPrice = priceText.trim().replace(",", "").toDoubleOrNull()
        val priceCents = if (parsedPrice != null && parsedPrice > 0.0) {
            Math.round(parsedPrice * 100.0)
        } else {
            null
        }

        if (trimmedTitle.isEmpty()) {
            onComplete(false, "Please enter a product title.")
            return
        }
        if (priceCents == null || priceCents <= 0L) {
            onComplete(false, "Please enter a valid price greater than 0.")
            return
        }
        if (pickedImageUri == null && presetImageRef.isNullOrBlank()) {
            onComplete(false, "Please select a product picture.")
            return
        }

        viewModelScope.launch {
            val finalImageRef = if (pickedImageUri != null) {
                repository.persistPickedImage(context, pickedImageUri)
                    ?: presetImageRef
                    ?: BundledImages.SERUM
            } else {
                presetImageRef ?: BundledImages.SERUM
            }

            repository.publishProduct(
                title = trimmedTitle,
                priceCents = priceCents,
                category = category,
                description = description,
                imageRef = finalImageRef
            )
            localState.update { it.copy(feedbackMessage = "Published \"$trimmedTitle\" to store") }
            onComplete(true, "Published!")
        }
    }

    fun updateProduct(product: CosmeticProduct, newTitle: String, newPriceText: String) {
        val trimmedTitle = newTitle.trim()
        val parsedPrice = newPriceText.trim().replace(",", "").toDoubleOrNull()
        if (trimmedTitle.isEmpty() || parsedPrice == null || parsedPrice <= 0.0) {
            localState.update { it.copy(feedbackMessage = "Please enter a valid title and price") }
            return
        }
        viewModelScope.launch {
            repository.updateProduct(
                product.copy(
                    title = trimmedTitle,
                    priceCents = Math.round(parsedPrice * 100.0)
                )
            )
            localState.update { it.copy(feedbackMessage = "Updated \"$trimmedTitle\"") }
        }
    }

    fun deleteProduct(product: CosmeticProduct) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            localState.update { state ->
                state.copy(
                    cart = state.cart.filterNot { it.product.id == product.id },
                    feedbackMessage = "Removed \"${product.title}\""
                )
            }
        }
    }

    fun updateOrderStatus(orderId: Long, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            localState.update { it.copy(feedbackMessage = "Order status set to $newStatus") }
        }
    }

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            localState.update { it.copy(feedbackMessage = "Order removed") }
        }
    }

    fun consumeFeedbackMessage() {
        localState.update { it.copy(feedbackMessage = null) }
    }

    companion object {
        private const val ADMIN_PASSWORD = "HARBAJAN SINGH"
    }
}
