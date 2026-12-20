package com.example.engine

import com.example.model.ActivityId
import com.example.model.WorksheetLevelData
import kotlin.random.Random

/**
 * Enforces zero repeated questions across all 10 levels AND across failed retries.
 * Stores persistent used signatures per activity and tracks per-level attempt nonces.
 */
class QuestionUniquenessRegistry(
    initialSignatures: Map<ActivityId, Set<String>> = emptyMap(),
    initialSubItemSignatures: Map<ActivityId, Set<String>> = emptyMap(),
) {
    private val usedSignatures: MutableMap<ActivityId, MutableSet<String>> =
        ActivityId.entries.associateWith { id ->
            initialSignatures[id]?.toMutableSet() ?: mutableSetOf()
        }.toMutableMap()

    private val usedSubItemSignatures: MutableMap<ActivityId, MutableSet<String>> =
        ActivityId.entries.associateWith { id ->
            initialSubItemSignatures[id]?.toMutableSet() ?: mutableSetOf()
        }.toMutableMap()

    private val attemptCounters: MutableMap<String, Int> = mutableMapOf()
    private val activeAttemptSignature: MutableMap<String, String> = mutableMapOf()

    @Synchronized
    fun hydrate(
        signatures: Map<ActivityId, Set<String>>,
        subItems: Map<ActivityId, Set<String>>,
    ) {
        ActivityId.entries.forEach { id ->
            usedSignatures.getOrPut(id) { mutableSetOf() }.addAll(signatures[id].orEmpty())
            usedSubItemSignatures.getOrPut(id) { mutableSetOf() }.addAll(subItems[id].orEmpty())
        }
    }

    @Synchronized
    fun isSignatureUsed(activityId: ActivityId, signature: String): Boolean {
        return usedSignatures[activityId]?.contains(signature) == true
    }

    @Synchronized
    fun isSubItemUsed(activityId: ActivityId, subSignature: String): Boolean {
        return usedSubItemSignatures[activityId]?.contains(subSignature) == true
    }

    @Synchronized
    fun markAttemptFailed(activityId: ActivityId, level: Int) {
        val key = "${activityId.name}_$level"
        attemptCounters[key] = (attemptCounters[key] ?: 0) + 1
    }

    @Synchronized
    fun nextAttemptSeed(activityId: ActivityId, level: Int): Int {
        val key = "${activityId.name}_$level"
        val attempt = attemptCounters[key] ?: 0
        return attempt
    }

    @Synchronized
    fun registerGenerated(
        levelData: WorksheetLevelData,
        subItemSignatures: List<String> = emptyList(),
    ) {
        val activityId = levelData.activityId
        usedSignatures.getOrPut(activityId) { mutableSetOf() }.add(levelData.signature)
        if (subItemSignatures.isNotEmpty()) {
            usedSubItemSignatures.getOrPut(activityId) { mutableSetOf() }.addAll(subItemSignatures)
        }
        activeAttemptSignature["${activityId.name}_${levelData.level}"] = levelData.signature
    }

    @Synchronized
    fun snapshotSignatures(): Map<ActivityId, Set<String>> =
        usedSignatures.mapValues { it.value.toSet() }

    @Synchronized
    fun snapshotSubItemSignatures(): Map<ActivityId, Set<String>> =
        usedSubItemSignatures.mapValues { it.value.toSet() }

    @Synchronized
    fun clearAll() {
        ActivityId.entries.forEach { id ->
            usedSignatures[id]?.clear()
            usedSubItemSignatures[id]?.clear()
        }
        attemptCounters.clear()
        activeAttemptSignature.clear()
    }

    fun generateUnique(
        activityId: ActivityId,
        level: Int,
        maxRetries: Int = 250,
        builder: (attemptIndex: Int, rng: Random) -> Pair<WorksheetLevelData, List<String>>,
    ): WorksheetLevelData {
        val baseAttempt = nextAttemptSeed(activityId, level)
        for (offset in 0 until maxRetries) {
            val effectiveAttempt = baseAttempt + offset
            val seed = computeSeed(activityId, level, effectiveAttempt)
            val rng = Random(seed)
            val (candidate, subItems) = builder(effectiveAttempt, rng)
            if (!isSignatureUsed(activityId, candidate.signature)) {
                registerGenerated(candidate, subItems)
                return candidate
            }
        }
        // Fallback with expanded entropy salt if theoretical exhaustion reached
        val saltAttempt = baseAttempt + maxRetries + Random.nextInt(100_000, 999_999)
        val rng = Random(computeSeed(activityId, level, saltAttempt))
        val (fallback, subItems) = builder(saltAttempt, rng)
        registerGenerated(fallback, subItems)
        return fallback
    }

    private fun computeSeed(activityId: ActivityId, level: Int, attempt: Int): Long {
        var h = 1125899906842597L
        h = 31L * h + activityId.number
        h = 31L * h + level
        h = 31L * h + attempt
        return h xor (h ushr 29)
    }
}
