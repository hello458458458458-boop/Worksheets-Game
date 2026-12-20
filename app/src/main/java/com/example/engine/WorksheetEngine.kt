package com.example.engine

import com.example.engine.generators.CodeAndPatternGenerators
import com.example.engine.generators.MathAndGridGenerators
import com.example.engine.generators.TracingTemplateBank
import com.example.engine.generators.VisualAndTracingGenerators
import com.example.model.ActivityId
import com.example.model.ArrowDirection
import com.example.model.GeoMarkerShape
import com.example.model.LineMarkSymbol
import com.example.model.NormalizedPoint
import com.example.model.TracingTemplate
import com.example.model.WorksheetLevelData
import com.example.ui.theme.EduColor
import kotlin.math.hypot

object WorksheetEngine {

    fun generateLevel(
        activityId: ActivityId,
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): WorksheetLevelData {
        val safeLevel = level.coerceIn(1, ActivityId.LEVELS_PER_ACTIVITY)
        return when (activityId) {
            ActivityId.SYMBOL_ALPHA -> CodeAndPatternGenerators.generateSymbolAlpha(safeLevel, registry)
            ActivityId.COLOR_DOT_COUNT -> MathAndGridGenerators.generateColorDotCount(safeLevel, registry)
            ActivityId.DICE_ADDITION -> MathAndGridGenerators.generateDiceAddition(safeLevel, registry)
            ActivityId.ARROW_COLOR_PATTERN -> CodeAndPatternGenerators.generateArrowColorPattern(safeLevel, registry)
            ActivityId.ROBOT_GRID -> MathAndGridGenerators.generateRobotGrid(safeLevel, registry)
            ActivityId.COLOR_SYMBOL_CODE -> CodeAndPatternGenerators.generateColorSymbolCode(safeLevel, registry)
            ActivityId.NUMBER_BONDS -> MathAndGridGenerators.generateNumberBonds(safeLevel, registry)
            ActivityId.SHAPE_COLOR_MARK -> VisualAndTracingGenerators.generateShapeColorMark(safeLevel, registry)
            ActivityId.OBJECT_COUNT -> VisualAndTracingGenerators.generateObjectCount(safeLevel, registry)
            ActivityId.SHAPE_COLOR_RECOG -> VisualAndTracingGenerators.generateShapeColorRecog(safeLevel, registry)
            ActivityId.FRACTIONS -> VisualAndTracingGenerators.generateFractions(safeLevel, registry)
            ActivityId.NUMBER_COLOR_CODE -> CodeAndPatternGenerators.generateNumberColorCode(safeLevel, registry)
            ActivityId.FINGER_TRACING -> TracingTemplateBank.generateFingerTracing(safeLevel, registry)
        }
    }

    fun validateSymbolAlpha(
        data: WorksheetLevelData.SymbolAlphaLevel,
        answers: Map<Pair<Int, Int>, Char>,
    ): Boolean {
        for (r in data.rows.indices) {
            for (c in data.rows[r].indices) {
                if (answers[r to c] != data.rows[r][c].letter) return false
            }
        }
        return true
    }

    fun validateColorDotCount(
        data: WorksheetLevelData.ColorDotCountLevel,
        answers: Map<EduColor, Int>,
    ): Boolean {
        return data.targetColors.all { target -> answers[target.color] == target.count }
    }

    fun validateDiceAddition(
        data: WorksheetLevelData.DiceAdditionLevel,
        answers: Map<Int, Int>,
    ): Boolean {
        return data.questions.indices.all { idx -> answers[idx] == data.questions[idx].answer }
    }

    fun validateArrowColorPattern(
        data: WorksheetLevelData.ArrowColorPatternLevel,
        answers: Map<Pair<Int, Int>, ArrowDirection>,
    ): Boolean {
        for (r in data.rows.indices) {
            for (c in data.rows[r].indices) {
                if (answers[r to c] != data.rows[r][c].direction) return false
            }
        }
        return true
    }

    fun simulateRobotPath(
        data: WorksheetLevelData.RobotGridLevel,
        commands: List<ArrowDirection>,
    ): RobotSimulationResult {
        val visited = mutableListOf(data.startRow to data.startCol)
        var r = data.startRow
        var c = data.startCol
        for (stepIdx in commands.indices) {
            when (commands[stepIdx]) {
                ArrowDirection.UP -> r -= 1
                ArrowDirection.DOWN -> r += 1
                ArrowDirection.LEFT -> c -= 1
                ArrowDirection.RIGHT -> c += 1
                else -> return RobotSimulationResult(visited, reachedStar = false, crashed = true, stepFailed = stepIdx)
            }
            if (r !in 0 until data.gridSize || c !in 0 until data.gridSize) {
                return RobotSimulationResult(visited, reachedStar = false, crashed = true, stepFailed = stepIdx)
            }
            if ((r to c) in data.obstacles) {
                visited.add(r to c)
                return RobotSimulationResult(visited, reachedStar = false, crashed = true, stepFailed = stepIdx)
            }
            visited.add(r to c)
            if (r == data.starRow && c == data.starCol) {
                return RobotSimulationResult(visited, reachedStar = true, crashed = false, stepFailed = null)
            }
        }
        val reached = r == data.starRow && c == data.starCol
        return RobotSimulationResult(visited, reachedStar = reached, crashed = false, stepFailed = null)
    }

    data class RobotSimulationResult(
        val visitedCells: List<Pair<Int, Int>>,
        val reachedStar: Boolean,
        val crashed: Boolean,
        val stepFailed: Int?,
    )

    fun validateColorSymbolCode(
        data: WorksheetLevelData.ColorSymbolCodeLevel,
        answers: Map<Pair<Int, Int>, LineMarkSymbol>,
    ): Boolean {
        for (r in data.rows.indices) {
            for (c in data.rows[r].indices) {
                if (answers[r to c] != data.rows[r][c].symbol) return false
            }
        }
        return true
    }

    fun validateNumberBonds(
        data: WorksheetLevelData.NumberBondsLevel,
        topAnswers: Map<Int, Int>,
        leftAnswers: Map<Int, Int>,
        rightAnswers: Map<Int, Int>,
    ): Boolean {
        for (i in data.bonds.indices) {
            val b = data.bonds[i]
            val t = if (b.missingTop) topAnswers[i] ?: return false else b.total
            val l = if (b.missingLeft) leftAnswers[i] ?: return false else b.left
            val r = if (b.missingRight) rightAnswers[i] ?: return false else b.right
            if (l <= 0 || r <= 0 || t <= 0) return false
            if (l + r != t) return false
        }
        return true
    }

    fun validateShapeColorMark(
        data: WorksheetLevelData.ShapeColorMarkLevel,
        selections: Map<Int, LineMarkSymbol>,
    ): Boolean {
        val ruleMap = data.rules.associate { it.color to it.marker }
        for (idx in data.gridColors.indices) {
            val expected = ruleMap[data.gridColors[idx]]
            if (selections[idx] != expected) return false
        }
        return true
    }

    fun validateObjectCount(
        data: WorksheetLevelData.ObjectCountLevel,
        answers: Map<Int, Int>,
    ): Boolean {
        return data.panels.indices.all { idx -> answers[idx] == data.panels[idx].positions.size }
    }

    fun validateShapeColorRecog(
        data: WorksheetLevelData.ShapeColorRecogLevel,
        selections: Map<Int, GeoMarkerShape>,
    ): Boolean {
        val ruleMap = data.rules.associate { it.color to it.shape }
        for (idx in data.gridColors.indices) {
            val expected = ruleMap[data.gridColors[idx]]
            if (selections[idx] != expected) return false
        }
        return true
    }

    fun validateFractions(
        data: WorksheetLevelData.FractionsLevel,
        selectedSections: Map<Int, Set<Int>>,
    ): Boolean {
        return data.items.indices.all { idx ->
            val chosen = selectedSections[idx].orEmpty()
            chosen.size == data.items[idx].numerator && chosen.all { it in 0 until data.items[idx].denominator }
        }
    }

    fun validateNumberColorCode(
        data: WorksheetLevelData.NumberColorCodeLevel,
        answers: Map<Pair<Int, Int>, EduColor>,
    ): Boolean {
        val lookup = data.keyMappings.associate { it.number to it.color }
        for (r in data.rows.indices) {
            for (c in data.rows[r].indices) {
                if (answers[r to c] != lookup[data.rows[r][c]]) return false
            }
        }
        return true
    }

    /**
     * Child-friendly tracing validation: samples points along each guide stroke
     * and checks >= 72% checkpoint coverage within generous radius AND >= 55% on-track ratio.
     */
    fun evaluateTracing(
        template: TracingTemplate,
        drawnPoints: List<NormalizedPoint>,
    ): TracingEvaluation {
        if (drawnPoints.size < 6) {
            return TracingEvaluation(passed = false, coverage = 0f)
        }
        val checkpoints = mutableListOf<NormalizedPoint>()
        for (stroke in template.strokes) {
            for (i in 0 until stroke.size - 1) {
                val a = stroke[i]
                val b = stroke[i + 1]
                val dist = hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
                val steps = (dist / 0.045f).toInt().coerceAtLeast(2)
                for (s in 0..steps) {
                    val t = s.toFloat() / steps
                    checkpoints.add(NormalizedPoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
                }
            }
        }
        if (checkpoints.isEmpty()) return TracingEvaluation(passed = true, coverage = 1f)

        val tolerance = 0.135f
        val hitCheckpoints = checkpoints.count { cp ->
            drawnPoints.any { dp -> hypot((dp.x - cp.x).toDouble(), (dp.y - cp.y).toDouble()) <= tolerance }
        }
        val coverage = hitCheckpoints.toFloat() / checkpoints.size

        val onTrackPoints = drawnPoints.count { dp ->
            checkpoints.any { cp -> hypot((dp.x - cp.x).toDouble(), (dp.y - cp.y).toDouble()) <= tolerance * 1.25f }
        }
        val precision = onTrackPoints.toFloat() / drawnPoints.size

        val passed = coverage >= 0.72f && precision >= 0.50f
        return TracingEvaluation(passed = passed, coverage = coverage)
    }

    data class TracingEvaluation(
        val passed: Boolean,
        val coverage: Float,
    )
}
