package com.example.model

data class ProgressState(
    val childName: String = "",
    val soundEnabled: Boolean = true,
    val parentPin: String = "1234",
    val completedLevels: Map<ActivityId, Set<Int>> = emptyMap(),
    val unlockedUpTo: Map<ActivityId, Int> = ActivityId.entries.associateWith { 1 },
    val usedSignatures: Map<ActivityId, Set<String>> = emptyMap(),
    val usedSubItemSignatures: Map<ActivityId, Set<String>> = emptyMap(),
    val timeSpentSeconds: Map<ActivityId, Int> = emptyMap(),
    val activityAttempts: Map<ActivityId, Int> = emptyMap(),
    val activitySuccesses: Map<ActivityId, Int> = emptyMap(),
    val isLoaded: Boolean = false,
) {
    fun completedCount(activityId: ActivityId): Int = completedLevels[activityId]?.size ?: 0

    fun isActivityCompleted(activityId: ActivityId): Boolean =
        completedCount(activityId) >= ActivityId.LEVELS_PER_ACTIVITY

    fun isLevelUnlocked(activityId: ActivityId, level: Int): Boolean {
        val maxUnlocked = unlockedUpTo[activityId] ?: 1
        return level <= maxUnlocked || isLevelCompleted(activityId, level)
    }

    fun isLevelCompleted(activityId: ActivityId, level: Int): Boolean =
        completedLevels[activityId]?.contains(level) == true

    fun currentLevelFor(activityId: ActivityId): Int {
        val completed = completedLevels[activityId].orEmpty()
        val maxUnlocked = unlockedUpTo[activityId] ?: 1
        for (lvl in 1..ActivityId.LEVELS_PER_ACTIVITY) {
            if (!completed.contains(lvl) && lvl <= maxUnlocked) return lvl
        }
        return maxUnlocked.coerceIn(1, ActivityId.LEVELS_PER_ACTIVITY)
    }

    val totalCompletedLevels: Int
        get() = ActivityId.entries.sumOf { completedCount(it).coerceAtMost(ActivityId.LEVELS_PER_ACTIVITY) }

    val totalCompletedActivities: Int
        get() = ActivityId.entries.count { isActivityCompleted(it) }

    val isAll130Completed: Boolean
        get() = totalCompletedLevels >= ActivityId.TOTAL_LEVELS

    val totalTimeSpentSeconds: Int
        get() = timeSpentSeconds.values.sum()

    fun timeSpentFormatted(): String {
        val totalSec = totalTimeSpentSeconds
        val mins = totalSec / 60
        val secs = totalSec % 60
        return if (mins > 0) "$mins m $secs s" else "$secs s"
    }

    fun activityAccuracyPercent(activityId: ActivityId): Int {
        val att = activityAttempts[activityId] ?: 0
        val succ = activitySuccesses[activityId] ?: 0
        return if (att > 0) ((succ * 100f) / att).toInt().coerceIn(0, 100) else 100
    }

    val overallAccuracyPercent: Int
        get() {
            val totalAtt = activityAttempts.values.sum()
            val totalSucc = activitySuccesses.values.sum()
            return if (totalAtt > 0) ((totalSucc * 100f) / totalAtt).toInt().coerceIn(0, 100) else 100
        }

    fun practiceRecommendations(): List<ActivityId> {
        return ActivityId.entries.sortedWith(
            compareBy<ActivityId> { activityAccuracyPercent(it) }
                .thenBy { completedCount(it) }
        ).take(3)
    }

    fun nextRecommendedTarget(): Pair<ActivityId, Int> {
        for (activity in ActivityId.entries) {
            if (!isActivityCompleted(activity)) {
                return activity to currentLevelFor(activity)
            }
        }
        return ActivityId.SYMBOL_ALPHA to 1
    }
}
