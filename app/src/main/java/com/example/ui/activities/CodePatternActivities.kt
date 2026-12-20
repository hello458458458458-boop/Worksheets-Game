package com.example.ui.activities

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.WorksheetEngine
import com.example.model.ArrowDirection
import com.example.model.LineMarkSymbol
import com.example.model.WorksheetLevelData.ArrowColorPatternLevel
import com.example.model.WorksheetLevelData.ColorSymbolCodeLevel
import com.example.model.WorksheetLevelData.NumberColorCodeLevel
import com.example.model.WorksheetLevelData.SymbolAlphaLevel
import com.example.ui.components.AlphabetKeypadPanel
import com.example.ui.components.AnswerSquareBox
import com.example.ui.components.ArrowDirectionGraphic
import com.example.ui.components.ArrowKeypadPanel
import com.example.ui.components.ColorPalettePanel
import com.example.ui.components.LineMarkKeypadPanel
import com.example.ui.components.LineMarkSymbolGraphic
import com.example.ui.components.WorksheetPaperCard
import com.example.ui.components.WorksheetSymbolGraphic
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.EduColor
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.WorksheetBorder
import com.example.ui.theme.WorksheetBorderStrong
import com.example.ui.theme.WorksheetWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SymbolAlphaActivityView(
    data: SymbolAlphaLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val answers = remember(data.questionId) { mutableStateMapOf<Pair<Int, Int>, Char>() }
    var activeCell by remember(data.questionId) { mutableStateOf<Pair<Int, Int>?>(0 to 0) }

    val totalCells = data.rows.sumOf { it.size }
    val allFilled = answers.size == totalCells

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // Top Reference Key Box
            Surface(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, InkDark),
                color = WorksheetWhite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    data.keyMappings.forEach { item ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            WorksheetSymbolGraphic(
                                symbol = item.symbol,
                                color = item.color.color,
                                size = 26.dp,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.letter.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDark,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Symbol sequence rows
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                data.rows.forEachIndexed { rowIdx, row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEachIndexed { colIdx, item ->
                            val cellKey = rowIdx to colIdx
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                WorksheetSymbolGraphic(
                                    symbol = item.symbol,
                                    color = item.color.color,
                                    size = 30.dp,
                                )
                                Spacer(Modifier.height(6.dp))
                                AnswerSquareBox(
                                    text = answers[cellKey]?.toString() ?: "",
                                    isActive = activeCell == cellKey,
                                    onClick = {
                                        onTapSound()
                                        activeCell = cellKey
                                    },
                                    visualSize = 40.dp,
                                    modifier = Modifier.testTag("sa_cell_${rowIdx}_$colIdx"),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Alphabet Keypad
        val letters = remember(data.questionId) {
            data.keyMappings.map { it.letter }.distinct().sorted()
        }
        AlphabetKeypadPanel(
            letters = letters,
            onSelect = { ch ->
                onTapSound()
                val target = activeCell ?: (0 to 0)
                answers[target] = ch
                activeCell = findNextEmptyCell(data.rows.map { it.size }, answers, target)
            },
        )

        Button(
            onClick = { onSubmitResult(WorksheetEngine.validateSymbolAlpha(data, answers)) },
            enabled = allFilled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allFilled) "Check Answers" else "Fill all ${totalCells - answers.size} boxes",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArrowColorPatternActivityView(
    data: ArrowColorPatternLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val answers = remember(data.questionId) { mutableStateMapOf<Pair<Int, Int>, ArrowDirection>() }
    var activeCell by remember(data.questionId) { mutableStateOf<Pair<Int, Int>?>(0 to 0) }
    val totalCells = data.rows.sumOf { it.size }
    val allFilled = answers.size == totalCells

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // Top colored circular direction indicators
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                data.keyMappings.forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(item.color.color),
                        contentAlignment = Alignment.Center,
                    ) {
                        ArrowDirectionGraphic(
                            direction = item.direction,
                            color = if (item.color == EduColor.YELLOW || item.color == EduColor.LIME) InkDark else Color.White,
                            size = 22.dp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Rows: colored blocks on left, arrow boxes on right
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                data.rows.forEachIndexed { rowIdx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            row.forEach { item ->
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(item.color.color),
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            row.indices.forEach { colIdx ->
                                val cellKey = rowIdx to colIdx
                                val chosenDir = answers[cellKey]
                                val isActive = activeCell == cellKey
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (isActive) BrandBlueLight else WorksheetWhite)
                                        .border(
                                            width = if (isActive) 2.dp else 1.2.dp,
                                            color = if (isActive) BrandBlue else WorksheetBorderStrong,
                                            shape = RoundedCornerShape(7.dp),
                                        )
                                        .clickable {
                                            onTapSound()
                                            activeCell = cellKey
                                        }
                                        .testTag("acp_cell_${rowIdx}_$colIdx"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (chosenDir != null) {
                                        ArrowDirectionGraphic(direction = chosenDir, color = InkDark, size = 18.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val directions = remember(data.questionId) { data.keyMappings.map { it.direction } }
        ArrowKeypadPanel(
            directions = directions,
            onSelect = { dir ->
                onTapSound()
                val target = activeCell ?: (0 to 0)
                answers[target] = dir
                activeCell = findNextEmptyCell(data.rows.map { it.size }, answers, target)
            },
        )

        Button(
            onClick = { onSubmitResult(WorksheetEngine.validateArrowColorPattern(data, answers)) },
            enabled = allFilled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allFilled) "Check Answers" else "Fill all ${totalCells - answers.size} boxes",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorSymbolCodeActivityView(
    data: ColorSymbolCodeLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val answers = remember(data.questionId) { mutableStateMapOf<Pair<Int, Int>, LineMarkSymbol>() }
    var activeCell by remember(data.questionId) { mutableStateOf<Pair<Int, Int>?>(0 to 0) }
    val totalCells = data.rows.sumOf { it.size }
    val allFilled = answers.size == totalCells

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // Top key card
            Surface(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, InkDark),
                color = WorksheetWhite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    data.keyMappings.forEach { item ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(item.color.color),
                            )
                            Spacer(Modifier.height(6.dp))
                            LineMarkSymbolGraphic(symbol = item.symbol, color = InkDark, size = 22.dp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = WorksheetBorderStrong)
            Spacer(Modifier.height(12.dp))

            // Colored square rows with answer boxes underneath
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                data.rows.forEachIndexed { rowIdx, row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEachIndexed { colIdx, item ->
                            val cellKey = rowIdx to colIdx
                            val chosenSym = answers[cellKey]
                            val isActive = activeCell == cellKey
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(item.color.color),
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActive) BrandBlueLight else WorksheetWhite)
                                        .border(
                                            width = if (isActive) 2.dp else 1.4.dp,
                                            color = if (isActive) BrandBlue else WorksheetBorderStrong,
                                            shape = RoundedCornerShape(8.dp),
                                        )
                                        .clickable {
                                            onTapSound()
                                            activeCell = cellKey
                                        }
                                        .testTag("csc_cell_${rowIdx}_$colIdx"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (chosenSym != null) {
                                        LineMarkSymbolGraphic(symbol = chosenSym, color = InkDark, size = 22.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val symbols = remember(data.questionId) { data.keyMappings.map { it.symbol } }
        LineMarkKeypadPanel(
            symbols = symbols,
            onSelect = { sym ->
                onTapSound()
                val target = activeCell ?: (0 to 0)
                answers[target] = sym
                activeCell = findNextEmptyCell(data.rows.map { it.size }, answers, target)
            },
        )

        Button(
            onClick = { onSubmitResult(WorksheetEngine.validateColorSymbolCode(data, answers)) },
            enabled = allFilled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allFilled) "Check Answers" else "Fill all ${totalCells - answers.size} boxes",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NumberColorCodeActivityView(
    data: NumberColorCodeLevel,
    childName: String,
    onTapSound: () -> Unit,
    onSubmitResult: (Boolean) -> Unit,
) {
    val answers = remember(data.questionId) { mutableStateMapOf<Pair<Int, Int>, EduColor>() }
    var activeCell by remember(data.questionId) { mutableStateOf<Pair<Int, Int>?>(0 to 0) }
    val totalCells = data.rows.sumOf { it.size }
    val allFilled = answers.size == totalCells

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WorksheetPaperCard(
            childName = childName,
            subtitle = data.activityId.worksheetPrompt,
            levelNumber = data.level,
        ) {
            // Number-color key circles at top
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                data.keyMappings.forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(item.color.color),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.number.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = item.color.contentColor,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Digit sequence rows + arrow + empty circles
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                data.rows.forEachIndexed { rowIdx, digits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = digits.joinToString(""),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 18.sp,
                                    letterSpacing = 1.5.sp,
                                ),
                                color = InkDark,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            digits.indices.forEach { colIdx ->
                                val cellKey = rowIdx to colIdx
                                val chosenColor = answers[cellKey]
                                val isActive = activeCell == cellKey
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(chosenColor?.color ?: WorksheetWhite)
                                        .border(
                                            width = if (isActive) 2.5.dp else 1.5.dp,
                                            color = if (isActive) BrandBlue else WorksheetBorderStrong,
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            onTapSound()
                                            activeCell = cellKey
                                        }
                                        .testTag("ncc_cell_${rowIdx}_$colIdx"),
                                )
                            }
                        }
                    }
                }
            }
        }

        val palette = remember(data.questionId) { data.keyMappings.map { it.color } }
        ColorPalettePanel(
            colors = palette,
            onSelect = { color ->
                onTapSound()
                val target = activeCell ?: (0 to 0)
                answers[target] = color
                activeCell = findNextEmptyCell(data.rows.map { it.size }, answers, target)
            },
        )

        Button(
            onClick = { onSubmitResult(WorksheetEngine.validateNumberColorCode(data, answers)) },
            enabled = allFilled,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("check_answers_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = if (allFilled) "Check Answers" else "Color all ${totalCells - answers.size} circles",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

private fun <T> findNextEmptyCell(
    rowLengths: List<Int>,
    answers: Map<Pair<Int, Int>, T>,
    current: Pair<Int, Int>,
): Pair<Int, Int>? {
    val allCells = rowLengths.indices.flatMap { r -> (0 until rowLengths[r]).map { c -> r to c } }
    val curIdx = allCells.indexOf(current)
    for (offset in 1..allCells.size) {
        val candidate = allCells[(curIdx + offset) % allCells.size]
        if (!answers.containsKey(candidate)) return candidate
    }
    return null
}
