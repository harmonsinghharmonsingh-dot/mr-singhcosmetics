package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppDatabase
import com.example.data.CosmeticsRepository
import com.example.ui.AppScreen
import com.example.ui.ShopViewModel
import com.example.ui.components.AdminPasswordDialog
import com.example.ui.components.MrSinghTopBar
import com.example.ui.components.ProductDetailSheet
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.BagCheckoutScreen
import com.example.ui.screens.OrderConfirmedScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.theme.MrSinghTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = CosmeticsRepository(database.cosmeticsDao())

        setContent {
            MrSinghTheme {
                val viewModel: ShopViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer { ShopViewModel(repository) }
                    }
                )
                MrSinghApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun MrSinghApp(viewModel: ShopViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.feedbackMessage) {
        val message = uiState.feedbackMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeFeedbackMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = uiState.currentScreen,
                label = "screen_crossfade"
            ) { screen ->
                when (screen) {
                    AppScreen.STOREFRONT -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            MrSinghTopBar(
                                cartItemCount = uiState.cartItemCount,
                                onBagClick = viewModel::navigateToBag,
                                onAdminClick = viewModel::onAdminIconClicked
                            )
                            StorefrontScreen(
                                uiState = uiState,
                                onCategorySelected = viewModel::selectCategory,
                                onProductClick = viewModel::openProductDetail,
                                onQuickAdd = { product -> viewModel.addToCart(product, 1) },
                                onOpenBag = viewModel::navigateToBag,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AppScreen.BAG -> {
                        BagCheckoutScreen(
                            cart = uiState.cart,
                            subtotalCents = uiState.cartSubtotalCents,
                            onBack = viewModel::navigateBackToStorefront,
                            onUpdateQuantity = viewModel::updateCartQuantity,
                            onRemoveItem = viewModel::removeFromCart,
                            onPlaceOrder = viewModel::placeOrder
                        )
                    }

                    AppScreen.ORDER_CONFIRMED -> {
                        val order = uiState.confirmedOrder
                        if (order != null) {
                            OrderConfirmedScreen(
                                order = order,
                                onContinueShopping = viewModel::navigateBackToStorefront
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                viewModel.navigateBackToStorefront()
                            }
                        }
                    }

                    AppScreen.ADMIN -> {
                        AdminScreen(
                            activeTab = uiState.adminTab,
                            orders = uiState.orders,
                            products = uiState.products,
                            pendingOrderCount = uiState.pendingOrderCount,
                            onBack = viewModel::navigateBackToStorefront,
                            onLockAdmin = viewModel::lockAndExitAdmin,
                            onSelectTab = viewModel::selectAdminTab,
                            onUpdateOrderStatus = viewModel::updateOrderStatus,
                            onDeleteOrder = viewModel::deleteOrder,
                            onPublishCosmetic = { title, price, category, desc, uri, preset, done ->
                                viewModel.publishCosmetic(
                                    context = context,
                                    title = title,
                                    priceText = price,
                                    category = category,
                                    description = desc,
                                    pickedImageUri = uri,
                                    presetImageRef = preset,
                                    onComplete = done
                                )
                            },
                            onUpdateProduct = viewModel::updateProduct,
                            onDeleteProduct = viewModel::deleteProduct
                        )
                    }
                }
            }
        }
    }

    if (uiState.showPasswordDialog) {
        AdminPasswordDialog(
            isError = uiState.passwordError,
            onDismiss = viewModel::dismissPasswordDialog,
            onPasswordChange = viewModel::clearPasswordError,
            onSubmit = { entered -> viewModel.verifyAdminPassword(entered) }
        )
    }

    uiState.selectedProduct?.let { product ->
        ProductDetailSheet(
            product = product,
            onDismiss = viewModel::closeProductDetail,
            onAddToBag = { qty -> viewModel.addToCart(product, qty) },
            onBuyNow = { qty -> viewModel.buyNow(product, qty) }
        )
    }
}
