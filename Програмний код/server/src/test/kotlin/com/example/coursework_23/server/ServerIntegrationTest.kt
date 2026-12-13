package com.example.coursework_23.server

import com.example.coursework_23.server.model.DeviceSnapshotResponse
import com.example.coursework_23.server.model.HealthResponse
import com.example.coursework_23.server.model.OrderAnalyticsResponse
import com.example.coursework_23.server.model.SyncAddressDto
import com.example.coursework_23.server.model.SyncDishDto
import com.example.coursework_23.server.model.SyncOrderDto
import com.example.coursework_23.server.model.SyncOrderItemDto
import com.example.coursework_23.server.model.SyncRequest
import com.example.coursework_23.server.model.SyncResponse
import com.example.coursework_23.server.model.UpdateOrderStatusRequest
import com.google.gson.Gson
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ServerIntegrationTest {

    private val gson = Gson()

    private fun withTempDb(block: (jdbcUrl: String) -> Unit) {
        val tempDir = Files.createTempDirectory("smakodostavka_test_").toFile()
        val dbFile = File(tempDir, "test_delivery.db")
        try {
            block("jdbc:sqlite:${dbFile.absolutePath}")
        } finally {
            tempDir.deleteRecursively()
        }
    }

    private fun sampleSyncRequest(deviceId: String = "device-test-01"): SyncRequest {
        val now = System.currentTimeMillis()
        return SyncRequest(
            deviceId = deviceId,
            customerName = "Роман Щур",
            addresses = listOf(
                SyncAddressDto(
                    id = 1L,
                    label = "Дім",
                    streetAddress = "вул. Політехнічна, 14",
                    apartment = "42",
                    entrance = "2",
                    comment = "Домофон 42",
                    isDefault = true,
                    updatedAt = now
                )
            ),
            dishes = listOf(
                SyncDishDto(
                    id = 10L,
                    name = "Піца Маргарита",
                    category = "Піца",
                    restaurantName = "Італійський Дворик",
                    description = "Томатний соус, моцарела, базилік",
                    priceUah = 245.0,
                    weightGrams = 480,
                    prepTimeMin = 25,
                    calories = 890,
                    isFavorite = true,
                    isExternalImport = false,
                    updatedAt = now
                )
            ),
            orders = listOf(
                SyncOrderDto(
                    id = 100L,
                    addressId = 1L,
                    deliveryAddressText = "вул. Політехнічна, 14, кв. 42",
                    status = "DELIVERED",
                    promoCode = "SMAK10",
                    subtotalUah = 490.0,
                    discountUah = 49.0,
                    deliveryFeeUah = 65.0,
                    totalUah = 506.0,
                    estimatedMinutes = 35,
                    createdAt = now - 3600_000,
                    updatedAt = now,
                    items = listOf(
                        SyncOrderItemDto(
                            id = 1001L,
                            orderId = 100L,
                            dishId = 10L,
                            dishName = "Піца Маргарита",
                            unitPriceUah = 245.0,
                            quantity = 2
                        )
                    )
                ),
                SyncOrderDto(
                    id = 101L,
                    addressId = 1L,
                    deliveryAddressText = "вул. Політехнічна, 14, кв. 42",
                    status = "NEW",
                    promoCode = null,
                    subtotalUah = 245.0,
                    discountUah = 0.0,
                    deliveryFeeUah = 65.0,
                    totalUah = 310.0,
                    estimatedMinutes = 30,
                    createdAt = now,
                    updatedAt = now,
                    items = listOf(
                        SyncOrderItemDto(
                            id = 1002L,
                            orderId = 101L,
                            dishId = 10L,
                            dishName = "Піца Маргарита",
                            unitPriceUah = 245.0,
                            quantity = 1
                        )
                    )
                )
            )
        )
    }

    @Test
    fun `health endpoint returns UP and SQLite OK`() = withTempDb { jdbcUrl ->
        testApplication {
            application { configureDeliveryServer(jdbcUrl) }
            val response = client.get("/api/health")
            assertEquals(HttpStatusCode.OK, response.status)
            val health = gson.fromJson(response.bodyAsText(), HealthResponse::class.java)
            assertEquals("UP", health.status)
            assertEquals("SQLite OK", health.database)
        }
    }

    @Test
    fun `sync and fetch snapshot roundtrip succeeds`() = withTempDb { jdbcUrl ->
        testApplication {
            application { configureDeliveryServer(jdbcUrl) }
            val syncReq = sampleSyncRequest("dev-alpha")
            val postResp = client.post("/api/sync") {
                contentType(ContentType.Application.Json)
                setBody(gson.toJson(syncReq))
            }
            assertEquals(HttpStatusCode.OK, postResp.status)
            val syncResp = gson.fromJson(postResp.bodyAsText(), SyncResponse::class.java)
            assertEquals("OK", syncResp.status)
            assertEquals(1, syncResp.syncedAddresses)
            assertEquals(1, syncResp.syncedDishes)
            assertEquals(2, syncResp.syncedOrders)
            assertEquals(2, syncResp.syncedOrderItems)

            val getResp = client.get("/api/sync/dev-alpha")
            assertEquals(HttpStatusCode.OK, getResp.status)
            val snapshot = gson.fromJson(getResp.bodyAsText(), DeviceSnapshotResponse::class.java)
            assertEquals(1, snapshot.addresses.size)
            assertEquals(2, snapshot.orders.size)
            assertEquals("Піца Маргарита", snapshot.orders.first().items.first().dishName)
        }
    }

    @Test
    fun `analytics endpoint calculates totals and top dish accurately`() = withTempDb { jdbcUrl ->
        testApplication {
            application { configureDeliveryServer(jdbcUrl) }
            client.post("/api/sync") {
                contentType(ContentType.Application.Json)
                setBody(gson.toJson(sampleSyncRequest("dev-analytics")))
            }

            val analyticsResp = client.get("/api/analytics/dev-analytics")
            assertEquals(HttpStatusCode.OK, analyticsResp.status)
            val analytics = gson.fromJson(analyticsResp.bodyAsText(), OrderAnalyticsResponse::class.java)
            assertEquals(2, analytics.totalOrders)
            assertEquals(1, analytics.activeOrders)
            assertEquals(1, analytics.deliveredOrders)
            assertEquals(0, analytics.cancelledOrders)
            assertEquals(816.0, analytics.totalSpentUah, 0.01)
            assertEquals(408.0, analytics.averageCheckUah, 0.01)
            assertEquals(49.0, analytics.totalDiscountSavedUah, 0.01)
            assertEquals("Піца Маргарита", analytics.topDishName)
        }
    }

    @Test
    fun `update order status persists new status and rejects invalid status`() = withTempDb { jdbcUrl ->
        testApplication {
            application { configureDeliveryServer(jdbcUrl) }
            client.post("/api/sync") {
                contentType(ContentType.Application.Json)
                setBody(gson.toJson(sampleSyncRequest("dev-patch")))
            }

            val patchOk = client.patch("/api/orders/dev-patch/101/status") {
                contentType(ContentType.Application.Json)
                setBody(gson.toJson(UpdateOrderStatusRequest("DELIVERING")))
            }
            assertEquals(HttpStatusCode.OK, patchOk.status)

            val ordersResp = client.get("/api/orders/dev-patch?status=DELIVERING")
            assertEquals(HttpStatusCode.OK, ordersResp.status)
            assertTrue(ordersResp.bodyAsText().contains("\"id\": 101"))

            val patchBad = client.patch("/api/orders/dev-patch/101/status") {
                contentType(ContentType.Application.Json)
                setBody(gson.toJson(UpdateOrderStatusRequest("UNKNOWN_STATUS")))
            }
            assertEquals(HttpStatusCode.BadRequest, patchBad.status)
        }
    }

    @Test
    fun `sync rejects blank deviceId with HTTP 400`() = withTempDb { jdbcUrl ->
        testApplication {
            application { configureDeliveryServer(jdbcUrl) }
            val badReq = sampleSyncRequest(deviceId = "   ")
            val resp = client.post("/api/sync") {
                contentType(ContentType.Application.Json)
                setBody(gson.toJson(badReq))
            }
            assertEquals(HttpStatusCode.BadRequest, resp.status)
        }
    }
}
