package com.example.coursework_23.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cart_items",
    foreignKeys = [
        ForeignKey(
            entity = DishEntity::class,
            parentColumns = ["id"],
            childColumns = ["dishId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["dishId"])]
)
data class CartItemEntity(
    @PrimaryKey
    val dishId: Long,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)
