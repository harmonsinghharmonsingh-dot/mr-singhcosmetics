package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class CosmeticsRepository(private val dao: CosmeticsDao) {
    val products: Flow<List<CosmeticProduct>> = dao.observeProducts()
    val orders: Flow<List<OrderWithItems>> = dao.observeOrdersWithItems()

    suspend fun ensureSeedCatalog() = withContext(Dispatchers.IO) {
        if (dao.getProductCount() == 0) {
            val now = System.currentTimeMillis()
            dao.insertProducts(
                listOf(
                    CosmeticProduct(
                        title = "Royal Oud Facial Serum",
                        priceCents = 6800L,
                        category = CosmeticCategories.SKINCARE,
                        description = "Botanical glow elixir infused with cold-pressed saffron oil and warm oud essence for silky overnight radiance.",
                        imageRef = BundledImages.SERUM,
                        createdAtMillis = now - 3000L
                    ),
                    CosmeticProduct(
                        title = "Velvet Rose Matte Lipstick",
                        priceCents = 3400L,
                        category = CosmeticCategories.LIPS,
                        description = "Weightless couture pigment with a plush cashmere-matte finish and nourishing shea butter comfort.",
                        imageRef = BundledImages.LIPSTICK,
                        createdAtMillis = now - 2000L
                    ),
                    CosmeticProduct(
                        title = "Silk Veil Pressed Compact",
                        priceCents = 5200L,
                        category = CosmeticCategories.FACE,
                        description = "Micro-milled luminous setting powder housed in an heirloom champagne gold compact mirror.",
                        imageRef = BundledImages.COMPACT,
                        createdAtMillis = now - 1000L
                    )
                )
            )
        }
    }

    suspend fun publishProduct(
        title: String,
        priceCents: Long,
        category: String,
        description: String,
        imageRef: String
    ): Long = withContext(Dispatchers.IO) {
        dao.insertProduct(
            CosmeticProduct(
                title = title.trim(),
                priceCents = priceCents,
                category = category,
                description = description.trim(),
                imageRef = imageRef,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateProduct(product: CosmeticProduct) = withContext(Dispatchers.IO) {
        dao.updateProduct(product)
    }

    suspend fun deleteProduct(productId: Long) = withContext(Dispatchers.IO) {
        dao.deleteProductById(productId)
    }

    suspend fun placeOrder(
        customerName: String,
        phone: String,
        addressLine: String,
        city: String,
        postalCode: String,
        deliveryNotes: String,
        items: List<CartItem>
    ): CustomerOrder = withContext(Dispatchers.IO) {
        val totalCents = items.sumOf { it.lineTotalCents }
        val shortCode = (1000 + (System.currentTimeMillis() % 9000)).toString()
        val order = CustomerOrder(
            orderNumber = "MS-$shortCode",
            customerName = customerName.trim(),
            phone = phone.trim(),
            addressLine = addressLine.trim(),
            city = city.trim(),
            postalCode = postalCode.trim(),
            deliveryNotes = deliveryNotes.trim(),
            totalCents = totalCents,
            status = OrderStatus.PENDING,
            createdAtMillis = System.currentTimeMillis()
        )
        val id = dao.placeOrderTransaction(order, items)
        order.copy(id = id)
    }

    suspend fun updateOrderStatus(orderId: Long, status: String) = withContext(Dispatchers.IO) {
        dao.updateOrderStatus(orderId, status)
    }

    suspend fun deleteOrder(orderId: Long) = withContext(Dispatchers.IO) {
        dao.deleteOrderById(orderId)
    }

    suspend fun persistPickedImage(context: Context, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val dir = File(context.filesDir, "product_images").apply {
                    if (!exists()) mkdirs()
                }
                val file = File(dir, "cosmetic_${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                file.absolutePath
            } catch (_: Exception) {
                null
            }
        }
}
