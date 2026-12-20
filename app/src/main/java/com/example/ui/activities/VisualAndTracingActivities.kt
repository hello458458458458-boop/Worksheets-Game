package com.example.ui.activities

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.WorksheetEngine
import com.example.model.FractionShapeType
import com.example.model.GeoMarkerShape
import com.example.model.LineMarkSymbol
import com.example.model.NormalizedPoint
import com.example.model.WorksheetLevelData.FingerTracingLevel
import com.example.model.WorksheetLevelData.FractionExercise
import com.example.model.WorksheetLevelData.FractionsLevel
import com.example.model.WorksheetLevelData.ObjectCountLevel
import com.example.model.WorksheetLevelData.ShapeColorMarkLevel
import com.example.model.WorksheetLevelData.ShapeColorRecogLevel
import com.example.ui.components.AnswerSquareBox
import com.example.ui.components.GeoMarkerShapeGraphic
import com.example.ui.components.LineMarkSymbolGraphic
import com.example.ui.components.NumericKeypadPanel
import com.example.ui.components.WorksheetPaperCard
import com.example.ui.components.drawCountingObject
import com.example.ui.components.drawGeoMarkerOutline
import com.example.ui.components.drawLineMarkSymbol
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandMint
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetBorderStrong
import com.example.ui.theme.WorksheetWhite
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShapeColorMarkActivityView(
    data: ShapeColorMarkLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    var selectedMarker by remember(data.questionId) { mutableStateOf(data.rules.first().marker) }
    val cellSelections = remember(data.questionId) { mutableStateMapOf<Int, LineMarkSymbol>() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // Top Reference Row (selectable marker tools!)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                data.rules.forEach { rule ->
                    val isSelected = selectedMarker == rule.marker
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onTapSound()
                                selectedMarker = rule.marker
                            }
                            .testTag("scm_tool_${rule.marker.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) BrandBlueLight else WorksheetWhite,
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.2.dp,
                            color = if (isSelected) BrandBlue else WorksheetBorderStrong,
                        ),
                    ) {
                        Box(
                            modifier = Modifier.padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(rule.color.color),
                            )
                            LineMarkSymbolGraphic(
                                symbol = rule.marker,
                                color = InkDark,
                                size = 34.dp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = InkDark, thickness = 1.5.dp)
            Spacer(Modifier.height(12.dp))

            // Colored dot grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                for (r in 0 until data.rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        for (c in 0 until data.cols) {
                            val idx = r * data.cols + c
                            val dotColor = data.gridColors[idx]
                            val applied = cellSelections[idx]
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onTapSound()
                                        if (applied == selectedMarker) {
                                            cellSelections.remove(idx)
                                        } else {
                                            cellSelections[idx] = selectedMarker
                                        }
                                    }
                                    .testTag("scm_dot_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.size(32.dp)) {
                                    val dotR = size.minDimension * 0.34f
                                    drawCircle(color = dotColor.color, radius = dotR, center = center)
                                    if (applied != null) {
                                        drawLineMarkSymbol(
                                            symbol = applied,
                                            color = InkDark,
                                            center = center,
                                            r = size.minDimension * 0.44f,
                                            strokeWidth = 3.2f,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val ruleColors = remember(data.questionId) { data.rules.map { it.color }.toSet() }
        val expectedMarks = remember(data.questionId) { data.gridColors.count { it in ruleColors } }

        Button(
            onClick = { onSubmitResult(WorksheetEngine.validateShapeColorMark(data, cellSelections)) },
            enabled = cellSelections.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = "Check Answers (${cellSelections.size}/$expectedMarks marked)",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
fun ObjectCountActivityView(
    data: ObjectCountLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val inputs = remember(data.questionId) { mutableStateMapOf<Int, String>() }
    var activePanel by remember(data.questionId) { mutableStateOf(0) }
    val highlightedPerPanel = remember(data.questionId) { mutableStateMapOf<Int, Set<Int>>() }
    val allFilled = data.panels.indices.all { !inputs[it].isNullOrEmpty() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            val rows = data.panels.chunked(2)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rows.forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEachIndexed { colIdx, panel ->
                            val panelIdx = rowIdx * 2 + colIdx
                            val highlighted = highlightedPerPanel[panelIdx].orEmpty()
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(140.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.2.dp, WorksheetBorderStrong),
                                color = WorksheetWhite,
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .pointerInput(data.questionId, panelIdx) {
                                                detectTapGestures { tap ->
                                                    val nx = tap.x / size.width
                                                    val ny = tap.y / size.height
                                                    var bestIdx = -1
                                                    var bestDist = Float.MAX_VALUE
                                                    panel.positions.forEachIndexed { i, pos ->
                                                        val d = hypot((nx - pos.x).toDouble(), (ny - pos.y).toDouble()).toFloat()
                                                        if (d < 0.16f && d < bestDist) {
                                                            bestDist = d
                                                            bestIdx = i
                                                        }
                                                    }
                                                    if (bestIdx >= 0) {
                                                        onTapSound()
                                                        val cur = highlightedPerPanel[panelIdx].orEmpty()
                                                        highlightedPerPanel[panelIdx] =
                                                            if (bestIdx in cur) cur - bestIdx else cur + bestIdx
                                                    }
                                                }
                                            },
                                    ) {
                                        val objR = when {
                                            panel.positions.size <= 6 -> 15.dp.toPx()
                                            panel.positions.size <= 12 -> 12.dp.toPx()
                                            else -> 9.5.dp.toPx()
                                        }
                                        panel.positions.forEachIndexed { i, pos ->
                                            drawCountingObject(
                                                type = panel.objectType,
                                                center = Offset(pos.x * size.width, pos.y * size.height),
                                                r = objR,
                                                highlighted = i in highlighted,
                                            )
                                        }
                                    }

                                    // Answer box in bottom right
                                    AnswerSquareBox(
                                        text = inputs[panelIdx] ?: "",
                                        isActive = activePanel == panelIdx,
                                        onClick = {
                                            onTapSound()
                                            activePanel = panelIdx
                                        },
                                        visualSize = 36.dp,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .testTag("oc_input_$panelIdx"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        NumericKeypadPanel(
            onDigit = { digit ->
                onTapSound()
                val cur = inputs[activePanel] ?: ""
                if (cur.length < 2) inputs[activePanel] = cur + digit.toString()
            },
            onBackspace = {
                onTapSound()
                val cur = inputs[activePanel] ?: ""
                if (cur.isNotEmpty()) inputs[activePanel] = cur.dropLast(1)
            },
            onClear = {
                onTapSound()
                inputs.remove(activePanel)
            },
            onDone = {
                onTapSound()
                activePanel = (activePanel + 1) % data.panels.size
            },
        )

        Button(
            onClick = {
                val parsed = data.panels.indices.associateWith { inputs[it]?.toIntOrNull() ?: -1 }
                onSubmitResult(WorksheetEngine.validateObjectCount(data, parsed))
            },
            enabled = allFilled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allFilled) "Check Answers" else "Enter counts for all boxes",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShapeColorRecogActivityView(
    data: ShapeColorRecogLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    var selectedShape by remember(data.questionId) { mutableStateOf(data.rules.first().shape) }
    val cellSelections = remember(data.questionId) { mutableStateMapOf<Int, GeoMarkerShape>() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // Top Reference geometric shapes with colored dot inside
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                data.rules.forEach { rule ->
                    val isSelected = selectedShape == rule.shape
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onTapSound()
                                selectedShape = rule.shape
                            }
                            .testTag("scr_tool_${rule.shape.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) BrandBlueLight else WorksheetWhite,
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.2.dp,
                            color = if (isSelected) BrandBlue else WorksheetBorderStrong,
                        ),
                    ) {
                        Box(
                            modifier = Modifier.padding(6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            GeoMarkerShapeGraphic(
                                shape = rule.shape,
                                strokeColor = InkDark,
                                innerDotColor = rule.color.color,
                                size = 40.dp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Grid of colorful dots
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                for (r in 0 until data.rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        for (c in 0 until data.cols) {
                            val idx = r * data.cols + c
                            val dotColor = data.gridColors[idx]
                            val appliedShape = cellSelections[idx]
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .clickable {
                                        onTapSound()
                                        if (appliedShape == selectedShape) {
                                            cellSelections.remove(idx)
                                        } else {
                                            cellSelections[idx] = selectedShape
                                        }
                                    }
                                    .testTag("scr_dot_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.size(34.dp)) {
                                    drawCircle(
                                        color = dotColor.color,
                                        radius = size.minDimension * 0.22f,
                                        center = center,
                                    )
                                    if (appliedShape != null) {
                                        drawGeoMarkerOutline(
                                            shape = appliedShape,
                                            color = InkDark,
                                            center = center,
                                            r = size.minDimension * 0.45f,
                                            strokeWidth = 3f,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val ruleColors = remember(data.questionId) { data.rules.map { it.color }.toSet() }
        val expectedMarks = remember(data.questionId) { data.gridColors.count { it in ruleColors } }

        Button(
            onClick = { onSubmitResult(WorksheetEngine.validateShapeColorRecog(data, cellSelections)) },
            enabled = cellSelections.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = "Check Answers (${cellSelections.size}/$expectedMarks matched)",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
fun FractionsActivityView(
    data: FractionsLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val selectedSections = remember(data.questionId) { mutableStateMapOf<Int, Set<Int>>() }
    val allTouched = data.items.indices.all { !selectedSections[it].isNullOrEmpty() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            val rows = data.items.chunked(2)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                rows.forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        pair.forEachIndexed { colIdx, item ->
                            val itemIdx = rowIdx * 2 + colIdx
                            val chosen = selectedSections[itemIdx].orEmpty()
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f),
                            ) {
                                InteractiveFractionShape(
                                    exercise = item,
                                    selectedIndices = chosen,
                                    onToggleSection = { sectionIdx ->
                                        onTapSound()
                                        val cur = selectedSections[itemIdx].orEmpty()
                                        selectedSections[itemIdx] =
                                            if (sectionIdx in cur) cur - sectionIdx else cur + sectionIdx
                                    },
                                    modifier = Modifier.testTag("fraction_shape_$itemIdx"),
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Color",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = item.numerator.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkDark,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(18.dp)
                                                .height(2.dp)
                                                .background(InkDark),
                                        )
                                        Text(
                                            text = item.denominator.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkDark,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { onSubmitResult(WorksheetEngine.validateFractions(data, selectedSections)) },
            enabled = allTouched,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allTouched) "Check Answers" else "Color a part of every shape",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun InteractiveFractionShape(
    exercise: FractionExercise,
    selectedIndices: Set<Int>,
    onToggleSection: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(104.dp)
            .pointerInput(exercise) {
                detectTapGestures { tap ->
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val sectionIdx = when (exercise.shapeType) {
                        FractionShapeType.CIRCLE -> {
                            val dx = tap.x - w / 2f
                            val dy = tap.y - h / 2f
                            val dist = hypot(dx.toDouble(), dy.toDouble())
                            if (dist > w * 0.48) -1
                            else {
                                // Angle clockwise starting from top (-90 deg)
                                var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0
                                if (deg < 0) deg += 360.0
                                val sweep = 360.0 / exercise.denominator
                                (deg / sweep).toInt().coerceIn(0, exercise.denominator - 1)
                            }
                        }
                        FractionShapeType.RECTANGLE -> {
                            val barW = w / exercise.denominator
                            (tap.x / barW).toInt().coerceIn(0, exercise.denominator - 1)
                        }
                        FractionShapeType.SQUARE_GRID -> {
                            val (cols, rows) = gridDimensionsFor(exercise.denominator)
                            val col = (tap.x / (w / cols)).toInt().coerceIn(0, cols - 1)
                            val row = (tap.y / (h / rows)).toInt().coerceIn(0, rows - 1)
                            (row * cols + col).coerceIn(0, exercise.denominator - 1)
                        }
                    }
                    if (sectionIdx >= 0) onToggleSection(sectionIdx)
                }
            },
    ) {
        val strokeColor = InkDark
        val fill = exercise.fillColor.color.copy(alpha = 0.85f)
        when (exercise.shapeType) {
            FractionShapeType.CIRCLE -> {
                val pad = 4.dp.toPx()
                val diameter = size.minDimension - pad * 2
                val topLeft = Offset(pad, pad)
                val arcSize = Size(diameter, diameter)
                val sweep = 360f / exercise.denominator
                for (i in 0 until exercise.denominator) {
                    val startAngle = -90f + i * sweep
                    drawArc(
                        color = if (i in selectedIndices) fill else WorksheetWhite,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = topLeft,
                        size = arcSize,
                    )
                    drawArc(
                        color = strokeColor,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 2.5f),
                    )
                }
            }
            FractionShapeType.RECTANGLE -> {
                val pad = 4.dp.toPx()
                val rectTop = size.height * 0.16f
                val rectH = size.height * 0.68f
                val rectW = size.width - pad * 2
                val partW = rectW / exercise.denominator
                for (i in 0 until exercise.denominator) {
                    val x = pad + i * partW
                    drawRect(
                        color = if (i in selectedIndices) fill else WorksheetWhite,
                        topLeft = Offset(x, rectTop),
                        size = Size(partW, rectH),
                    )
                    drawRect(
                        color = strokeColor,
                        topLeft = Offset(x, rectTop),
                        size = Size(partW, rectH),
                        style = Stroke(width = 2.5f),
                    )
                }
            }
            FractionShapeType.SQUARE_GRID -> {
                val (cols, rows) = gridDimensionsFor(exercise.denominator)
                val pad = 4.dp.toPx()
                val gridW = size.width - pad * 2
                val gridH = size.height - pad * 2
                val cellW = gridW / cols
                val cellH = gridH / rows
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        if (idx >= exercise.denominator) continue
                        val x = pad + c * cellW
                        val y = pad + r * cellH
                        drawRect(
                            color = if (idx in selectedIndices) fill else WorksheetWhite,
                            topLeft = Offset(x, y),
                            size = Size(cellW, cellH),
                        )
                        drawRect(
                            color = strokeColor,
                            topLeft = Offset(x, y),
                            size = Size(cellW, cellH),
                            style = Stroke(width = 2.5f),
                        )
                    }
                }
            }
        }
    }
}

private fun gridDimensionsFor(denominator: Int): Pair<Int, Int> = when (denominator) {
    4 -> 2 to 2
    6 -> 3 to 2
    8 -> 4 to 2
    9 -> 3 to 3
    10 -> 5 to 2
    12 -> 4 to 3
    else -> denominator to 1
}

@Composable
fun FingerTracingActivityView(
    data: FingerTracingLevel,
    childName: String,
    onTapSound: () -> Unit,
    onStepPassedSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    var taskIndex by remember(data.questionId) { mutableIntStateOf(0) }
    val currentTask = data.tasks[taskIndex.coerceIn(0, data.tasks.lastIndex)]
    val strokesDrawn = remember(data.questionId, taskIndex) {
        mutableStateListOf<List<NormalizedPoint>>()
    }
    var activeStroke by remember(data.questionId, taskIndex) {
        mutableStateOf<List<NormalizedPoint>>(emptyList())
    }

    val allDrawnPoints = remember(strokesDrawn.size, activeStroke.size) {
        strokesDrawn.flatten() + activeStroke
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = "${currentTask.category.title} • Task ${taskIndex + 1} of ${data.tasks.size}",
            levelNumber = data.level,
        ) {
            Text(
                text = "Trace: ${currentTask.displayTitle}",
                style = MaterialTheme.typography.titleLarge,
                color = BrandBlue,
            )
            Spacer(Modifier.height(10.dp))

            // Large responsive finger-tracing canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFAFBFD))
                    .border(1.5.dp, WorksheetBorderStrong, RoundedCornerShape(16.dp)),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("tracing_canvas")
                        .pointerInput(data.questionId, taskIndex) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    val nx = (startOffset.x / size.width).coerceIn(0f, 1f)
                                    val ny = (startOffset.y / size.height).coerceIn(0f, 1f)
                                    activeStroke = listOf(NormalizedPoint(nx, ny))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val nx = (change.position.x / size.width).coerceIn(0f, 1f)
                                    val ny = (change.position.y / size.height).coerceIn(0f, 1f)
                                    activeStroke = activeStroke + NormalizedPoint(nx, ny)
                                },
                                onDragEnd = {
                                    if (activeStroke.isNotEmpty()) {
                                        strokesDrawn.add(activeStroke)
                                        activeStroke = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    if (activeStroke.isNotEmpty()) {
                                        strokesDrawn.add(activeStroke)
                                        activeStroke = emptyList()
                                    }
                                },
                            )
                        },
                ) {
                    // Subtle ruled worksheet lines
                    listOf(0.25f, 0.50f, 0.75f).forEach { yFrac ->
                        drawLine(
                            color = Color(0xFFE2E8F0),
                            start = Offset(0f, size.height * yFrac),
                            end = Offset(size.width, size.height * yFrac),
                            strokeWidth = 2f,
                            pathEffect = if (yFrac == 0.5f) PathEffect.dashPathEffect(floatArrayOf(12f, 10f)) else null,
                        )
                    }

                    // Dotted guide strokes
                    currentTask.strokes.forEach { stroke ->
                        if (stroke.size >= 2) {
                            val path = Path().apply {
                                moveTo(stroke.first().x * size.width, stroke.first().y * size.height)
                                stroke.drop(1).forEach { pt ->
                                    lineTo(pt.x * size.width, pt.y * size.height)
                                }
                            }
                            drawPath(
                                path = path,
                                color = InkSubtle,
                                style = Stroke(
                                    width = 10.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 18f)),
                                ),
                            )
                        }
                    }

                    // Start indicator dot
                    currentTask.strokes.firstOrNull()?.firstOrNull()?.let { startPt ->
                        val centerPt = Offset(startPt.x * size.width, startPt.y * size.height)
                        drawCircle(color = BrandMint, radius = 11.dp.toPx(), center = centerPt)
                        drawCircle(color = Color.White, radius = 4.dp.toPx(), center = centerPt)
                    }

                    // User drawn strokes
                    val strokesToDraw = strokesDrawn + listOf(activeStroke)
                    strokesToDraw.forEach { stroke ->
                        if (stroke.size >= 2) {
                            val path = Path().apply {
                                moveTo(stroke.first().x * size.width, stroke.first().y * size.height)
                                stroke.drop(1).forEach { pt ->
                                    lineTo(pt.x * size.width, pt.y * size.height)
                                }
                            }
                            drawPath(
                                path = path,
                                color = BrandBlue,
                                style = Stroke(
                                    width = 11.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }
                    }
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
                    strokesDrawn.clear()
                    activeStroke = emptyList()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("tracing_retry_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Retry")
            }

            Button(
                onClick = {
                    val eval = WorksheetEngine.evaluateTracing(currentTask, allDrawnPoints)
                    if (eval.passed) {
                        if (taskIndex < data.tasks.lastIndex) {
                            onStepPassedSound()
                            taskIndex += 1
                        } else {
                            onSubmitResult(true)
                        }
                    } else {
                        onSubmitResult(false)
                    }
                },
                enabled = allDrawnPoints.size >= 6,
                modifier = Modifier
                    .weight(1.6f)
                    .height(52.dp)
                    .testTag("check_answers_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(
                    text = if (taskIndex < data.tasks.lastIndex) "Next Tracing" else "Finish Tracing",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
