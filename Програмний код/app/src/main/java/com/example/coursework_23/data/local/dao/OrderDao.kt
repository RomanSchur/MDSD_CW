package com.example.coursework_23.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.coursework_23.data.local.entity.LocalOrderStats
import com.example.coursework_23.data.local.entity.OrderEntity
import com.example.coursework_23.data.local.entity.OrderItemEntity
import com.example.coursework_23.data.local.entity.OrderWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeOrdersWithItems(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    suspend fun getOrdersWithItemsOnce(): List<OrderWithItems>

    @Query(
        """
        SELECT
            COUNT(*) AS totalOrders,
            COALESCE(SUM(CASE WHEN status IN ('NEW', 'PREPARING', 'DELIVERING') THEN 1 ELSE 0 END), 0) AS activeOrders,
            COALESCE(SUM(CASE WHEN status != 'CANCELLED' THEN totalUah ELSE 0 END), 0.0) AS totalSpentUah,
            COALESCE(AVG(CASE WHEN status != 'CANCELLED' THEN totalUah END), 0.0) AS averageCheckUah
        FROM orders
        """
    )
    fun observeOrderStats(): Flow<LocalOrderStats>

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Transaction
    suspend fun createOrderWithItems(order: OrderEntity, items: List<OrderItemEntity>): Long {
        val newOrderId = insertOrder(order)
        val linkedItems = items.map { it.copy(orderId = newOrderId) }
        insertOrderItems(linkedItems)
        return newOrderId
    }

    @Query("UPDATE orders SET status = :newStatus, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, newStatus: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)
}
