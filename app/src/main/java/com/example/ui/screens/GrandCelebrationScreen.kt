package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ActivityId
import com.example.ui.components.ActivityIconGraphic
import com.example.ui.components.BrightSheetLogoMark
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberLight
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrandCelebrationScreen(
    childName: String,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBackHome)

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = WorksheetWhite,
            border = BorderStroke(2.dp, BrandAmber),
            shadowElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BrightSheetLogoMark(size = 64.dp)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(BrandAmberLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Grand Trophy",
                        tint = BrandAmber,
                        modifier = Modifier.size(50.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "CONGRATULATIONS!",
                    style = MaterialTheme.typography.displaySmall,
                    color = BrandBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("grand_congratulations_title"),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "You completed all 130 levels!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("grand_congratulations_subtitle"),
                )
                if (childName.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Superstar Learner: $childName",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkMuted,
                    )
                }
                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, WorksheetBorder),
                    color = WorksheetWhite,
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ActivityId.entries.forEach { act ->
                            ActivityIconGraphic(activityId = act, size = 36.dp)
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onBackHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Back to Home", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
