package io.github.rumururu.dfhanalytics

import android.content.Context
import android.provider.Settings
import io.github.rumururu.dfhanalytics.internal.ApiClient
import io.github.rumururu.dfhanalytics.internal.models.TrackEvent
import java.util.Timer
import java.util.TimerTask
import java.util.UUID

/**
 * Lightweight analytics SDK for DevFeedbackHub.
 *
 * Initialize once, then call [track] anywhere in your app.
 *
 * ```kotlin
 * // In Application.onCreate() or Activity
 * DFHAnalytics.init(context, "YOUR_REQUEST_ID")
 *
 * // Track events
 * DFHAnalytics.track("app_open")
 * DFHAnalytics.track("purchase", mapOf("item" to "premium"))
 * ```
 */
object DFHAnalytics {

    private var requestId: String? = null
    private var deviceId: String? = null
    private var sessionId: String? = null
    private var initialized = false
    private var debug = true

    var onGoalCompleted: ((goalName: String, credits: Int) -> Unit)? = null
        private set
    var onRecurringProgress: ((goalName: String, periodsCompleted: Int, targetCount: Int) -> Unit)? = null
        private set

    private val eventQueue = mutableListOf<TrackEvent>()
    private var flushTimer: Timer? = null
    private const val FLUSH_INTERVAL_MS = 5000L
    private const val MAX_BATCH_SIZE = 20

    private val apiClient = ApiClient()

    /**
     * Initialize the analytics SDK.
     *
     * @param context Android context (used for device ID).
     * @param requestId Your DevFeedbackHub request ID.
     * @param deviceId Optional custom device ID. Uses Android ID if not provided.
     * @param onGoalCompleted Callback when a one-time goal is completed.
     * @param onRecurringProgress Callback when recurring goal daily progress is made.
     * @param debug Enable debug logging (default: true).
     */
    @JvmStatic
    @JvmOverloads
    fun init(
        context: Context,
        requestId: String,
        deviceId: String? = null,
        onGoalCompleted: ((goalName: String, credits: Int) -> Unit)? = null,
        onRecurringProgress: ((goalName: String, periodsCompleted: Int, targetCount: Int) -> Unit)? = null,
        debug: Boolean = true
    ) {
        this.requestId = requestId
        this.deviceId = deviceId ?: getAndroidDeviceId(context)
        this.sessionId = UUID.randomUUID().toString().take(16)
        this.onGoalCompleted = onGoalCompleted
        this.onRecurringProgress = onRecurringProgress
        this.debug = debug
        this.initialized = true

        startFlushTimer()
        log("Initialized (request: $requestId, device: ${this.deviceId})")
    }

    /**
     * Track an event.
     *
     * @param eventName Event name (must match your dashboard config).
     * @param data Optional additional data.
     * @param screenName Optional screen name.
     */
    @JvmStatic
    @JvmOverloads
    fun track(eventName: String, data: Map<String, Any>? = null, screenName: String? = null) {
        if (!initialized) {
            log("ERROR: Not initialized. Call DFHAnalytics.init() first.")
            return
        }

        synchronized(eventQueue) {
            eventQueue.add(
                TrackEvent(
                    eventName = eventName,
                    screenName = screenName,
                    eventData = data,
                    sessionId = sessionId,
                    timestamp = java.time.Instant.now().toString()
                )
            )

            if (eventQueue.size >= MAX_BATCH_SIZE) {
                flushAsync()
            }
        }
    }

    /**
     * Manually flush all queued events.
     */
    @JvmStatic
    fun flush() {
        flushAsync()
    }

    /**
     * Dispose the SDK and flush remaining events.
     */
    @JvmStatic
    fun dispose() {
        flushTimer?.cancel()
        flushTimer = null

        if (eventQueue.isNotEmpty()) {
            flushSync()
        }

        initialized = false
        requestId = null
        deviceId = null
        sessionId = null
        onGoalCompleted = null
        onRecurringProgress = null

        log("Disposed")
    }

    // -- Private --

    private fun startFlushTimer() {
        flushTimer?.cancel()
        flushTimer = Timer("DFHAnalytics-flush", true).apply {
            scheduleAtFixedRate(object : TimerTask() {
                override fun run() {
                    if (eventQueue.isNotEmpty()) {
                        flushSync()
                    }
                }
            }, FLUSH_INTERVAL_MS, FLUSH_INTERVAL_MS)
        }
    }

    private fun flushAsync() {
        Thread { flushSync() }.start()
    }

    private fun flushSync() {
        val reqId = requestId ?: return
        val devId = deviceId ?: return

        val events: List<TrackEvent>
        synchronized(eventQueue) {
            if (eventQueue.isEmpty()) return
            events = eventQueue.toList()
            eventQueue.clear()
        }

        try {
            val response = apiClient.sendEvents(reqId, devId, events)

            if (response != null) {
                log("Events sent: ${response.eventsAccepted}")
                log("  tester_matched: ${response.testerMatched}")

                // One-time goal callback
                if (response.goalCompleted && response.goalName != null) {
                    log("  goal_completed: true (${response.goalName})")
                    log("  credits_awarded: ${response.creditsAwarded}")
                    if (!response.isPreview) {
                        onGoalCompleted?.invoke(response.goalName, response.creditsAwarded ?: 0)
                    }
                }

                // Recurring goal callbacks
                for (rp in response.recurringProgress) {
                    if (rp.completedToday) {
                        log("  recurring: ${rp.eventName} (${rp.periodsCompleted}/${rp.targetCount})")
                        onRecurringProgress?.invoke(rp.eventName, rp.periodsCompleted, rp.targetCount)
                    }
                    if (rp.allPeriodsCompleted) {
                        log("  recurring COMPLETE: ${rp.eventName} (bonus: ${rp.bonusCredits})")
                    }
                }
            }
        } catch (e: Exception) {
            log("ERROR: ${e.message}")
            // Re-queue on failure
            synchronized(eventQueue) {
                eventQueue.addAll(0, events)
            }
        }
    }

    private fun getAndroidDeviceId(context: Context): String {
        return try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                ?: UUID.randomUUID().toString()
        } catch (e: Exception) {
            UUID.randomUUID().toString()
        }
    }

    private fun log(message: String) {
        if (debug) {
            android.util.Log.d("DFHAnalytics", message)
        }
    }
}
