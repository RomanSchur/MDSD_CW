package com.example.coursework_23.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = AddressEntity::class,
            parentColumns = ["id"],
            childColumns = ["addressId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["addressId"]), Index(value = ["status"])]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val addressId: Long?,
    val deliveryAddressText: String,
    val status: String,
    val promoCode: String? = null,
    val subtotalUah: Double,
    val discountUah: Double,
    val deliveryFeeUah: Double,
    val totalUah: Double,
    val estimatedMinutes: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
