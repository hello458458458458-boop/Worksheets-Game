package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ActivityId
import com.example.model.ProgressState
import com.example.ui.components.ActivityIconGraphic
import com.example.ui.components.BrightSheetWordmark
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberLight
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandMintLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetWhite

@Composable
fun HomeScreen(
    progress: ProgressState,
    onContinueLearning: () -> Unit,
    onSelectActivity: (ActivityId) -> Unit,
    onToggleSound: () -> Unit,
    onResetProgress: () -> Unit,
    onOpenGrandCelebration: () -> Unit,
    onOpenParentDashboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 3
            maxWidth >= 520.dp -> 2
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar
            item(span = { GridItemSpan(columns) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrightSheetWordmark(logoSize = 44.dp, showTagline = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenParentDashboard,
                            modifier = Modifier.testTag("parent_dashboard_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "Parent Dashboard",
                                tint = BrandBlue,
                            )
                        }
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("sound_toggle_button"),
                        ) {
                            Icon(
                                imageVector = if (progress.soundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = if (progress.soundEnabled) "Sound On" else "Sound Off",
                                tint = if (progress.soundEnabled) BrandBlue else InkMuted,
                            )
                        }
                        IconButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.testTag("reset_progress_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = "Reset Progress",
                                tint = InkMuted,
                            )
                        }
                    }
                }
            }

            // Progress & Continue Learning Hero Card
            item(span = { GridItemSpan(columns) }) {
                val greeting = if (progress.childName.isNotBlank()) "Welcome back, ${progress.childName}!" else "Welcome! Ready to learn?"
                val fraction = (progress.totalCompletedLevels.toFloat() / ActivityId.TOTAL_LEVELS).coerceIn(0f, 1f)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = WorksheetWhite,
                    border = BorderStroke(1.dp, WorksheetBorder),
                    shadowElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkDark,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${progress.totalCompletedLevels} of ${ActivityId.TOTAL_LEVELS} levels completed (${progress.totalCompletedActivities}/13 badges)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                )
                            }
                            if (progress.isAll130Completed) {
                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(onClick = onOpenGrandCelebration),
                                    color = BrandAmberLight,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = "All 130 levels completed",
                                        tint = BrandAmber,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = BrandMint,
                            trackColor = Color(0xFFE2E8F0),
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onContinueLearning,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("continue_learning_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (progress.isAll130Completed) BrandAmber else BrandBlue,
                                contentColor = if (progress.isAll130Completed) InkDark else Color.White,
                            ),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (progress.isAll130Completed) "View 130-Level Trophy!" else "Continue Learning",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }

            // Section Title
            item(span = { GridItemSpan(columns) }) {
                Text(
                    text = "All Activities (13)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDark,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            // 13 Activity Cards
            items(ActivityId.entries, key = { it.name }) { activity ->
                val completed = progress.completedCount(activity)
                val isDone = progress.isActivityCompleted(activity)
                ActivitySelectionCard(
                    activity = activity,
                    completedLevels = completed,
                    isCompleted = isDone,
                    onClick = { onSelectActivity(activity) },
                )
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset All Progress?") },
            text = { Text("This will clear all completed levels and badges across all 13 activities. This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandCoral),
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ActivitySelectionCard(
    activity: ActivityId,
    completedLevels: Int,
    isCompleted: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("activity_card_${activity.number}"),
        shape = RoundedCornerShape(18.dp),
        color = WorksheetWhite,
        border = BorderStroke(1.dp, if (isCompleted) BrandMint else WorksheetBorder),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                ActivityIconGraphic(activityId = activity, size = 44.dp)
                if (isCompleted) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(BrandMintLight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Completed",
                            tint = BrandMint,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                    ) {
                        Text(
                            text = "#${activity.number}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkMuted,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = activity.title,
                style = MaterialTheme.typography.titleMedium,
                color = InkDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2,
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (completedLevels / 10f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isCompleted) BrandMint else activity.accentColor,
                trackColor = Color(0xFFE2E8F0),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "$completedLevels / 10 levels",
                style = MaterialTheme.typography.labelMedium,
                color = if (isCompleted) BrandMint else InkMuted,
            )
        }
    }
}
