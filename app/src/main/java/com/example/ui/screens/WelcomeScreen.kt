package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.BrightSheetLogoMark
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetWhite

@Composable
fun WelcomeScreen(
    initialChildName: String,
    totalCompletedLevels: Int,
    onNameChanged: (String) -> Unit,
    onStartLearning: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nameDraft by remember(initialChildName) { mutableStateOf(initialChildName) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = WorksheetWhite,
            border = BorderStroke(1.dp, WorksheetBorder),
            shadowElevation = 3.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                BrightSheetLogoMark(size = 92.dp)
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "BrightSheet",
                    style = MaterialTheme.typography.displaySmall,
                    color = InkDark,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "13 Interactive Educational Activities\n130 Unique Worksheet Levels",
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(22.dp))

                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = {
                        nameDraft = it.take(20)
                        onNameChanged(nameDraft)
                    },
                    label = { Text("Child's Name (on worksheets)") },
                    placeholder = { Text("e.g., Maya") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("welcome_name_input"),
                )

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = onStartLearning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_learning_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = if (totalCompletedLevels > 0) "Continue Learning ($totalCompletedLevels/130)" else "Start Learning",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }

                if (totalCompletedLevels > 0) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Your worksheet progress is saved automatically.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandBlue,
                    )
                }
            }
        }
    }
}
