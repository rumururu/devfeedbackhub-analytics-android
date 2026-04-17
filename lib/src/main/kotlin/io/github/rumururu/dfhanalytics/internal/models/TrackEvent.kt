package io.github.rumururu.dfhanalytics.internal.models

import org.json.JSONObject

internal data class TrackEvent(
    val eventName: String,
    val screenName: String? = null,
    val eventData: Map<String, Any>? = null,
    val sessionId: String? = null,
    val timestamp: String
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("event_name", eventName)
        screenName?.let { put("screen_name", it) }
        eventData?.let { put("event_data", JSONObject(it)) }
        sessionId?.let { put("session_id", it) }
        put("timestamp", timestamp)
    }
}
