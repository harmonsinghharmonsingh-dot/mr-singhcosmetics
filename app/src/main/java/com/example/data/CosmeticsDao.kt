package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CosmeticsDao {
    @Query("SELECT * FROM products ORDER BY createdAtMillis DESC")
    fun observeProducts(): Flow<List<CosmeticProduct>>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: CosmeticProduct): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<CosmeticProduct>)

    @Update
    suspend fun updateProduct(product: CosmeticProduct)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: Long)

    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeOrdersWithItems(): Flow<List<OrderWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: CustomerOrder): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Transaction
    suspend fun placeOrderTransaction(
        order: CustomerOrder,
        items: List<CartItem>
    ): Long {
        val insertedOrderId = insertOrder(order)
        val entities = items.map { cartItem ->
            OrderItemEntity(
                orderId = insertedOrderId,
                productId = cartItem.product.id,
                productTitle = cartItem.product.title,
                productImageRef = cartItem.product.imageRef,
                unitPriceCents = cartItem.product.priceCents,
                quantity = cartItem.quantity
            )
        }
        insertOrderItems(entities)
        return insertedOrderId
    }

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String)

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)
}
