package com.example.coursework_23.server.db

import java.sql.Connection
import java.sql.DriverManager

class DatabaseFactory(private val jdbcUrl: String = "jdbc:sqlite:smakodostavka_server.db") {

    fun getConnection(): Connection {
        val connection = DriverManager.getConnection(jdbcUrl)
        connection.createStatement().use { stmt ->
            stmt.execute("PRAGMA foreign_keys = ON;")
            stmt.execute("PRAGMA journal_mode = WAL;")
        }
        return connection
    }

    fun initSchema() {
        getConnection().use { conn ->
            conn.createStatement().use { stmt ->
                stmt.execute(
                    """
                    CREATE TABLE IF NOT EXISTS sync_devices (
                        device_id TEXT PRIMARY KEY,
                        customer_name TEXT NOT NULL DEFAULT '',
                        last_sync_at INTEGER NOT NULL
                    );
                    """.trimIndent()
                )
                stmt.execute(
                    """
                    CREATE TABLE IF NOT EXISTS server_addresses (
                        device_id TEXT NOT NULL,
                        local_id INTEGER NOT NULL,
                        label TEXT NOT NULL,
                        street_address TEXT NOT NULL,
                        apartment TEXT NOT NULL DEFAULT '',
                        entrance TEXT NOT NULL DEFAULT '',
                        comment TEXT NOT NULL DEFAULT '',
                        is_default INTEGER NOT NULL DEFAULT 0,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY (device_id, local_id),
                        FOREIGN KEY (device_id) REFERENCES sync_devices(device_id) ON DELETE CASCADE
                    );
                    """.trimIndent()
                )
                stmt.execute(
                    """
                    CREATE TABLE IF NOT EXISTS server_dishes (
                        device_id TEXT NOT NULL,
                        local_id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        restaurant_name TEXT NOT NULL,
                        description TEXT NOT NULL,
                        price_uah REAL NOT NULL,
                        weight_grams INTEGER NOT NULL,
                        prep_time_min INTEGER NOT NULL,
                        calories INTEGER NOT NULL,
                        is_favorite INTEGER NOT NULL DEFAULT 0,
                        is_external_import INTEGER NOT NULL DEFAULT 0,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY (device_id, local_id),
                        FOREIGN KEY (device_id) REFERENCES sync_devices(device_id) ON DELETE CASCADE
                    );
                    """.trimIndent()
                )
                stmt.execute(
                    """
                    CREATE TABLE IF NOT EXISTS server_orders (
                        device_id TEXT NOT NULL,
                        local_id INTEGER NOT NULL,
                        address_id INTEGER,
                        delivery_address_text TEXT NOT NULL,
                        status TEXT NOT NULL,
                        promo_code TEXT,
                        subtotal_uah REAL NOT NULL,
                        discount_uah REAL NOT NULL,
                        delivery_fee_uah REAL NOT NULL,
                        total_uah REAL NOT NULL,
                        estimated_minutes INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY (device_id, local_id),
                        FOREIGN KEY (device_id) REFERENCES sync_devices(device_id) ON DELETE CASCADE
                    );
                    """.trimIndent()
                )
                stmt.execute(
                    """
                    CREATE TABLE IF NOT EXISTS server_order_items (
                        device_id TEXT NOT NULL,
                        local_id INTEGER NOT NULL,
                        order_local_id INTEGER NOT NULL,
                        dish_local_id INTEGER,
                        dish_name TEXT NOT NULL,
                        unit_price_uah REAL NOT NULL,
                        quantity INTEGER NOT NULL,
                        PRIMARY KEY (device_id, local_id),
                        FOREIGN KEY (device_id, order_local_id)
                            REFERENCES server_orders(device_id, local_id) ON DELETE CASCADE
                    );
                    """.trimIndent()
                )
            }
        }
    }

    fun isHealthy(): Boolean {
        return try {
            getConnection().use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.executeQuery("SELECT 1").use { rs -> rs.next() }
                }
            }
        } catch (_: Exception) {
            false
        }
    }
}
