package com.example.engine.generators

import com.example.engine.QuestionUniquenessRegistry
import com.example.model.ActivityId
import com.example.model.CountingObjectType
import com.example.model.FractionShapeType
import com.example.model.GeoMarkerShape
import com.example.model.LineMarkSymbol
import com.example.model.NormalizedPoint
import com.example.model.WorksheetLevelData.ColorMarkRule
import com.example.model.WorksheetLevelData.FractionExercise
import com.example.model.WorksheetLevelData.FractionsLevel
import com.example.model.WorksheetLevelData.ObjectCountLevel
import com.example.model.WorksheetLevelData.ObjectCountPanel
import com.example.model.WorksheetLevelData.ShapeColorMarkLevel
import com.example.model.WorksheetLevelData.ShapeColorRecogLevel
import com.example.model.WorksheetLevelData.ShapeColorRule
import com.example.ui.theme.EduColor
import kotlin.math.hypot
import kotlin.random.Random

object VisualAndTracingGenerators {

    fun generateShapeColorMark(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): ShapeColorMarkLevel {
        val ruleCount = when (level) {
            1, 2 -> 2
            3, 4 -> 3
            5, 6 -> 4
            else -> 5
        }
        val (rows, cols) = when (level) {
            1, 2 -> 4 to 5
            3, 4 -> 4 to 6
            5, 6 -> 5 to 6
            7, 8 -> 5 to 7
            else -> 6 to 7
        }
        val distractorColorsCount = when {
            level <= 2 -> 0
            level <= 4 -> 1
            else -> 2
        }
        val markerPool = listOf(
            LineMarkSymbol.HORIZONTAL,
            LineMarkSymbol.VERTICAL,
            LineMarkSymbol.CROSS_X,
            LineMarkSymbol.SQUARE_FRAME,
            LineMarkSymbol.CIRCLE_FRAME,
            LineMarkSymbol.PLUS,
        )

        return registry.generateUnique(ActivityId.SHAPE_COLOR_MARK, level) { attempt, rng ->
            val shuffledColors = EduColor.entries.shuffled(rng)
            val ruleColors = shuffledColors.take(ruleCount)
            val distractorColors = shuffledColors.drop(ruleCount).take(distractorColorsCount)
            val markers = markerPool.shuffled(rng).take(ruleCount)
            val rules = (0 until ruleCount).map { ColorMarkRule(ruleColors[it], markers[it]) }

            val allGridPalette = ruleColors + distractorColors
            val totalCells = rows * cols
            // Ensure every rule color appears at least 2 times in the grid
            val cellColors = mutableListOf<EduColor>()
            ruleColors.forEach { rc ->
                cellColors.add(rc)
                cellColors.add(rc)
            }
            while (cellColors.size < totalCells) {
                cellColors.add(allGridPalette[rng.nextInt(allGridPalette.size)])
            }
            cellColors.shuffle(rng)

            val rulesSig = rules.joinToString(",") { "${it.color.id}:${it.marker.name}" }
            val gridSig = cellColors.joinToString("") { it.id.take(2) }
            ShapeColorMarkLevel(
                level = level,
                questionId = "scm_${level}_$attempt",
                signature = "SCM_L${level}_${rulesSig}_$gridSig",
                rules = rules,
                rows = rows,
                cols = cols,
                gridColors = cellColors,
            ) to emptyList()
        } as ShapeColorMarkLevel
    }

    fun generateObjectCount(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): ObjectCountLevel {
        val panelCount = if (level <= 2) 4 else 6
        val (minCount, maxCount) = when (level) {
            1, 2 -> 1 to 5
            3, 4 -> 3 to 8
            5, 6 -> 5 to 12
            7, 8 -> 8 to 15
            else -> 10 to 19
        }

        return registry.generateUnique(ActivityId.OBJECT_COUNT, level) { attempt, rng ->
            val types = CountingObjectType.entries.shuffled(rng).take(panelCount)
            val usedCounts = mutableSetOf<Int>()
            val panels = types.map { type ->
                var c = rng.nextInt(minCount, maxCount + 1)
                var guard = 0
                while (usedCounts.contains(c) && guard < 20) {
                    c = rng.nextInt(minCount, maxCount + 1)
                    guard++
                }
                usedCounts.add(c)
                ObjectCountPanel(
                    objectType = type,
                    positions = packObjectsInBox(c, rng),
                )
            }
            val sig = panels.joinToString("|") { "${it.objectType.name}:${it.positions.size}" } + "_$attempt"
            ObjectCountLevel(
                level = level,
                questionId = "oc_${level}_$attempt",
                signature = "OC_L${level}_$sig",
                panels = panels,
            ) to emptyList()
        } as ObjectCountLevel
    }

    private fun packObjectsInBox(count: Int, rng: Random): List<NormalizedPoint> {
        val minDist = when {
            count <= 5 -> 0.28f
            count <= 10 -> 0.21f
            count <= 15 -> 0.17f
            else -> 0.145f
        }
        val placed = mutableListOf<NormalizedPoint>()
        for (i in 0 until count) {
            var chosen: NormalizedPoint? = null
            for (tries in 0 until 200) {
                val x = 0.13f + rng.nextFloat() * 0.74f
                val y = 0.16f + rng.nextFloat() * 0.62f
                if (placed.all { p -> hypot((x - p.x).toDouble(), (y - p.y).toDouble()) >= minDist }) {
                    chosen = NormalizedPoint(x, y)
                    break
                }
            }
            if (chosen == null) {
                // Stratified grid fallback with slight jitter
                val cols = if (count <= 6) 3 else if (count <= 12) 4 else 5
                val rows = (count + cols - 1) / cols
                val r = i / cols
                val c = i % cols
                val x = (0.14f + (c + 0.5f) / cols * 0.72f).coerceIn(0.12f, 0.88f)
                val y = (0.16f + (r + 0.5f) / rows * 0.62f).coerceIn(0.15f, 0.78f)
                chosen = NormalizedPoint(x, y)
            }
            placed.add(chosen)
        }
        return placed
    }

    fun generateShapeColorRecog(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): ShapeColorRecogLevel {
        val ruleCount = when (level) {
            1, 2 -> 2
            3, 4 -> 3
            5, 6 -> 4
            7, 8 -> 5
            else -> 6
        }
        val (rows, cols) = when (level) {
            1, 2 -> 4 to 5
            3, 4 -> 4 to 6
            5, 6 -> 5 to 6
            7, 8 -> 5 to 7
            else -> 6 to 7
        }
        val distractorCount = when {
            level <= 2 -> 0
            level <= 4 -> 1
            else -> 2
        }

        return registry.generateUnique(ActivityId.SHAPE_COLOR_RECOG, level) { attempt, rng ->
            val colors = EduColor.entries.shuffled(rng)
            val ruleColors = colors.take(ruleCount)
            val distractors = colors.drop(ruleCount).take(distractorCount)
            val shapes = GeoMarkerShape.entries.shuffled(rng).take(ruleCount)
            val rules = (0 until ruleCount).map { ShapeColorRule(shapes[it], ruleColors[it]) }

            val palette = ruleColors + distractors
            val total = rows * cols
            val cellColors = mutableListOf<EduColor>()
            ruleColors.forEach { rc ->
                cellColors.add(rc)
                cellColors.add(rc)
            }
            while (cellColors.size < total) {
                cellColors.add(palette[rng.nextInt(palette.size)])
            }
            cellColors.shuffle(rng)

            val rulesSig = rules.joinToString(",") { "${it.shape.name}:${it.color.id}" }
            val gridSig = cellColors.joinToString("") { it.id.take(2) }
            ShapeColorRecogLevel(
                level = level,
                questionId = "scr_${level}_$attempt",
                signature = "SCR_L${level}_${rulesSig}_$gridSig",
                rules = rules,
                rows = rows,
                cols = cols,
                gridColors = cellColors,
            ) to emptyList()
        } as ShapeColorRecogLevel
    }

    fun generateFractions(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): FractionsLevel {
        val itemCount = if (level <= 2) 4 else 6
        val allowedDenominators = when (level) {
            1, 2 -> listOf(2, 4)
            3, 4 -> listOf(3, 4, 5)
            5, 6 -> listOf(4, 5, 6)
            7, 8 -> listOf(5, 6, 8)
            else -> listOf(6, 8, 9, 10, 12)
        }
        val fillPalette = listOf(
            EduColor.BLUE, EduColor.GREEN, EduColor.ORANGE,
            EduColor.PURPLE, EduColor.PINK, EduColor.CYAN,
        )

        val candidatePool = mutableListOf<Pair<FractionShapeType, Pair<Int, Int>>>()
        for (den in allowedDenominators) {
            for (num in 1 until den) {
                val shapes = when (den) {
                    2, 3, 5 -> listOf(FractionShapeType.CIRCLE, FractionShapeType.RECTANGLE)
                    4, 6, 8, 9, 12 -> listOf(
                        FractionShapeType.CIRCLE,
                        FractionShapeType.RECTANGLE,
                        FractionShapeType.SQUARE_GRID,
                    )
                    else -> listOf(FractionShapeType.RECTANGLE, FractionShapeType.SQUARE_GRID)
                }
                shapes.forEach { st ->
                    candidatePool.add(st to (num to den))
                }
            }
        }

        return registry.generateUnique(ActivityId.FRACTIONS, level) { attempt, rng ->
            val unused = candidatePool.filter { (st, frac) ->
                !registry.isSubItemUsed(ActivityId.FRACTIONS, "${st.name}_${frac.first}/${frac.second}")
            }.shuffled(rng)
            val rest = candidatePool.filter { it !in unused }.shuffled(rng)
            val combined = (unused + rest).distinctBy { "${it.first}_${it.second.first}_${it.second.second}" }
            val chosen = combined.take(itemCount)

            val items = chosen.mapIndexed { idx, (shape, frac) ->
                FractionExercise(
                    shapeType = shape,
                    numerator = frac.first,
                    denominator = frac.second,
                    fillColor = fillPalette[(idx + attempt) % fillPalette.size],
                )
            }
            val sig = items.joinToString("|") { "${it.shapeType.name}:${it.numerator}/${it.denominator}" }
            val subSigs = items.map { "${it.shapeType.name}_${it.numerator}/${it.denominator}" }
            FractionsLevel(
                level = level,
                questionId = "frac_${level}_$attempt",
                signature = "FRAC_L${level}_$sig",
                items = items,
            ) to subSigs
        } as FractionsLevel
    }
}
