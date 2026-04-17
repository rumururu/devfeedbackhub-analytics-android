package io.github.rumururu.dfhanalytics.internal

import io.github.rumururu.dfhanalytics.internal.models.TrackEvent
import io.github.rumururu.dfhanalytics.internal.models.TrackResponse
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

internal class ApiClient {

    companion object {
        private const val BASE_URL =
            "https://jnegmedjmnmhlgeybiri.supabase.co/functions/v1/track-analytics"
        private const val TIMEOUT_MS = 10_000
    }

    fun sendEvents(requestId: String, deviceId: String, events: List<TrackEvent>): TrackResponse? {
        val payload = JSONObject().apply {
            put("request_id", requestId)
            put("device_id", deviceId)
            put("events", JSONArray().apply {
                events.forEach { put(it.toJson()) }
            })
        }

        val url = URL(BASE_URL)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
            }

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            if (connection.responseCode == 200) {
                val responseBody = BufferedReader(InputStreamReader(connection.inputStream)).use {
                    it.readText()
                }
                TrackResponse.fromJson(JSONObject(responseBody))
            } else {
                null
            }
        } catch (e: Exception) {
            throw e
        } finally {
            connection.disconnect()
        }
    }
}
