package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActivityId
import com.example.model.ProgressState
import com.example.ui.components.ActivityIconGraphic
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandMintLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetWhite

@Composable
fun LevelSelectScreen(
    activityId: ActivityId,
    progress: ProgressState,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val currentLevel = progress.currentLevelFor(activityId)
    val levels = (1..ActivityId.LEVELS_PER_ACTIVITY).toList()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val columns = if (maxWidth >= 600.dp) 5 else 2

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(columns) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Activities",
                            tint = InkDark,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Activity ${activityId.number}",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkMuted,
                    )
                }
            }

            item(span = { GridItemSpan(columns) }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = WorksheetWhite,
                    border = BorderStroke(1.dp, WorksheetBorder),
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ActivityIconGraphic(activityId = activityId, size = 56.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activityId.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = InkDark,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = activityId.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkMuted,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${progress.completedCount(activityId)} / 10 Completed",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandBlue,
                            )
                        }
                    }
                }
            }

            items(levels, key = { it }) { level ->
                val unlocked = progress.isLevelUnlocked(activityId, level)
                val completed = progress.isLevelCompleted(activityId, level)
                val isCurrent = level == currentLevel && unlocked && !completed

                LevelCard(
                    level = level,
                    unlocked = unlocked,
                    completed = completed,
                    isCurrent = isCurrent,
                    onClick = { if (unlocked) onSelectLevel(level) },
                )
            }
        }
    }
}

@Composable
private fun LevelCard(
    level: Int,
    unlocked: Boolean,
    completed: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val tier = when (level) {
        1, 2 -> "Beginner"
        3, 4 -> "Easy"
        5, 6 -> "Intermediate"
        7, 8 -> "Advanced"
        else -> "Challenge"
    }

    val bgColor = when {
        completed -> WorksheetWhite
        isCurrent -> BrandBlueLight.copy(alpha = 0.45f)
        unlocked -> WorksheetWhite
        else -> Color(0xFFF1F5F9)
    }
    val borderColor = when {
        completed -> BrandMint
        isCurrent -> BrandBlue
        unlocked -> WorksheetBorder
        else -> Color(0xFFE2E8F0)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("level_card_$level"),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (isCurrent || completed) 2.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Level $level",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (unlocked) InkDark else InkSubtle,
                )
                Text(
                    text = tier,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (unlocked) InkMuted else InkSubtle,
                )
            }

            when {
                completed -> Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(BrandMintLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Completed",
                        tint = BrandMint,
                        modifier = Modifier.size(22.dp),
                    )
                }
                unlocked -> Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isCurrent) BrandBlue else Color(0xFFEFF6FF)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play Level $level",
                        tint = if (isCurrent) Color.White else BrandBlue,
                        modifier = Modifier.size(20.dp),
                    )
                }
                else -> Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = InkSubtle,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
