package com.example.coursework_23.server

import com.example.coursework_23.server.db.DatabaseFactory
import com.example.coursework_23.server.model.ErrorResponse
import com.example.coursework_23.server.repository.ServerRepository
import com.example.coursework_23.server.routing.deliveryRoutes
import com.example.coursework_23.server.service.NotFoundException
import com.example.coursework_23.server.service.SyncService
import com.example.coursework_23.server.service.ValidationException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.gson.gson
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.routing
import org.slf4j.event.Level

fun main() {
    val port = System.getenv("SERVER_PORT")?.toIntOrNull() ?: 8080
    val dbPath = System.getenv("SERVER_DB_URL") ?: "jdbc:sqlite:smakodostavka_server.db"
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        configureDeliveryServer(dbPath)
    }.start(wait = true)
}

fun Application.configureDeliveryServer(jdbcUrl: String = "jdbc:sqlite:smakodostavka_server.db") {
    val startedAtMs = System.currentTimeMillis()
    val dbFactory = DatabaseFactory(jdbcUrl)
    dbFactory.initSchema()
    val repository = ServerRepository(dbFactory)
    val syncService = SyncService(repository)

    install(CallLogging) {
        level = Level.INFO
    }

    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Patch)
        allowMethod(HttpMethod.Delete)
    }

    install(ContentNegotiation) {
        gson {
            setPrettyPrinting()
            serializeNulls()
        }
    }

    install(StatusPages) {
        exception<ValidationException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse(error = "BAD_REQUEST", message = cause.message ?: "Помилка валідації")
            )
        }
        exception<NotFoundException> { call, cause ->
            call.respond(
                HttpStatusCode.NotFound,
                ErrorResponse(error = "NOT_FOUND", message = cause.message ?: "Ресурс не знайдено")
            )
        }
        exception<Throwable> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse(error = "INTERNAL_ERROR", message = cause.message ?: "Внутрішня помилка сервера")
            )
        }
    }

    routing {
        deliveryRoutes(
            syncService = syncService,
            dbFactory = dbFactory,
            startedAtMs = startedAtMs
        )
    }
}
