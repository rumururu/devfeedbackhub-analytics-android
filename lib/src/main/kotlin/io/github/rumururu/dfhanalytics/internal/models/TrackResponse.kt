package io.github.rumururu.dfhanalytics.internal.models

import org.json.JSONObject

internal data class TrackResponse(
    val success: Boolean,
    val eventsAccepted: Int,
    val testerMatched: Boolean,
    val goalCompleted: Boolean,
    val goalName: String?,
    val creditsAwarded: Int?,
    val isPreview: Boolean,
    val goalsCompletedCount: Int,
    val bonusAwarded: Boolean,
    val bonusCredits: Int?,
    val allGoalsCompleted: Boolean,
    val recurringProgress: List<RecurringProgressItem>
) {
    companion object {
        fun fromJson(json: JSONObject): TrackResponse {
            val recurringArray = json.optJSONArray("recurring_progress")
            val recurring = mutableListOf<RecurringProgressItem>()
            if (recurringArray != null) {
                for (i in 0 until recurringArray.length()) {
                    recurring.add(RecurringProgressItem.fromJson(recurringArray.getJSONObject(i)))
                }
            }

            return TrackResponse(
                success = json.optBoolean("success", false),
                eventsAccepted = json.optInt("events_accepted", 0),
                testerMatched = json.optBoolean("tester_matched", false),
                goalCompleted = json.optBoolean("goal_completed", false),
                goalName = json.optString("goal_name", null),
                creditsAwarded = if (json.has("credits_awarded")) json.optInt("credits_awarded") else null,
                isPreview = json.optBoolean("is_preview", false),
                goalsCompletedCount = json.optInt("goals_completed_count", 0),
                bonusAwarded = json.optBoolean("bonus_awarded", false),
                bonusCredits = if (json.has("bonus_credits")) json.optInt("bonus_credits") else null,
                allGoalsCompleted = json.optBoolean("all_goals_completed", false),
                recurringProgress = recurring
            )
        }
    }
}

internal data class RecurringProgressItem(
    val eventName: String,
    val completedToday: Boolean,
    val creditsAwarded: Int,
    val periodsCompleted: Int,
    val targetCount: Int,
    val allPeriodsCompleted: Boolean,
    val bonusAwarded: Boolean,
    val bonusCredits: Int
) {
    companion object {
        fun fromJson(json: JSONObject): RecurringProgressItem {
            return RecurringProgressItem(
                eventName = json.optString("event_name", ""),
                completedToday = json.optBoolean("completed_today", false),
                creditsAwarded = json.optInt("credits_awarded", 0),
                periodsCompleted = json.optInt("periods_completed", 0),
                targetCount = json.optInt("target_count", 0),
                allPeriodsCompleted = json.optBoolean("all_periods_completed", false),
                bonusAwarded = json.optBoolean("bonus_awarded", false),
                bonusCredits = json.optInt("bonus_credits", 0)
            )
        }
    }
}
