package com.example.coursework_23.server.service

import com.example.coursework_23.server.model.DeviceSnapshotResponse
import com.example.coursework_23.server.model.OrderAnalyticsResponse
import com.example.coursework_23.server.model.SyncOrderDto
import com.example.coursework_23.server.model.SyncRequest
import com.example.coursework_23.server.model.SyncResponse
import com.example.coursework_23.server.repository.ServerRepository

class ValidationException(message: String) : IllegalArgumentException(message)
class NotFoundException(message: String) : NoSuchElementException(message)

class SyncService(private val repository: ServerRepository) {

    private val allowedStatuses = setOf("NEW", "PREPARING", "DELIVERING", "DELIVERED", "CANCELLED")

    fun sync(request: SyncRequest): SyncResponse {
        if (request.deviceId.isBlank()) {
            throw ValidationException("Поле deviceId не може бути порожнім")
        }
        for (order in request.orders) {
            if (order.status !in allowedStatuses) {
                throw ValidationException("Неприпустимий статус замовлення: ${order.status}")
            }
            if (order.totalUah < 0.0) {
                throw ValidationException("Сума замовлення не може бути від'ємною")
            }
        }
        return repository.syncDeviceData(request)
    }

    fun getSnapshot(deviceId: String): DeviceSnapshotResponse {
        if (deviceId.isBlank()) {
            throw ValidationException("Ідентифікатор пристрою обов'язковий")
        }
        return repository.getDeviceSnapshot(deviceId)
    }

    fun getOrders(deviceId: String, statusFilter: String?): List<SyncOrderDto> {
        if (deviceId.isBlank()) {
            throw ValidationException("Ідентифікатор пристрою обов'язковий")
        }
        if (!statusFilter.isNullOrBlank() && statusFilter !in allowedStatuses) {
            throw ValidationException("Неприпустимий фільтр статусу: $statusFilter")
        }
        return repository.getOrders(deviceId, statusFilter)
    }

    fun updateOrderStatus(deviceId: String, orderId: Long, newStatus: String) {
        if (deviceId.isBlank()) {
            throw ValidationException("Ідентифікатор пристрою обов'язковий")
        }
        if (newStatus !in allowedStatuses) {
            throw ValidationException("Неприпустимий статус замовлення: $newStatus")
        }
        val updated = repository.updateOrderStatus(deviceId, orderId, newStatus)
        if (!updated) {
            throw NotFoundException("Замовлення #$orderId для пристрою $deviceId не знайдено")
        }
    }

    fun getAnalytics(deviceId: String): OrderAnalyticsResponse {
        if (deviceId.isBlank()) {
            throw ValidationException("Ідентифікатор пристрою обов'язковий")
        }
        return repository.getAnalytics(deviceId)
    }
}
