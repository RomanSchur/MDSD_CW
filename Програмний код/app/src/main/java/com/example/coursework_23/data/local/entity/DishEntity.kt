package com.example.coursework_23.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dishes")
data class DishEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: String,
    val restaurantName: String,
    val description: String,
    val priceUah: Double,
    val weightGrams: Int,
    val prepTimeMin: Int,
    val calories: Int,
    val isFavorite: Boolean = false,
    val isExternalImport: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
