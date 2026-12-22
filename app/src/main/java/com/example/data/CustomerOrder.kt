package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

object OrderStatus {
    const val PENDING = "Pending"
    const val CONFIRMED = "Confirmed"
    const val SHIPPED = "Shipped"
    const val DELIVERED = "Delivered"

    val all = listOf(PENDING, CONFIRMED, SHIPPED, DELIVERED)
}

@Entity(tableName = "orders")
data class CustomerOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderNumber: String,
    val customerName: String,
    val phone: String,
    val addressLine: String,
    val city: String,
    val postalCode: String,
    val deliveryNotes: String = "",
    val totalCents: Long,
    val status: String = OrderStatus.PENDING,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = CustomerOrder::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderId")]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderId: Long,
    val productId: Long,
    val productTitle: String,
    val productImageRef: String,
    val unitPriceCents: Long,
    val quantity: Int
)

data class OrderWithItems(
    @Embedded val order: CustomerOrder,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemEntity>
)

data class CartItem(
    val product: CosmeticProduct,
    val quantity: Int
) {
    val lineTotalCents: Long get() = product.priceCents * quantity
}
