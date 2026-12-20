package com.example.ui.activities

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.WorksheetEngine
import com.example.model.ArrowDirection
import com.example.model.WorksheetLevelData.ColorDotCountLevel
import com.example.model.WorksheetLevelData.DiceAdditionLevel
import com.example.model.WorksheetLevelData.NumberBondItem
import com.example.model.WorksheetLevelData.NumberBondsLevel
import com.example.model.WorksheetLevelData.RobotGridLevel
import com.example.ui.components.AnswerSquareBox
import com.example.ui.components.ArrowDirectionGraphic
import com.example.ui.components.DiceFaceGraphic
import com.example.ui.components.NumericKeypadPanel
import com.example.ui.components.WorksheetPaperCard
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandSky
import com.example.ui.theme.EduColor
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetBorderStrong
import com.example.ui.theme.WorksheetWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ColorDotCountActivityView(
    data: ColorDotCountLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val inputs = remember(data.questionId) { mutableStateMapOf<EduColor, String>() }
    var activeColor by remember(data.questionId) { mutableStateOf<EduColor?>(data.targetColors.firstOrNull()?.color) }
    val allFilled = data.targetColors.all { !inputs[it.color].isNullOrEmpty() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // Large circle filled with scattered non-overlapping colored dots
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(1f),
            ) {
                val radius = size.minDimension * 0.47f
                drawCircle(color = WorksheetWhite, radius = radius, center = center)
                drawCircle(color = InkDark, radius = radius, center = center, style = Stroke(width = 3.5f))
                val dotR = when {
                    data.dots.size <= 16 -> radius * 0.088f
                    data.dots.size <= 30 -> radius * 0.072f
                    data.dots.size <= 44 -> radius * 0.060f
                    else -> radius * 0.052f
                }
                data.dots.forEach { dot ->
                    drawCircle(
                        color = dot.color.color,
                        radius = dotR,
                        center = Offset(center.x + dot.x * radius, center.y + dot.y * radius),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Color reference rows underneath (2 columns)
            val chunked = data.targetColors.chunked(2)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                chunked.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        pair.forEach { target ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(target.color.color),
                                )
                                Text(
                                    text = "=",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkDark,
                                )
                                AnswerSquareBox(
                                    text = inputs[target.color] ?: "",
                                    isActive = activeColor == target.color,
                                    onClick = {
                                        onTapSound()
                                        activeColor = target.color
                                    },
                                    visualSize = 42.dp,
                                    modifier = Modifier.testTag("cdc_input_${target.color.id}"),
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.width(96.dp))
                        }
                    }
                }
            }
        }

        NumericKeypadPanel(
            onDigit = { digit ->
                onTapSound()
                val cur = activeColor ?: return@NumericKeypadPanel
                val existing = inputs[cur] ?: ""
                if (existing.length < 2) {
                    inputs[cur] = existing + digit.toString()
                }
            },
            onBackspace = {
                onTapSound()
                val cur = activeColor ?: return@NumericKeypadPanel
                val existing = inputs[cur] ?: ""
                if (existing.isNotEmpty()) inputs[cur] = existing.dropLast(1)
            },
            onClear = {
                onTapSound()
                activeColor?.let { inputs.remove(it) }
            },
            onDone = {
                onTapSound()
                val idx = data.targetColors.indexOfFirst { it.color == activeColor }
                if (idx >= 0) {
                    activeColor = data.targetColors[(idx + 1) % data.targetColors.size].color
                }
            },
        )

        Button(
            onClick = {
                val parsed = data.targetColors.associate { it.color to (inputs[it.color]?.toIntOrNull() ?: -1) }
                onSubmitResult(WorksheetEngine.validateColorDotCount(data, parsed))
            },
            enabled = allFilled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allFilled) "Check Answers" else "Enter counts for all colors",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
fun DiceAdditionActivityView(
    data: DiceAdditionLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val inputs = remember(data.questionId) { mutableStateMapOf<Int, String>() }
    var activeIdx by remember(data.questionId) { mutableStateOf(0) }
    val allFilled = data.questions.indices.all { !inputs[it].isNullOrEmpty() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // 2 columns x 4 rows = 8 dice questions
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                for (row in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (col in 0 until 2) {
                            val idx = row * 2 + col
                            val q = data.questions[idx]
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (activeIdx == idx) Color(0xFFF8FAFC) else Color.Transparent)
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                DiceFaceGraphic(dots = q.leftDots, color = q.leftColor, size = 34.dp)
                                Text("+", fontWeight = FontWeight.Bold, color = InkDark, modifier = Modifier.padding(horizontal = 3.dp))
                                DiceFaceGraphic(dots = q.rightDots, color = q.rightColor, size = 34.dp)
                                Text("=", fontWeight = FontWeight.Bold, color = InkDark, modifier = Modifier.padding(horizontal = 3.dp))
                                AnswerSquareBox(
                                    text = inputs[idx] ?: "",
                                    isActive = activeIdx == idx,
                                    onClick = {
                                        onTapSound()
                                        activeIdx = idx
                                    },
                                    visualSize = 36.dp,
                                    modifier = Modifier.testTag("dice_input_$idx"),
                                )
                            }
                        }
                    }
                }
            }
        }

        NumericKeypadPanel(
            onDigit = { digit ->
                onTapSound()
                val cur = inputs[activeIdx] ?: ""
                if (cur.length < 2) inputs[activeIdx] = cur + digit.toString()
            },
            onBackspace = {
                onTapSound()
                val cur = inputs[activeIdx] ?: ""
                if (cur.isNotEmpty()) inputs[activeIdx] = cur.dropLast(1)
            },
            onClear = {
                onTapSound()
                inputs.remove(activeIdx)
            },
            onDone = {
                onTapSound()
                activeIdx = (activeIdx + 1) % data.questions.size
            },
        )

        Button(
            onClick = {
                val parsed = data.questions.indices.associateWith { inputs[it]?.toIntOrNull() ?: -1 }
                onSubmitResult(WorksheetEngine.validateDiceAddition(data, parsed))
            },
            enabled = allFilled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allFilled) "Check Answers" else "Answer all 8 questions",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RobotGridActivityView(
    data: RobotGridLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val commands = remember(data.questionId) { mutableStateListOf<ArrowDirection>() }
    var robotPos by remember(data.questionId) { mutableStateOf(data.startRow to data.startCol) }
    var isAnimating by remember(data.questionId) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // Square grid
            val hintSet = remember(data.questionId) { data.hintPath.toSet() }
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .aspectRatio(1f)
                    .border(1.5.dp, WorksheetBorderStrong, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp)),
            ) {
                for (r in 0 until data.gridSize) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (c in 0 until data.gridSize) {
                            val cell = r to c
                            val isRobot = robotPos == cell
                            val isStar = (data.starRow to data.starCol) == cell
                            val isObstacle = cell in data.obstacles
                            val isHint = cell in hintSet

                            val bg = when {
                                isObstacle -> Color(0xFFFEE2E2)
                                isHint -> Color(0xFFEFF6FF)
                                else -> WorksheetWhite
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(bg)
                                    .border(0.75.dp, WorksheetBorder),
                                contentAlignment = Alignment.Center,
                            ) {
                                when {
                                    isRobot -> Icon(
                                        imageVector = Icons.Rounded.SmartToy,
                                        contentDescription = "Robot",
                                        tint = BrandBlue,
                                        modifier = Modifier.size(30.dp),
                                    )
                                    isStar -> Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "Destination Star",
                                        tint = BrandAmber,
                                        modifier = Modifier.size(30.dp),
                                    )
                                    isObstacle -> Icon(
                                        imageVector = Icons.Rounded.Block,
                                        contentDescription = "Obstacle",
                                        tint = BrandCoral,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Arrow code boxes
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = "Arrow code (${commands.size}/${data.maxSteps}):",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkDark,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val slotCount = maxOf(6, minOf(data.maxSteps, commands.size + 1))
                    for (i in 0 until slotCount) {
                        val cmd = commands.getOrNull(i)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (cmd != null) BrandBlueLight else WorksheetWhite)
                                .border(1.2.dp, WorksheetBorderStrong, RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (cmd != null) {
                                ArrowDirectionGraphic(direction = cmd, color = BrandBlue, size = 18.dp)
                            }
                        }
                    }
                }
            }
        }

        // Controls: 4 cardinal direction buttons + Backspace + Clear
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, WorksheetBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val dirs = listOf(ArrowDirection.LEFT, ArrowDirection.UP, ArrowDirection.DOWN, ArrowDirection.RIGHT)
                dirs.forEach { dir ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isAnimating && commands.size < data.maxSteps) {
                                onTapSound()
                                commands.add(dir)
                            }
                            .testTag("robot_dir_${dir.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = WorksheetWhite,
                        border = BorderStroke(1.5.dp, WorksheetBorderStrong),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ArrowDirectionGraphic(direction = dir, color = InkDark, size = 24.dp)
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        onTapSound()
                        if (commands.isNotEmpty()) commands.removeAt(commands.lastIndex)
                    },
                    enabled = !isAnimating && commands.isNotEmpty(),
                    modifier = Modifier.height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Undo")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = {
                    onTapSound()
                    commands.clear()
                    robotPos = data.startRow to data.startCol
                },
                enabled = !isAnimating && commands.isNotEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Clear")
            }
            Button(
                onClick = {
                    if (isAnimating || commands.isEmpty()) return@Button
                    isAnimating = true
                    val sim = WorksheetEngine.simulateRobotPath(data, commands.toList())
                    scope.launch {
                        for (pos in sim.visitedCells) {
                            robotPos = pos
                            delay(240L)
                        }
                        isAnimating = false
                        onSubmitResult(sim.reachedStar && !sim.crashed)
                    }
                },
                enabled = !isAnimating && commands.isNotEmpty(),
                modifier = Modifier
                    .weight(1.6f)
                    .height(52.dp)
                    .testTag("robot_play_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandMint),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (isAnimating) "Moving..." else "Play Robot", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun NumberBondsActivityView(
    data: NumberBondsLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val topInputs = remember(data.questionId) { mutableStateMapOf<Int, String>() }
    val leftInputs = remember(data.questionId) { mutableStateMapOf<Int, String>() }
    val rightInputs = remember(data.questionId) { mutableStateMapOf<Int, String>() }

    // Pair of (bondIndex, slot: 0=top, 1=left, 2=right)
    val allMissingSlots = remember(data.questionId) {
        buildList {
            data.bonds.forEachIndexed { idx, b ->
                if (b.missingTop) add(idx to 0)
                if (b.missingLeft) add(idx to 1)
                if (b.missingRight) add(idx to 2)
            }
        }
    }
    var activeSlot by remember(data.questionId) { mutableStateOf(allMissingSlots.firstOrNull()) }

    fun getSlotText(slot: Pair<Int, Int>): String = when (slot.second) {
        0 -> topInputs[slot.first] ?: ""
        1 -> leftInputs[slot.first] ?: ""
        else -> rightInputs[slot.first] ?: ""
    }

    fun setSlotText(slot: Pair<Int, Int>, value: String) {
        when (slot.second) {
            0 -> if (value.isEmpty()) topInputs.remove(slot.first) else topInputs[slot.first] = value
            1 -> if (value.isEmpty()) leftInputs.remove(slot.first) else leftInputs[slot.first] = value
            else -> if (value.isEmpty()) rightInputs.remove(slot.first) else rightInputs[slot.first] = value
        }
    }

    val allFilled = allMissingSlots.all { getSlotText(it).isNotEmpty() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            val rows = data.bonds.chunked(2)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                rows.forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        pair.forEachIndexed { colIdx, bond ->
                            val bondIdx = rowIdx * 2 + colIdx
                            NumberBondCard(
                                bond = bond,
                                bondIdx = bondIdx,
                                topInput = topInputs[bondIdx] ?: "",
                                leftInput = leftInputs[bondIdx] ?: "",
                                rightInput = rightInputs[bondIdx] ?: "",
                                activeSlot = activeSlot,
                                onSelectSlot = { slot ->
                                    onTapSound()
                                    activeSlot = slot
                                },
                            )
                        }
                    }
                }
            }
        }

        NumericKeypadPanel(
            onDigit = { digit ->
                onTapSound()
                val slot = activeSlot ?: return@NumericKeypadPanel
                val cur = getSlotText(slot)
                if (cur.length < 2) setSlotText(slot, cur + digit.toString())
            },
            onBackspace = {
                onTapSound()
                val slot = activeSlot ?: return@NumericKeypadPanel
                val cur = getSlotText(slot)
                if (cur.isNotEmpty()) setSlotText(slot, cur.dropLast(1))
            },
            onClear = {
                onTapSound()
                activeSlot?.let { setSlotText(it, "") }
            },
            onDone = {
                onTapSound()
                val curIdx = allMissingSlots.indexOf(activeSlot)
                if (curIdx >= 0 && allMissingSlots.isNotEmpty()) {
                    activeSlot = allMissingSlots[(curIdx + 1) % allMissingSlots.size]
                }
            },
        )

        Button(
            onClick = {
                val topParsed = topInputs.mapValues { it.value.toIntOrNull() ?: -1 }
                val leftParsed = leftInputs.mapValues { it.value.toIntOrNull() ?: -1 }
                val rightParsed = rightInputs.mapValues { it.value.toIntOrNull() ?: -1 }
                onSubmitResult(WorksheetEngine.validateNumberBonds(data, topParsed, leftParsed, rightParsed))
            },
            enabled = allFilled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allFilled) "Check Answers" else "Fill all missing circles",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun NumberBondCard(
    bond: NumberBondItem,
    bondIdx: Int,
    topInput: String,
    leftInput: String,
    rightInput: String,
    activeSlot: Pair<Int, Int>?,
    onSelectSlot: (Pair<Int, Int>) -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .width(140.dp)
            .height(114.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topCenter = Offset(size.width * 0.5f, 24.dp.toPx())
            val leftCenter = Offset(size.width * 0.24f, size.height - 24.dp.toPx())
            val rightCenter = Offset(size.width * 0.76f, size.height - 24.dp.toPx())
            drawLine(InkDark, topCenter, leftCenter, strokeWidth = 3f)
            drawLine(InkDark, topCenter, rightCenter, strokeWidth = 3f)
        }

        // Top total circle
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .minimumInteractiveComponentSize()
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    if (bond.missingTop && activeSlot == (bondIdx to 0)) BrandBlueLight
                    else if (bond.missingTop) WorksheetWhite
                    else bond.circleColor.color
                )
                .border(
                    width = if (bond.missingTop && activeSlot == (bondIdx to 0)) 2.5.dp else 1.8.dp,
                    color = if (bond.missingTop && activeSlot == (bondIdx to 0)) BrandBlue else bond.circleColor.color,
                    shape = CircleShape,
                )
                .then(
                    if (bond.missingTop) Modifier.clickable { onSelectSlot(bondIdx to 0) }.testTag("nb_${bondIdx}_top")
                    else Modifier
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (bond.missingTop) topInput.ifEmpty { "?" } else bond.total.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                color = if (bond.missingTop) (if (topInput.isEmpty()) InkSubtle else InkDark) else bond.circleColor.contentColor,
            )
        }

        // Bottom left circle
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp)
                .minimumInteractiveComponentSize()
                .size(44.dp)
                .clip(CircleShape)
                .background(if (bond.missingLeft && activeSlot == (bondIdx to 1)) BrandBlueLight else WorksheetWhite)
                .border(
                    width = if (bond.missingLeft && activeSlot == (bondIdx to 1)) 2.5.dp else 1.5.dp,
                    color = if (bond.missingLeft && activeSlot == (bondIdx to 1)) BrandBlue else InkDark,
                    shape = CircleShape,
                )
                .then(
                    if (bond.missingLeft) Modifier.clickable { onSelectSlot(bondIdx to 1) }.testTag("nb_${bondIdx}_left")
                    else Modifier
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (bond.missingLeft) leftInput.ifEmpty { "?" } else bond.left.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                color = if (bond.missingLeft && leftInput.isEmpty()) InkSubtle else InkDark,
            )
        }

        // Bottom right circle
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp)
                .minimumInteractiveComponentSize()
                .size(44.dp)
                .clip(CircleShape)
                .background(if (bond.missingRight && activeSlot == (bondIdx to 2)) BrandBlueLight else WorksheetWhite)
                .border(
                    width = if (bond.missingRight && activeSlot == (bondIdx to 2)) 2.5.dp else 1.5.dp,
                    color = if (bond.missingRight && activeSlot == (bondIdx to 2)) BrandBlue else InkDark,
                    shape = CircleShape,
                )
                .then(
                    if (bond.missingRight) Modifier.clickable { onSelectSlot(bondIdx to 2) }.testTag("nb_${bondIdx}_right")
                    else Modifier
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (bond.missingRight) rightInput.ifEmpty { "?" } else bond.right.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                color = if (bond.missingRight && rightInput.isEmpty()) InkSubtle else InkDark,
            )
        }
    }
}
