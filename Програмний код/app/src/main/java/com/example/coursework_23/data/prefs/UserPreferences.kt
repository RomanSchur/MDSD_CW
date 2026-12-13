package com.example.coursework_23.data.prefs

import android.content.Context
import java.util.UUID

data class UserProfilePrefs(
    val deviceId: String,
    val customerName: String,
    val customerPhone: String,
    val serverBaseUrl: String,
    val autoSyncEnabled: Boolean,
    val lastSyncTimestamp: Long
)

class UserPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): UserProfilePrefs {
        val deviceId = prefs.getString(KEY_DEVICE_ID, null) ?: run {
            val generated = "android-${UUID.randomUUID().toString().take(8)}"
            prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
            generated
        }
        return UserProfilePrefs(
            deviceId = deviceId,
            customerName = prefs.getString(KEY_NAME, "Щур Роман") ?: "Щур Роман",
            customerPhone = prefs.getString(KEY_PHONE, "+380 67 123 45 67") ?: "+380 67 123 45 67",
            serverBaseUrl = prefs.getString(KEY_SERVER_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL,
            autoSyncEnabled = prefs.getBoolean(KEY_AUTO_SYNC, true),
            lastSyncTimestamp = prefs.getLong(KEY_LAST_SYNC, 0L)
        )
    }

    fun saveProfile(name: String, phone: String, serverBaseUrl: String, autoSync: Boolean): UserProfilePrefs {
        val normalizedUrl = normalizeBaseUrl(serverBaseUrl)
        prefs.edit()
            .putString(KEY_NAME, name.trim())
            .putString(KEY_PHONE, phone.trim())
            .putString(KEY_SERVER_URL, normalizedUrl)
            .putBoolean(KEY_AUTO_SYNC, autoSync)
            .apply()
        return load()
    }

    fun updateLastSyncTimestamp(timestampMs: Long): UserProfilePrefs {
        prefs.edit().putLong(KEY_LAST_SYNC, timestampMs).apply()
        return load()
    }

    private fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().ifBlank { DEFAULT_SERVER_URL }
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }

    companion object {
        private const val PREFS_NAME = "smakodostavka_prefs"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_NAME = "customer_name"
        private const val KEY_PHONE = "customer_phone"
        private const val KEY_SERVER_URL = "server_base_url"
        private const val KEY_AUTO_SYNC = "auto_sync_enabled"
        private const val KEY_LAST_SYNC = "last_sync_timestamp"
        const val DEFAULT_SERVER_URL = "http://127.0.0.1:8080/"
    }
}
