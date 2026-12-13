package com.example.coursework_23.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "delivery_addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String,
    val streetAddress: String,
    val apartment: String = "",
    val entrance: String = "",
    val comment: String = "",
    val isDefault: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun formatFullAddress(): String = buildString {
        append(streetAddress)
        if (apartment.isNotBlank()) append(", кв. $apartment")
        if (entrance.isNotBlank()) append(", під'їзд $entrance")
    }
}
