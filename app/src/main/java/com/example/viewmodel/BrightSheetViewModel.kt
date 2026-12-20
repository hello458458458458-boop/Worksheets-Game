package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.ProgressRepository
import com.example.engine.QuestionUniquenessRegistry
import com.example.engine.WorksheetEngine
import com.example.model.ActivityId
import com.example.model.ProgressState
import com.example.model.WorksheetLevelData
import com.example.ui.components.WorksheetOutcomeDialog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Welcome : AppScreen
    data object Home : AppScreen
    data class LevelSelect(val activityId: ActivityId) : AppScreen
    data class Gameplay(val activityId: ActivityId, val level: Int) : AppScreen
    data object GrandCelebration : AppScreen
    data object ParentDashboard : AppScreen
}

data class BrightSheetUiState(
    val screen: AppScreen = AppScreen.Welcome,
    val progress: ProgressState = ProgressState(),
    val currentLevelData: WorksheetLevelData? = null,
    val outcomeDialog: WorksheetOutcomeDialog? = null,
    val showPinDialog: Boolean = false,
)

class BrightSheetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProgressRepository(application.applicationContext)
    val soundManager = SoundManager()
    val registry = QuestionUniquenessRegistry()

    private var sessionStartTimeMs: Long = 0L

    private val _uiState = MutableStateFlow(BrightSheetUiState())
    val uiState: StateFlow<BrightSheetUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.progressFlow.collect { loaded ->
                soundManager.enabled = loaded.soundEnabled
                registry.hydrate(loaded.usedSignatures, loaded.usedSubItemSignatures)
                _uiState.update { it.copy(progress = loaded) }
            }
        }
    }

    fun playTap() = soundManager.playTap()
    fun playStepSuccess() = soundManager.playSuccess()

    fun enterHome() {
        soundManager.playTap()
        _uiState.update { it.copy(screen = AppScreen.Home, outcomeDialog = null, showPinDialog = false) }
    }

    fun openActivity(activityId: ActivityId) {
        soundManager.playTap()
        _uiState.update { it.copy(screen = AppScreen.LevelSelect(activityId), outcomeDialog = null) }
    }

    fun continueLearning() {
        soundManager.playTap()
        val progress = _uiState.value.progress
        if (progress.isAll130Completed) {
            _uiState.update { it.copy(screen = AppScreen.GrandCelebration) }
            return
        }
        val (activityId, level) = progress.nextRecommendedTarget()
        startLevel(activityId, level)
    }

    fun startLevel(activityId: ActivityId, level: Int) {
        val progress = _uiState.value.progress
        if (!progress.isLevelUnlocked(activityId, level)) return
        soundManager.playTap()
        sessionStartTimeMs = System.currentTimeMillis()
        val data = WorksheetEngine.generateLevel(activityId, level, registry)
        persistUsedSignatures()
        _uiState.update {
            it.copy(
                screen = AppScreen.Gameplay(activityId, level),
                currentLevelData = data,
                outcomeDialog = null,
            )
        }
    }

    fun submitLevelResult(passed: Boolean) {
        val current = _uiState.value
        val screen = current.screen as? AppScreen.Gameplay ?: return
        val activityId = screen.activityId
        val level = screen.level

        val elapsedSec = ((System.currentTimeMillis() - sessionStartTimeMs) / 1000L).toInt().coerceAtLeast(5)
        sessionStartTimeMs = System.currentTimeMillis()

        viewModelScope.launch {
            repository.recordActivitySession(
                activityId = activityId,
                secondsElapsed = elapsedSec,
                passed = passed,
                currentTimeSpent = current.progress.timeSpentSeconds,
                currentAttempts = current.progress.activityAttempts,
                currentSuccesses = current.progress.activitySuccesses,
            )
        }

        if (passed) {
            soundManager.playLevelComplete()
            val prevCompleted = current.progress.completedLevels.toMutableMap()
            val updatedSet = (prevCompleted[activityId].orEmpty() + level)
            prevCompleted[activityId] = updatedSet

            val prevUnlocked = current.progress.unlockedUpTo.toMutableMap()
            val currentMax = prevUnlocked[activityId] ?: 1
            if (level >= currentMax && level < ActivityId.LEVELS_PER_ACTIVITY) {
                prevUnlocked[activityId] = level + 1
            }

            val updatedProgress = current.progress.copy(
                completedLevels = prevCompleted,
                unlockedUpTo = prevUnlocked,
                usedSignatures = registry.snapshotSignatures(),
                usedSubItemSignatures = registry.snapshotSubItemSignatures(),
            )

            viewModelScope.launch {
                repository.saveCompletedAndUnlock(
                    completedLevels = prevCompleted,
                    unlockedUpTo = prevUnlocked,
                    usedSignatures = updatedProgress.usedSignatures,
                    usedSubItems = updatedProgress.usedSubItemSignatures,
                )
            }

            val dialog = if (level == ActivityId.LEVELS_PER_ACTIVITY) {
                WorksheetOutcomeDialog.ActivityCompleted(
                    activityTitle = activityId.title,
                    all130Done = updatedProgress.isAll130Completed,
                )
            } else {
                WorksheetOutcomeDialog.LevelCompleted(
                    level = level,
                    hasNextLevel = level < ActivityId.LEVELS_PER_ACTIVITY,
                )
            }

            _uiState.update {
                it.copy(
                    progress = updatedProgress,
                    outcomeDialog = dialog,
                )
            }
        } else {
            soundManager.playError()
            registry.markAttemptFailed(activityId, level)
            _uiState.update {
                it.copy(
                    outcomeDialog = WorksheetOutcomeDialog.GameOver(
                        level = level,
                        message = "One or more answers were incorrect.",
                    )
                )
            }
        }
    }

    fun retryFreshSameLevel() {
        val screen = _uiState.value.screen as? AppScreen.Gameplay ?: return
        soundManager.playTap()
        sessionStartTimeMs = System.currentTimeMillis()
        val freshData = WorksheetEngine.generateLevel(screen.activityId, screen.level, registry)
        persistUsedSignatures()
        _uiState.update {
            it.copy(
                currentLevelData = freshData,
                outcomeDialog = null,
            )
        }
    }

    fun advanceToNextLevel() {
        val screen = _uiState.value.screen as? AppScreen.Gameplay ?: return
        val nextLevel = (screen.level + 1).coerceAtMost(ActivityId.LEVELS_PER_ACTIVITY)
        startLevel(screen.activityId, nextLevel)
    }

    fun openGrandCelebration() {
        soundManager.playLevelComplete()
        _uiState.update {
            it.copy(
                screen = AppScreen.GrandCelebration,
                outcomeDialog = null,
            )
        }
    }

    fun requestParentDashboard() {
        soundManager.playTap()
        _uiState.update { it.copy(showPinDialog = true) }
    }

    fun dismissPinDialog() {
        soundManager.playTap()
        _uiState.update { it.copy(showPinDialog = false) }
    }

    fun verifyPinSuccess() {
        soundManager.playTap()
        _uiState.update { it.copy(showPinDialog = false, screen = AppScreen.ParentDashboard) }
    }

    fun updateParentPin(pin: String) {
        viewModelScope.launch {
            repository.setParentPin(pin)
        }
    }

    fun navigateBack() {
        soundManager.playTap()
        _uiState.update { state ->
            val nextScreen = when (val cur = state.screen) {
                AppScreen.Welcome -> AppScreen.Welcome
                AppScreen.Home -> AppScreen.Home
                is AppScreen.LevelSelect -> AppScreen.Home
                is AppScreen.Gameplay -> AppScreen.LevelSelect(cur.activityId)
                AppScreen.GrandCelebration -> AppScreen.Home
                AppScreen.ParentDashboard -> AppScreen.Home
            }
            state.copy(screen = nextScreen, outcomeDialog = null)
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.progress.soundEnabled
        soundManager.enabled = next
        if (next) soundManager.playTap()
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun updateChildName(name: String) {
        viewModelScope.launch {
            repository.setChildName(name.trim())
        }
    }

    fun resetAllProgress() {
        soundManager.playTap()
        registry.clearAll()
        viewModelScope.launch {
            repository.resetAllProgress()
        }
        _uiState.update {
            it.copy(
                screen = AppScreen.Home,
                currentLevelData = null,
                outcomeDialog = null,
            )
        }
    }

    private fun persistUsedSignatures() {
        val sigs = registry.snapshotSignatures()
        val subs = registry.snapshotSubItemSignatures()
        viewModelScope.launch {
            repository.saveUsedSignatures(sigs, subs)
        }
    }
}
