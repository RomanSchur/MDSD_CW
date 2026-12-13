package com.example.coursework_23.server.repository

import com.example.coursework_23.server.db.DatabaseFactory
import com.example.coursework_23.server.model.DeviceSnapshotResponse
import com.example.coursework_23.server.model.OrderAnalyticsResponse
import com.example.coursework_23.server.model.SyncAddressDto
import com.example.coursework_23.server.model.SyncDishDto
import com.example.coursework_23.server.model.SyncOrderDto
import com.example.coursework_23.server.model.SyncOrderItemDto
import com.example.coursework_23.server.model.SyncRequest
import com.example.coursework_23.server.model.SyncResponse
import java.sql.Types
import kotlin.math.roundToInt

class ServerRepository(private val dbFactory: DatabaseFactory) {

    fun syncDeviceData(request: SyncRequest): SyncResponse {
        val now = System.currentTimeMillis()
        var totalItems = 0

        dbFactory.getConnection().use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement(
                    """
                    INSERT INTO sync_devices(device_id, customer_name, last_sync_at)
                    VALUES (?, ?, ?)
                    ON CONFLICT(device_id) DO UPDATE SET
                        customer_name = excluded.customer_name,
                        last_sync_at = excluded.last_sync_at
                    """.trimIndent()
                ).use { ps ->
                    ps.setString(1, request.deviceId)
                    ps.setString(2, request.customerName)
                    ps.setLong(3, now)
                    ps.executeUpdate()
                }

                // Replace snapshot for this device transactionally to keep deletions consistent
                conn.prepareStatement("DELETE FROM server_order_items WHERE device_id = ?").use {
                    it.setString(1, request.deviceId)
                    it.executeUpdate()
                }
                conn.prepareStatement("DELETE FROM server_orders WHERE device_id = ?").use {
                    it.setString(1, request.deviceId)
                    it.executeUpdate()
                }
                conn.prepareStatement("DELETE FROM server_addresses WHERE device_id = ?").use {
                    it.setString(1, request.deviceId)
                    it.executeUpdate()
                }
                conn.prepareStatement("DELETE FROM server_dishes WHERE device_id = ?").use {
                    it.setString(1, request.deviceId)
                    it.executeUpdate()
                }

                conn.prepareStatement(
                    """
                    INSERT INTO server_addresses(
                        device_id, local_id, label, street_address, apartment, entrance, comment, is_default, updated_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent()
                ).use { ps ->
                    for (addr in request.addresses) {
                        ps.setString(1, request.deviceId)
                        ps.setLong(2, addr.id)
                        ps.setString(3, addr.label)
                        ps.setString(4, addr.streetAddress)
                        ps.setString(5, addr.apartment)
                        ps.setString(6, addr.entrance)
                        ps.setString(7, addr.comment)
                        ps.setInt(8, if (addr.isDefault) 1 else 0)
                        ps.setLong(9, addr.updatedAt)
                        ps.addBatch()
                    }
                    ps.executeBatch()
                }

                conn.prepareStatement(
                    """
                    INSERT INTO server_dishes(
                        device_id, local_id, name, category, restaurant_name, description,
                        price_uah, weight_grams, prep_time_min, calories, is_favorite, is_external_import, updated_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent()
                ).use { ps ->
                    for (dish in request.dishes) {
                        ps.setString(1, request.deviceId)
                        ps.setLong(2, dish.id)
                        ps.setString(3, dish.name)
                        ps.setString(4, dish.category)
                        ps.setString(5, dish.restaurantName)
                        ps.setString(6, dish.description)
                        ps.setDouble(7, dish.priceUah)
                        ps.setInt(8, dish.weightGrams)
                        ps.setInt(9, dish.prepTimeMin)
                        ps.setInt(10, dish.calories)
                        ps.setInt(11, if (dish.isFavorite) 1 else 0)
                        ps.setInt(12, if (dish.isExternalImport) 1 else 0)
                        ps.setLong(13, dish.updatedAt)
                        ps.addBatch()
                    }
                    ps.executeBatch()
                }

                conn.prepareStatement(
                    """
                    INSERT INTO server_orders(
                        device_id, local_id, address_id, delivery_address_text, status, promo_code,
                        subtotal_uah, discount_uah, delivery_fee_uah, total_uah, estimated_minutes, created_at, updated_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent()
                ).use { psOrder ->
                    for (order in request.orders) {
                        psOrder.setString(1, request.deviceId)
                        psOrder.setLong(2, order.id)
                        if (order.addressId != null) psOrder.setLong(3, order.addressId) else psOrder.setNull(3, Types.INTEGER)
                        psOrder.setString(4, order.deliveryAddressText)
                        psOrder.setString(5, order.status)
                        if (order.promoCode != null) psOrder.setString(6, order.promoCode) else psOrder.setNull(6, Types.VARCHAR)
                        psOrder.setDouble(7, order.subtotalUah)
                        psOrder.setDouble(8, order.discountUah)
                        psOrder.setDouble(9, order.deliveryFeeUah)
                        psOrder.setDouble(10, order.totalUah)
                        psOrder.setInt(11, order.estimatedMinutes)
                        psOrder.setLong(12, order.createdAt)
                        psOrder.setLong(13, order.updatedAt)
                        psOrder.addBatch()
                    }
                    psOrder.executeBatch()
                }

                conn.prepareStatement(
                    """
                    INSERT INTO server_order_items(
                        device_id, local_id, order_local_id, dish_local_id, dish_name, unit_price_uah, quantity
                    ) VALUES (?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent()
                ).use { psItem ->
                    for (order in request.orders) {
                        for (item in order.items) {
                            psItem.setString(1, request.deviceId)
                            psItem.setLong(2, item.id)
                            psItem.setLong(3, order.id)
                            if (item.dishId != null) psItem.setLong(4, item.dishId) else psItem.setNull(4, Types.INTEGER)
                            psItem.setString(5, item.dishName)
                            psItem.setDouble(6, item.unitPriceUah)
                            psItem.setInt(7, item.quantity)
                            psItem.addBatch()
                            totalItems++
                        }
                    }
                    psItem.executeBatch()
                }

                conn.commit()
            } catch (ex: Exception) {
                conn.rollback()
                throw ex
            }
        }

        return SyncResponse(
            status = "OK",
            deviceId = request.deviceId,
            syncedAddresses = request.addresses.size,
            syncedDishes = request.dishes.size,
            syncedOrders = request.orders.size,
            syncedOrderItems = totalItems,
            serverTimestamp = now
        )
    }

    fun getDeviceSnapshot(deviceId: String): DeviceSnapshotResponse {
        val addresses = mutableListOf<SyncAddressDto>()
        val dishes = mutableListOf<SyncDishDto>()
        val orders = getOrders(deviceId, null)

        dbFactory.getConnection().use { conn ->
            conn.prepareStatement(
                """
                SELECT local_id, label, street_address, apartment, entrance, comment, is_default, updated_at
                FROM server_addresses
                WHERE device_id = ?
                ORDER BY is_default DESC, local_id ASC
                """.trimIndent()
            ).use { ps ->
                ps.setString(1, deviceId)
                ps.executeQuery().use { rs ->
                    while (rs.next()) {
                        addresses.add(
                            SyncAddressDto(
                                id = rs.getLong("local_id"),
                                label = rs.getString("label"),
                                streetAddress = rs.getString("street_address"),
                                apartment = rs.getString("apartment"),
                                entrance = rs.getString("entrance"),
                                comment = rs.getString("comment"),
                                isDefault = rs.getInt("is_default") == 1,
                                updatedAt = rs.getLong("updated_at")
                            )
                        )
                    }
                }
            }

            conn.prepareStatement(
                """
                SELECT local_id, name, category, restaurant_name, description, price_uah,
                       weight_grams, prep_time_min, calories, is_favorite, is_external_import, updated_at
                FROM server_dishes
                WHERE device_id = ?
                ORDER BY local_id ASC
                """.trimIndent()
            ).use { ps ->
                ps.setString(1, deviceId)
                ps.executeQuery().use { rs ->
                    while (rs.next()) {
                        dishes.add(
                            SyncDishDto(
                                id = rs.getLong("local_id"),
                                name = rs.getString("name"),
                                category = rs.getString("category"),
                                restaurantName = rs.getString("restaurant_name"),
                                description = rs.getString("description"),
                                priceUah = rs.getDouble("price_uah"),
                                weightGrams = rs.getInt("weight_grams"),
                                prepTimeMin = rs.getInt("prep_time_min"),
                                calories = rs.getInt("calories"),
                                isFavorite = rs.getInt("is_favorite") == 1,
                                isExternalImport = rs.getInt("is_external_import") == 1,
                                updatedAt = rs.getLong("updated_at")
                            )
                        )
                    }
                }
            }
        }

        return DeviceSnapshotResponse(
            deviceId = deviceId,
            addresses = addresses,
            dishes = dishes,
            orders = orders,
            serverTimestamp = System.currentTimeMillis()
        )
    }

    fun getOrders(deviceId: String, statusFilter: String?): List<SyncOrderDto> {
        val orders = mutableListOf<SyncOrderDto>()
        val itemsByOrder = mutableMapOf<Long, MutableList<SyncOrderItemDto>>()

        dbFactory.getConnection().use { conn ->
            conn.prepareStatement(
                """
                SELECT local_id, order_local_id, dish_local_id, dish_name, unit_price_uah, quantity
                FROM server_order_items
                WHERE device_id = ?
                ORDER BY local_id ASC
                """.trimIndent()
            ).use { ps ->
                ps.setString(1, deviceId)
                ps.executeQuery().use { rs ->
                    while (rs.next()) {
                        val orderId = rs.getLong("order_local_id")
                        val dishIdObj = rs.getObject("dish_local_id")
                        val item = SyncOrderItemDto(
                            id = rs.getLong("local_id"),
                            orderId = orderId,
                            dishId = (dishIdObj as? Number)?.toLong(),
                            dishName = rs.getString("dish_name"),
                            unitPriceUah = rs.getDouble("unit_price_uah"),
                            quantity = rs.getInt("quantity")
                        )
                        itemsByOrder.getOrPut(orderId) { mutableListOf() }.add(item)
                    }
                }
            }

            val sql = buildString {
                append(
                    """
                    SELECT local_id, address_id, delivery_address_text, status, promo_code,
                           subtotal_uah, discount_uah, delivery_fee_uah, total_uah,
                           estimated_minutes, created_at, updated_at
                    FROM server_orders
                    WHERE device_id = ?
                    """.trimIndent()
                )
                if (!statusFilter.isNullOrBlank()) {
                    append(" AND status = ?")
                }
                append(" ORDER BY created_at DESC")
            }

            conn.prepareStatement(sql).use { ps ->
                ps.setString(1, deviceId)
                if (!statusFilter.isNullOrBlank()) {
                    ps.setString(2, statusFilter)
                }
                ps.executeQuery().use { rs ->
                    while (rs.next()) {
                        val id = rs.getLong("local_id")
                        val addrObj = rs.getObject("address_id")
                        orders.add(
                            SyncOrderDto(
                                id = id,
                                addressId = (addrObj as? Number)?.toLong(),
                                deliveryAddressText = rs.getString("delivery_address_text"),
                                status = rs.getString("status"),
                                promoCode = rs.getString("promo_code"),
                                subtotalUah = rs.getDouble("subtotal_uah"),
                                discountUah = rs.getDouble("discount_uah"),
                                deliveryFeeUah = rs.getDouble("delivery_fee_uah"),
                                totalUah = rs.getDouble("total_uah"),
                                estimatedMinutes = rs.getInt("estimated_minutes"),
                                createdAt = rs.getLong("created_at"),
                                updatedAt = rs.getLong("updated_at"),
                                items = itemsByOrder[id].orEmpty()
                            )
                        )
                    }
                }
            }
        }

        return orders
    }

    fun updateOrderStatus(deviceId: String, orderId: Long, newStatus: String): Boolean {
        dbFactory.getConnection().use { conn ->
            conn.prepareStatement(
                """
                UPDATE server_orders
                SET status = ?, updated_at = ?
                WHERE device_id = ? AND local_id = ?
                """.trimIndent()
            ).use { ps ->
                ps.setString(1, newStatus)
                ps.setLong(2, System.currentTimeMillis())
                ps.setString(3, deviceId)
                ps.setLong(4, orderId)
                return ps.executeUpdate() > 0
            }
        }
    }

    fun getAnalytics(deviceId: String): OrderAnalyticsResponse {
        var totalOrders = 0
        var activeOrders = 0
        var deliveredOrders = 0
        var cancelledOrders = 0
        var totalSpent = 0.0
        var avgCheck = 0.0
        var totalDiscount = 0.0
        var topDish = "Немає даних"

        dbFactory.getConnection().use { conn ->
            conn.prepareStatement(
                """
                SELECT
                    COUNT(*) AS total_orders,
                    SUM(CASE WHEN status IN ('NEW', 'PREPARING', 'DELIVERING') THEN 1 ELSE 0 END) AS active_orders,
                    SUM(CASE WHEN status = 'DELIVERED' THEN 1 ELSE 0 END) AS delivered_orders,
                    SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_orders,
                    COALESCE(SUM(CASE WHEN status != 'CANCELLED' THEN total_uah ELSE 0 END), 0.0) AS total_spent,
                    COALESCE(AVG(CASE WHEN status != 'CANCELLED' THEN total_uah END), 0.0) AS avg_check,
                    COALESCE(SUM(CASE WHEN status != 'CANCELLED' THEN discount_uah ELSE 0 END), 0.0) AS total_discount
                FROM server_orders
                WHERE device_id = ?
                """.trimIndent()
            ).use { ps ->
                ps.setString(1, deviceId)
                ps.executeQuery().use { rs ->
                    if (rs.next()) {
                        totalOrders = rs.getInt("total_orders")
                        activeOrders = rs.getInt("active_orders")
                        deliveredOrders = rs.getInt("delivered_orders")
                        cancelledOrders = rs.getInt("cancelled_orders")
                        totalSpent = round2(rs.getDouble("total_spent"))
                        avgCheck = round2(rs.getDouble("avg_check"))
                        totalDiscount = round2(rs.getDouble("total_discount"))
                    }
                }
            }

            conn.prepareStatement(
                """
                SELECT oi.dish_name, SUM(oi.quantity) AS qty_sum
                FROM server_order_items oi
                INNER JOIN server_orders o
                    ON oi.device_id = o.device_id AND oi.order_local_id = o.local_id
                WHERE oi.device_id = ? AND o.status != 'CANCELLED'
                GROUP BY oi.dish_name
                ORDER BY qty_sum DESC, oi.dish_name ASC
                LIMIT 1
                """.trimIndent()
            ).use { ps ->
                ps.setString(1, deviceId)
                ps.executeQuery().use { rs ->
                    if (rs.next()) {
                        topDish = rs.getString("dish_name")
                    }
                }
            }
        }

        return OrderAnalyticsResponse(
            deviceId = deviceId,
            totalOrders = totalOrders,
            activeOrders = activeOrders,
            deliveredOrders = deliveredOrders,
            cancelledOrders = cancelledOrders,
            totalSpentUah = totalSpent,
            averageCheckUah = avgCheck,
            totalDiscountSavedUah = totalDiscount,
            topDishName = topDish,
            serverTimestamp = System.currentTimeMillis()
        )
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
