package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.GrandCelebrationScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.ParentPinDialog
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.BrightSheetTheme
import com.example.ui.theme.DeskCanvas
import com.example.viewmodel.AppScreen
import com.example.viewmodel.BrightSheetViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BrightSheetTheme {
                BrightSheetApp()
            }
        }
    }
}

@Composable
fun BrightSheetApp(
    viewModel: BrightSheetViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeskCanvas,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (val screen = uiState.screen) {
                AppScreen.Welcome -> WelcomeScreen(
                    initialChildName = uiState.progress.childName,
                    totalCompletedLevels = uiState.progress.totalCompletedLevels,
                    onNameChanged = viewModel::updateChildName,
                    onStartLearning = viewModel::enterHome,
                )

                AppScreen.Home -> HomeScreen(
                    progress = uiState.progress,
                    onContinueLearning = viewModel::continueLearning,
                    onSelectActivity = viewModel::openActivity,
                    onToggleSound = viewModel::toggleSound,
                    onResetProgress = viewModel::resetAllProgress,
                    onOpenGrandCelebration = viewModel::openGrandCelebration,
                    onOpenParentDashboard = viewModel::requestParentDashboard,
                )

                is AppScreen.LevelSelect -> LevelSelectScreen(
                    activityId = screen.activityId,
                    progress = uiState.progress,
                    onSelectLevel = { level -> viewModel.startLevel(screen.activityId, level) },
                    onBack = viewModel::navigateBack,
                )

                is AppScreen.Gameplay -> {
                    val data = uiState.currentLevelData
                    if (data != null) {
                        GameplayScreen(
                            levelData = data,
                            childName = uiState.progress.childName,
                            soundEnabled = uiState.progress.soundEnabled,
                            outcomeDialog = uiState.outcomeDialog,
                            onBack = viewModel::navigateBack,
                            onToggleSound = viewModel::toggleSound,
                            onTapSound = viewModel::playTap,
                            onStepSuccessSound = viewModel::playStepSuccess,
                            onSubmitResult = viewModel::submitLevelResult,
                            onNextLevel = viewModel::advanceToNextLevel,
                            onRetryFreshLevel = viewModel::retryFreshSameLevel,
                            onViewGrandCelebration = viewModel::openGrandCelebration,
                        )
                    }
                }

                AppScreen.GrandCelebration -> GrandCelebrationScreen(
                    childName = uiState.progress.childName,
                    onBackHome = viewModel::enterHome,
                )

                AppScreen.ParentDashboard -> ParentDashboardScreen(
                    progress = uiState.progress,
                    onUpdatePin = viewModel::updateParentPin,
                    onBack = viewModel::navigateBack,
                )
            }
        }

        if (uiState.showPinDialog) {
            ParentPinDialog(
                correctPin = uiState.progress.parentPin,
                onPinSuccess = viewModel::verifyPinSuccess,
                onDismiss = viewModel::dismissPinDialog,
            )
        }
    }
}
