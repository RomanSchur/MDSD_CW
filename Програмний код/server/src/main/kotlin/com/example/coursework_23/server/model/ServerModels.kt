package com.example.coursework_23.server.model

data class HealthResponse(
    val status: String,
    val service: String,
    val database: String,
    val uptimeMs: Long,
    val timestamp: Long
)

data class ErrorResponse(
    val error: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class SyncAddressDto(
    val id: Long,
    val label: String,
    val streetAddress: String,
    val apartment: String,
    val entrance: String,
    val comment: String,
    val isDefault: Boolean,
    val updatedAt: Long
)

data class SyncOrderItemDto(
    val id: Long,
    val orderId: Long,
    val dishId: Long?,
    val dishName: String,
    val unitPriceUah: Double,
    val quantity: Int
)

data class SyncOrderDto(
    val id: Long,
    val addressId: Long?,
    val deliveryAddressText: String,
    val status: String,
    val promoCode: String?,
    val subtotalUah: Double,
    val discountUah: Double,
    val deliveryFeeUah: Double,
    val totalUah: Double,
    val estimatedMinutes: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val items: List<SyncOrderItemDto> = emptyList()
)

data class SyncDishDto(
    val id: Long,
    val name: String,
    val category: String,
    val restaurantName: String,
    val description: String,
    val priceUah: Double,
    val weightGrams: Int,
    val prepTimeMin: Int,
    val calories: Int,
    val isFavorite: Boolean,
    val isExternalImport: Boolean,
    val updatedAt: Long
)

data class SyncRequest(
    val deviceId: String,
    val customerName: String = "",
    val addresses: List<SyncAddressDto> = emptyList(),
    val dishes: List<SyncDishDto> = emptyList(),
    val orders: List<SyncOrderDto> = emptyList()
)

data class SyncResponse(
    val status: String,
    val deviceId: String,
    val syncedAddresses: Int,
    val syncedDishes: Int,
    val syncedOrders: Int,
    val syncedOrderItems: Int,
    val serverTimestamp: Long
)

data class DeviceSnapshotResponse(
    val deviceId: String,
    val addresses: List<SyncAddressDto>,
    val dishes: List<SyncDishDto>,
    val orders: List<SyncOrderDto>,
    val serverTimestamp: Long
)

data class UpdateOrderStatusRequest(
    val status: String
)

data class OrderAnalyticsResponse(
    val deviceId: String,
    val totalOrders: Int,
    val activeOrders: Int,
    val deliveredOrders: Int,
    val cancelledOrders: Int,
    val totalSpentUah: Double,
    val averageCheckUah: Double,
    val totalDiscountSavedUah: Double,
    val topDishName: String,
    val serverTimestamp: Long
)
