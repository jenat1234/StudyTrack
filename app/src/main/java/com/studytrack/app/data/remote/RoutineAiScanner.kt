package com.studytrack.app.data.remote

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

data class ScannedExam(
    val name: String,
    val dateEpochDay: Long,
    val alarmHour: Int,
    val alarmMinute: Int,
    val notes: String = ""
)

object RoutineAiScanner {

    private const val MAX_FILE_BYTES = 12 * 1024 * 1024 // 12 MB
    private const val MODEL_NAME = "gemini-3.8-flash"

    suspend fun scanRoutine(
        context: Context,
        proxyUrl: String,
        apiKey: String,
        uri: Uri
    ): Result<List<ScannedExam>> = withContext(Dispatchers.IO) {
        val cleanProxy = proxyUrl.trim()
        val cleanKey = apiKey.trim()

        if (cleanProxy.isBlank() && cleanKey.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("Please set your Cloudflare Worker URL or Gemini API Key in Settings.")
            )
        }

        try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri)
                ?.takeIf { it.isNotBlank() }
                ?: "image/jpeg"

            val bytes = contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes()
            } ?: return@withContext Result.failure(IllegalStateException("Could not open selected file."))

            if (bytes.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Selected file is empty."))
            }
            if (bytes.size > MAX_FILE_BYTES) {
                return@withContext Result.failure(IllegalStateException("File is too large (max 12 MB)."))
            }

            val base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP)

            if (cleanProxy.isNotBlank()) {
                scanViaProxy(cleanProxy, mimeType, base64Data)
            } else {
                scanDirectGemini(cleanKey, mimeType, base64Data)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scanViaProxy(
        proxyUrl: String,
        mimeType: String,
        base64Data: String
    ): Result<List<ScannedExam>> {
        val requestBody = JSONObject().apply {
            put("mimeType", mimeType)
            put("base64Data", base64Data)
        }

        val conn = (URL(proxyUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 45_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }

        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(requestBody.toString())
            writer.flush()
        }

        val code = conn.responseCode
        val responseStream = if (code in 200..299) conn.inputStream else conn.errorStream
        val responseText = responseStream?.use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
        }.orEmpty()
        conn.disconnect()

        if (code !in 200..299) {
            val errMsg = runCatching {
                JSONObject(responseText).optString("error")
            }.getOrNull().orEmpty().ifBlank { "HTTP $code" }
            return Result.failure(IllegalStateException(errMsg))
        }

        val rootObj = JSONObject(responseText)
        val arr = rootObj.optJSONArray("exams") ?: JSONArray()
        return Result.success(parseExamArray(arr))
    }

    private fun scanDirectGemini(
        apiKey: String,
        mimeType: String,
        base64Data: String
    ): Result<List<ScannedExam>> {
        val prompt = """
            Extract all exams from this exam routine (image or PDF, may be in English or Bengali).
            Return ONLY a valid JSON array. Each object must have:
            - "name": string (short clear subject/exam name)
            - "date": string in exact ISO format "YYYY-MM-DD"
            - "hour": integer 0-23 (exam start hour; if no time is listed, use 8)
            - "minute": integer 0-59 (exam start minute; if no time is listed, use 0)
            - "notes": string (time range or short note like "10:00 AM - 1:00 PM", or empty string)
            If no exams are found, return [].
        """.trimIndent()

        val requestBody = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", prompt) })
                        put(JSONObject().apply {
                            put("inlineData", JSONObject().apply {
                                put("mimeType", mimeType)
                                put("data", base64Data)
                            })
                        })
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.1)
                put("responseMimeType", "application/json")
            })
        }

        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 45_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }

        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(requestBody.toString())
            writer.flush()
        }

        val code = conn.responseCode
        val responseStream = if (code in 200..299) conn.inputStream else conn.errorStream
        val responseText = responseStream?.use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
        }.orEmpty()
        conn.disconnect()

        if (code !in 200..299) {
            val errMsg = runCatching {
                JSONObject(responseText).optJSONObject("error")?.optString("message")
            }.getOrNull().orEmpty().ifBlank { "HTTP $code" }
            return Result.failure(IllegalStateException(errMsg))
        }

        val candidates = JSONObject(responseText).optJSONArray("candidates")
            ?: return Result.failure(IllegalStateException("Empty AI response."))
        val rawText = candidates.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts")
            ?.optJSONObject(0)
            ?.optString("text")
            ?.trim()
            .orEmpty()

        if (rawText.isBlank()) {
            return Result.failure(IllegalStateException("AI returned empty text."))
        }

        val cleanedJson = rawText
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        return Result.success(parseExamArray(JSONArray(cleanedJson)))
    }

    private fun parseExamArray(arr: JSONArray): List<ScannedExam> = buildList {
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val name = obj.optString("name", "").trim()
            val dateStr = obj.optString("date", "").trim()
            if (name.isBlank() || dateStr.isBlank()) continue
            val localDate = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: continue
            val hour = obj.optInt("hour", 8).coerceIn(0, 23)
            val minute = obj.optInt("minute", 0).coerceIn(0, 59)
            val notes = obj.optString("notes", "").trim()
            add(
                ScannedExam(
                    name = name,
                    dateEpochDay = localDate.toEpochDay(),
                    alarmHour = hour,
                    alarmMinute = minute,
                    notes = notes
                )
            )
        }
    }
}
