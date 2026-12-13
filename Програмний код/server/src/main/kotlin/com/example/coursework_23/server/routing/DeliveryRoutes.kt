package com.example.coursework_23.server.routing

import com.example.coursework_23.server.db.DatabaseFactory
import com.example.coursework_23.server.model.HealthResponse
import com.example.coursework_23.server.model.SyncRequest
import com.example.coursework_23.server.model.UpdateOrderStatusRequest
import com.example.coursework_23.server.service.SyncService
import com.example.coursework_23.server.service.ValidationException
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.deliveryRoutes(
    syncService: SyncService,
    dbFactory: DatabaseFactory,
    startedAtMs: Long
) {
    route("/api") {
        get("/health") {
            val dbOk = dbFactory.isHealthy()
            val statusCode = if (dbOk) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable
            call.respond(
                statusCode,
                HealthResponse(
                    status = if (dbOk) "UP" else "DEGRADED",
                    service = "SmakoDostavka Ktor Server",
                    database = if (dbOk) "SQLite OK" else "SQLite ERROR",
                    uptimeMs = System.currentTimeMillis() - startedAtMs,
                    timestamp = System.currentTimeMillis()
                )
            )
        }

        post("/sync") {
            val request = call.receive<SyncRequest>()
            val response = syncService.sync(request)
            call.respond(HttpStatusCode.OK, response)
        }

        get("/sync/{deviceId}") {
            val deviceId = call.parameters["deviceId"].orEmpty()
            val snapshot = syncService.getSnapshot(deviceId)
            call.respond(HttpStatusCode.OK, snapshot)
        }

        get("/orders/{deviceId}") {
            val deviceId = call.parameters["deviceId"].orEmpty()
            val statusFilter = call.request.queryParameters["status"]
            val orders = syncService.getOrders(deviceId, statusFilter)
            call.respond(HttpStatusCode.OK, orders)
        }

        patch("/orders/{deviceId}/{orderId}/status") {
            val deviceId = call.parameters["deviceId"].orEmpty()
            val orderId = call.parameters["orderId"]?.toLongOrNull()
                ?: throw ValidationException("Некоректний числовий ідентифікатор замовлення")
            val body = call.receive<UpdateOrderStatusRequest>()
            syncService.updateOrderStatus(deviceId, orderId, body.status)
            call.respond(
                HttpStatusCode.OK,
                mapOf(
                    "status" to "UPDATED",
                    "orderId" to orderId,
                    "newStatus" to body.status
                )
            )
        }

        get("/analytics/{deviceId}") {
            val deviceId = call.parameters["deviceId"].orEmpty()
            val analytics = syncService.getAnalytics(deviceId)
            call.respond(HttpStatusCode.OK, analytics)
        }
    }
}
