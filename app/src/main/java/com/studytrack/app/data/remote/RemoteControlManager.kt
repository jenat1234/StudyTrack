package com.studytrack.app.data.remote

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class RemoteAppStatus(
    val isEnabled: Boolean = true,
    val maintenanceMessage: String = "StudyTrack is currently under maintenance. Please check back soon.",
    val noticeEnabled: Boolean = false,
    val noticeTitle: String = "",
    val noticeMessage: String = "",
    val latestVersionCode: Int = 4,
    val latestVersionName: String = "1.3.0",
    val forceUpdate: Boolean = false,
    val updateUrl: String = "",
    val isBlocked: Boolean = false
)

object RemoteControlManager {

    // Paste your Firebase Realtime Database URL here (from Firebase Console)
    // Example: "https://alif-apps-default-rtdb.firebaseio.com"
    const val FIREBASE_RTDB_URL = ""

    private const val APP_ID = "studytrack"
    private const val PREFS_NAME = "studytrack_prefs"
    private const val KEY_DEVICE_ID = "remote_device_id"

    private fun getOrCreateDeviceId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val created = "st_" + UUID.randomUUID().toString().replace("-", "").take(12)
        prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }

    suspend fun syncWithAdmin(
        context: Context,
        appVersionName: String
    ): RemoteAppStatus = withContext(Dispatchers.IO) {
        val baseUrl = FIREBASE_RTDB_URL.trim().trimEnd('/')
        if (baseUrl.isBlank()) {
            return@withContext RemoteAppStatus()
        }

        val deviceId = getOrCreateDeviceId(context)
        runCatching {
            val devicePayload = JSONObject().apply {
                put("deviceModel", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
                put("androidVersion", "Android ${Build.VERSION.RELEASE}")
                put("appVersion", appVersionName)
                put("lastSeenMillis", System.currentTimeMillis())
            }
            sendPatch("$baseUrl/apps/$APP_ID/devices/$deviceId.json", devicePayload.toString())
        }

        val blocked = runCatching {
            val raw = fetchGet("$baseUrl/apps/$APP_ID/devices/$deviceId/isBlocked.json").trim()
            raw == "true"
        }.getOrDefault(false)

        val configStatus = runCatching {
            val raw = fetchGet("$baseUrl/apps/$APP_ID/config.json")
            if (raw.isBlank() || raw == "null") {
                RemoteAppStatus()
            } else {
                val obj = JSONObject(raw)
                RemoteAppStatus(
                    isEnabled = obj.optBoolean("isEnabled", true),
                    maintenanceMessage = obj.optString(
                        "maintenanceMessage",
                        "StudyTrack is currently under maintenance. Please check back soon."
                    ),
                    noticeEnabled = obj.optBoolean("noticeEnabled", false),
                    noticeTitle = obj.optString("noticeTitle", ""),
                    noticeMessage = obj.optString("noticeMessage", ""),
                    latestVersionCode = obj.optInt("latestVersionCode", 4),
                    latestVersionName = obj.optString("latestVersionName", "1.3.0"),
                    forceUpdate = obj.optBoolean("forceUpdate", false),
                    updateUrl = obj.optString("updateUrl", ""),
                    isBlocked = blocked
                )
            }
        }.getOrDefault(RemoteAppStatus(isBlocked = blocked))

        configStatus.copy(isBlocked = blocked)
    }

    private fun fetchGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6_000
            readTimeout = 6_000
        }
        val code = conn.responseCode
        val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader()?.readText() ?: ""
        conn.disconnect()
        if (code !in 200..299) throw IllegalStateException("HTTP $code")
        return body
    }

    private fun sendPatch(urlStr: String, jsonBody: String) {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "PATCH"
            doOutput = true
            connectTimeout = 6_000
            readTimeout = 6_000
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(jsonBody) }
        conn.responseCode
        conn.disconnect()
    }
}
