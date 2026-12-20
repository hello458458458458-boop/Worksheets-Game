package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.WorksheetLevelData
import com.example.model.WorksheetLevelData.ArrowColorPatternLevel
import com.example.model.WorksheetLevelData.ColorDotCountLevel
import com.example.model.WorksheetLevelData.ColorSymbolCodeLevel
import com.example.model.WorksheetLevelData.DiceAdditionLevel
import com.example.model.WorksheetLevelData.FingerTracingLevel
import com.example.model.WorksheetLevelData.FractionsLevel
import com.example.model.WorksheetLevelData.NumberBondsLevel
import com.example.model.WorksheetLevelData.NumberColorCodeLevel
import com.example.model.WorksheetLevelData.ObjectCountLevel
import com.example.model.WorksheetLevelData.RobotGridLevel
import com.example.model.WorksheetLevelData.ShapeColorMarkLevel
import com.example.model.WorksheetLevelData.ShapeColorRecogLevel
import com.example.model.WorksheetLevelData.SymbolAlphaLevel
import com.example.ui.activities.ArrowColorPatternActivityView
import com.example.ui.activities.ColorDotCountActivityView
import com.example.ui.activities.ColorSymbolCodeActivityView
import com.example.ui.activities.DiceAdditionActivityView
import com.example.ui.activities.FingerTracingActivityView
import com.example.ui.activities.FractionsActivityView
import com.example.ui.activities.NumberBondsActivityView
import com.example.ui.activities.NumberColorCodeActivityView
import com.example.ui.activities.ObjectCountActivityView
import com.example.ui.activities.RobotGridActivityView
import com.example.ui.activities.ShapeColorMarkActivityView
import com.example.ui.activities.ShapeColorRecogActivityView
import com.example.ui.activities.SymbolAlphaActivityView
import com.example.ui.components.WorksheetOutcomeDialog
import com.example.ui.components.WorksheetOutcomeModal
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted

@Composable
fun GameplayScreen(
    levelData: WorksheetLevelData,
    childName: String,
    soundEnabled: Boolean,
    outcomeDialog: WorksheetOutcomeDialog?,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onTapSound: () -> Unit,
    onStepSuccessSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
    onNextLevel: () -> Unit,
    onRetryFreshLevel: () -> Unit,
    onViewGrandCelebration: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top navigation bar
        Row(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("gameplay_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Levels",
                    tint = InkDark,
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "${levelData.activityId.title} • L${levelData.level}",
                style = MaterialTheme.typography.titleLarge,
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onToggleSound) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (soundEnabled) "Sound On" else "Sound Off",
                    tint = if (soundEnabled) BrandBlue else InkMuted,
                )
            }
        }

        // Scrollable Worksheet Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                when (levelData) {
                    is SymbolAlphaLevel -> SymbolAlphaActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is ColorDotCountLevel -> ColorDotCountActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is DiceAdditionLevel -> DiceAdditionActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is ArrowColorPatternLevel -> ArrowColorPatternActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is RobotGridLevel -> RobotGridActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is ColorSymbolCodeLevel -> ColorSymbolCodeActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is NumberBondsLevel -> NumberBondsActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is ShapeColorMarkLevel -> ShapeColorMarkActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is ObjectCountLevel -> ObjectCountActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is ShapeColorRecogLevel -> ShapeColorRecogActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is FractionsLevel -> FractionsActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is NumberColorCodeLevel -> NumberColorCodeActivityView(levelData, childName, onTapSound, onSubmitResult)
                    is FingerTracingLevel -> FingerTracingActivityView(levelData, childName, onTapSound, onStepSuccessSound, onSubmitResult)
                }
            }
        }
    }

    if (outcomeDialog != null) {
        WorksheetOutcomeModal(
            outcome = outcomeDialog,
            onNextLevel = onNextLevel,
            onRetryFreshLevel = onRetryFreshLevel,
            onBackToLevels = onBack,
            onViewGrandCelebration = onViewGrandCelebration,
        )
    }
}
