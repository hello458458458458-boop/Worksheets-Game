package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ArrowDirection
import com.example.model.LineMarkSymbol
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandMintLight
import com.example.ui.theme.EduColor
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetBorderStrong
import com.example.ui.theme.WorksheetWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorksheetPaperCard(
    childName: String,
    subtitle: String,
    levelNumber: Int,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val today = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date())
    val displayName = childName.ifBlank { "Learner" }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = WorksheetWhite,
        border = BorderStroke(1.dp, WorksheetBorder),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Classic worksheet Name / Date / Level header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Name: $displayName",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                )
                Text(
                    text = "Level $levelNumber/10",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = BrandBlue,
                )
                Text(
                    text = "Date: $today",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Complete the activity",
                style = MaterialTheme.typography.headlineSmall,
                color = InkDark,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))

            content()

            Spacer(Modifier.height(14.dp))
            Text(
                text = "BrightSheet",
                style = MaterialTheme.typography.labelMedium,
                color = InkSubtle,
            )
        }
    }
}

@Composable
fun AnswerSquareBox(
    text: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualSize: Dp = 44.dp,
    placeholder: String = "",
) {
    val bgColor = if (isActive) BrandBlueLight else WorksheetWhite
    val borderColor = if (isActive) BrandBlue else WorksheetBorderStrong
    val borderWidth = if (isActive) 2.dp else 1.5.dp

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(visualSize)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(borderWidth, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.ifEmpty { placeholder },
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = if (text.isEmpty()) InkSubtle else InkDark,
        )
    }
}

@Composable
fun NumericKeypadPanel(
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onDone: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, WorksheetBorder),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val rows = listOf(
                listOf(1, 2, 3, 4, 5),
                listOf(6, 7, 8, 9, 0),
            )
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { num ->
                        Button(
                            onClick = { onDigit(num) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("num_key_$num"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WorksheetWhite,
                                contentColor = InkDark,
                            ),
                            border = BorderStroke(1.dp, WorksheetBorderStrong),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(
                                text = num.toString(),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onClear,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Clear")
                }
                OutlinedButton(
                    onClick = onBackspace,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                    )
                }
                if (onDone != null) {
                    Button(
                        onClick = onDone,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Next")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlphabetKeypadPanel(
    letters: List<Char>,
    onSelect: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, WorksheetBorder),
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            letters.forEach { ch ->
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(ch) }
                        .testTag("alpha_key_$ch"),
                    shape = RoundedCornerShape(12.dp),
                    color = WorksheetWhite,
                    border = BorderStroke(1.dp, WorksheetBorderStrong),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = ch.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = InkDark,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArrowKeypadPanel(
    directions: List<ArrowDirection>,
    onSelect: (ArrowDirection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, WorksheetBorder),
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            directions.forEach { dir ->
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(dir) }
                        .testTag("arrow_key_${dir.name}"),
                    shape = RoundedCornerShape(14.dp),
                    color = WorksheetWhite,
                    border = BorderStroke(1.5.dp, WorksheetBorderStrong),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ArrowDirectionGraphic(direction = dir, color = InkDark, size = 26.dp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LineMarkKeypadPanel(
    symbols: List<LineMarkSymbol>,
    onSelect: (LineMarkSymbol) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, WorksheetBorder),
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            symbols.forEach { sym ->
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(sym) }
                        .testTag("sym_key_${sym.name}"),
                    shape = RoundedCornerShape(14.dp),
                    color = WorksheetWhite,
                    border = BorderStroke(1.5.dp, WorksheetBorderStrong),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        LineMarkSymbolGraphic(symbol = sym, color = InkDark, size = 28.dp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPalettePanel(
    colors: List<EduColor>,
    selectedColor: EduColor? = null,
    onSelect: (EduColor) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, WorksheetBorder),
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            colors.forEach { eduColor ->
                val isSelected = selectedColor == eduColor
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(eduColor.color)
                        .border(
                            width = if (isSelected) 3.5.dp else 1.5.dp,
                            color = if (isSelected) InkDark else Color.White,
                            shape = CircleShape,
                        )
                        .clickable { onSelect(eduColor) }
                        .testTag("color_swatch_${eduColor.id}"),
                )
            }
        }
    }
}

sealed interface WorksheetOutcomeDialog {
    data class LevelCompleted(val level: Int, val hasNextLevel: Boolean) : WorksheetOutcomeDialog
    data class GameOver(val level: Int, val message: String) : WorksheetOutcomeDialog
    data class ActivityCompleted(val activityTitle: String, val all130Done: Boolean) : WorksheetOutcomeDialog
}

@Composable
fun WorksheetOutcomeModal(
    outcome: WorksheetOutcomeDialog,
    onNextLevel: () -> Unit,
    onRetryFreshLevel: () -> Unit,
    onBackToLevels: () -> Unit,
    onViewGrandCelebration: () -> Unit,
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = WorksheetWhite,
            border = BorderStroke(1.5.dp, WorksheetBorder),
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (outcome) {
                    is WorksheetOutcomeDialog.LevelCompleted -> {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(BrandMintLight),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Level Completed",
                                tint = BrandMint,
                                modifier = Modifier.size(42.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Awesome Job!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkDark,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Level ${outcome.level} completed with 100% accuracy!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(20.dp))
                        if (outcome.hasNextLevel) {
                            Button(
                                onClick = onNextLevel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("next_level_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("Next Level (Level ${outcome.level + 1})")
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        OutlinedButton(
                            onClick = onBackToLevels,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Level Map")
                        }
                    }

                    is WorksheetOutcomeDialog.GameOver -> {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFE4E6)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Game Over",
                                tint = BrandCoral,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Game Over!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrandCoral,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = outcome.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Let's try Level ${outcome.level} again with brand-new questions.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSubtle,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onRetryFreshLevel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("retry_fresh_level_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandCoral),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Try Fresh Level ${outcome.level}")
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onBackToLevels,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Back to Levels")
                        }
                    }

                    is WorksheetOutcomeDialog.ActivityCompleted -> {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Activity Completed",
                                tint = BrandAmber,
                                modifier = Modifier.size(44.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Activity Badge Earned!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkDark,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "You completed all 10 levels of ${outcome.activityTitle}!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(20.dp))
                        if (outcome.all130Done) {
                            Button(
                                onClick = onViewGrandCelebration,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("view_grand_celebration_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandAmber, contentColor = InkDark),
                            ) {
                                Text("See Final Achievement!")
                            }
                        } else {
                            Button(
                                onClick = onBackToLevels,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("Back to Activities")
                            }
                        }
                    }
                }
            }
        }
    }
}
