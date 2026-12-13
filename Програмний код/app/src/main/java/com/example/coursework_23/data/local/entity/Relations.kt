package com.example.coursework_23.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class CartItemWithDish(
    @Embedded val cartItem: CartItemEntity,
    @Relation(
        parentColumn = "dishId",
        entityColumn = "id"
    )
    val dish: DishEntity
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemEntity>
)

data class LocalOrderStats(
    val totalOrders: Int,
    val activeOrders: Int,
    val totalSpentUah: Double,
    val averageCheckUah: Double
)
