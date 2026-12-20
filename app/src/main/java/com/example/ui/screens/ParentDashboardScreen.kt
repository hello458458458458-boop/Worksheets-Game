package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ActivityId
import com.example.model.ProgressState
import com.example.ui.components.ActivityIconGraphic
import com.example.ui.components.NumericKeypadPanel
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandMint
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetWhite

@Composable
fun ParentPinDialog(
    correctPin: String,
    onPinSuccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    var enteredPin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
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
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEDE9FE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Parent PIN",
                        tint = BrandBlue,
                        modifier = Modifier.size(36.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Parent Dashboard",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDark,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Enter 4-digit PIN to access statistics\n(Default PIN is 1234)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(20.dp))

                // PIN dot indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(4) { i ->
                        val isFilled = i < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(if (isFilled) BrandBlue else WorksheetWhite)
                                .border(2.dp, if (isFilled) BrandBlue else WorksheetBorder, CircleShape),
                        )
                    }
                }

                if (showError) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Incorrect PIN. Try 1234",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandCoral,
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Numeric Keypad for PIN
                NumericKeypadPanel(
                    onDigit = { digit ->
                        showError = false
                        if (enteredPin.length < 4) {
                            enteredPin += digit.toString()
                            if (enteredPin.length == 4) {
                                if (enteredPin == correctPin) {
                                    onPinSuccess()
                                } else {
                                    showError = true
                                    enteredPin = ""
                                }
                            }
                        }
                    },
                    onBackspace = {
                        showError = false
                        if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                    },
                    onClear = {
                        showError = false
                        enteredPin = ""
                    },
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
fun ParentDashboardScreen(
    progress: ProgressState,
    onUpdatePin: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var showChangePinDialog by remember { mutableStateOf(false) }
    var newPinDraft by remember { mutableStateOf("") }
    var pinChangedSuccess by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("parent_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Home",
                                tint = InkDark,
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Parent Dashboard",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkDark,
                        )
                    }
                    OutlinedButton(
                        onClick = { showChangePinDialog = true },
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Change PIN")
                    }
                }
            }

            // Overview Metric Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricCard(
                        title = "Total Time",
                        value = progress.timeSpentFormatted(),
                        icon = Icons.Rounded.Schedule,
                        tint = BrandBlue,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        title = "Levels Completed",
                        value = "${progress.totalCompletedLevels}/130",
                        icon = Icons.Rounded.CheckCircle,
                        tint = BrandMint,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        title = "Overall Accuracy",
                        value = "${progress.overallAccuracyPercent}%",
                        icon = Icons.Rounded.TrendingUp,
                        tint = BrandAmber,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Practice Recommendations Section
            item {
                val recommendations = progress.practiceRecommendations()
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = BrandAmber,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Recommended Extra Practice",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkDark,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Based on completion speed and accuracy, the child may benefit from extra practice in:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            recommendations.forEach { act ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = WorksheetWhite,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        ActivityIconGraphic(activityId = act, size = 32.dp)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = act.shortTitle,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkDark,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = "${progress.activityAccuracyPercent(act)}% accuracy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Per-Activity Breakdown Section Heading
            item {
                Text(
                    text = "Per-Activity Performance",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDark,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            // Activity Stats Items
            items(ActivityId.entries, key = { it.name }) { activity ->
                val completed = progress.completedCount(activity)
                val accuracy = progress.activityAccuracyPercent(activity)
                val timeSec = progress.timeSpentSeconds[activity] ?: 0
                val mins = timeSec / 60
                val secs = timeSec % 60
                val timeStr = if (mins > 0) "$mins m $secs s" else "$secs s"

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WorksheetWhite,
                    border = BorderStroke(1.dp, WorksheetBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ActivityIconGraphic(activityId = activity, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = activity.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkDark,
                                )
                                Text(
                                    text = "$accuracy% Accuracy",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (accuracy >= 80) BrandMint else if (accuracy >= 50) BrandBlue else BrandCoral,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (completed / 10f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = activity.accentColor,
                                trackColor = Color(0xFFE2E8F0),
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Completed: $completed / 10 levels",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                )
                                Text(
                                    text = "Time: $timeStr",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSubtle,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChangePinDialog) {
        AlertDialogWithPinInput(
            onDismiss = {
                showChangePinDialog = false
                pinChangedSuccess = false
                newPinDraft = ""
            },
            onSave = { pin ->
                if (pin.length == 4) {
                    onUpdatePin(pin)
                    pinChangedSuccess = true
                    showChangePinDialog = false
                }
            },
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = WorksheetWhite,
        border = BorderStroke(1.dp, WorksheetBorder),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = InkDark,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AlertDialogWithPinInput(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Parent PIN") },
        text = {
            Column {
                Text("Enter a new 4-digit PIN code:")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pin = it },
                    label = { Text("4-Digit PIN") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(pin) },
                enabled = pin.length == 4,
            ) {
                Text("Save PIN")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
