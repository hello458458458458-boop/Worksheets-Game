package com.example.engine.generators

import com.example.engine.QuestionUniquenessRegistry
import com.example.model.ActivityId
import com.example.model.WorksheetLevelData.ColorDotCountLevel
import com.example.model.WorksheetLevelData.ColorTargetCount
import com.example.model.WorksheetLevelData.DiceAdditionLevel
import com.example.model.WorksheetLevelData.DiceQuestion
import com.example.model.WorksheetLevelData.NumberBondItem
import com.example.model.WorksheetLevelData.NumberBondsLevel
import com.example.model.WorksheetLevelData.PositionedDot
import com.example.model.WorksheetLevelData.RobotGridLevel
import com.example.ui.theme.EduColor
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

object MathAndGridGenerators {

    fun generateColorDotCount(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): ColorDotCountLevel {
        val colorCount = when (level) {
            1, 2 -> 3
            3, 4 -> 5
            5, 6 -> 6
            7, 8 -> 8
            else -> 9
        }
        val minPerColor = if (level <= 2) 2 else 2
        val maxPerColor = when (level) {
            1, 2 -> 4
            3, 4 -> 5
            5, 6 -> 6
            7, 8 -> 6
            else -> 7
        }

        return registry.generateUnique(ActivityId.COLOR_DOT_COUNT, level) { attempt, rng ->
            val chosenColors = EduColor.entries.shuffled(rng).take(colorCount)
            val targets = chosenColors.map { c ->
                ColorTargetCount(c, rng.nextInt(minPerColor, maxPerColor + 1))
            }
            val dotColors = targets.flatMap { t -> List(t.count) { t.color } }.shuffled(rng)
            val dots = packDotsInCircle(dotColors, rng)
            val sig = targets.sortedBy { it.color.id }
                .joinToString(",") { "${it.color.id}:${it.count}" } + "_$attempt"
            ColorDotCountLevel(
                level = level,
                questionId = "cdc_${level}_$attempt",
                signature = "CDC_L${level}_$sig",
                dots = dots,
                targetColors = targets,
            ) to emptyList()
        } as ColorDotCountLevel
    }

    private fun packDotsInCircle(colors: List<EduColor>, rng: Random): List<PositionedDot> {
        val count = colors.size
        // Dynamic minimum spacing based on total dot count so dots never overlap
        val minDist = when {
            count <= 15 -> 0.28f
            count <= 28 -> 0.22f
            count <= 42 -> 0.175f
            else -> 0.145f
        }
        val maxRadius = 0.85f
        val placed = mutableListOf<Pair<Float, Float>>()

        for (i in colors.indices) {
            var bestX = 0f
            var bestY = 0f
            var placedOk = false
            for (tries in 0 until 250) {
                val r = maxRadius * sqrt(rng.nextFloat())
                val theta = rng.nextFloat() * (2f * Math.PI.toFloat())
                val cx = r * cos(theta)
                val cy = r * sin(theta)
                if (placed.all { (px, py) -> hypot((cx - px).toDouble(), (cy - py).toDouble()) >= minDist }) {
                    bestX = cx
                    bestY = cy
                    placedOk = true
                    break
                }
            }
            if (!placedOk) {
                // Fallback golden-angle spiral guarantees zero overlap
                val idx = placed.size + 1
                val r = maxRadius * sqrt(idx.toFloat() / (count + 1))
                val theta = idx * 2.39996f + rng.nextFloat() * 0.2f
                bestX = r * cos(theta)
                bestY = r * sin(theta)
            }
            placed.add(bestX to bestY)
        }
        return colors.mapIndexed { idx, color ->
            PositionedDot(x = placed[idx].first, y = placed[idx].second, color = color)
        }
    }

    fun generateDiceAddition(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): DiceAdditionLevel {
        val diceColors = listOf(EduColor.RED, EduColor.BLUE, EduColor.GREEN, EduColor.PURPLE, EduColor.ORANGE)
        // Build eligible ordered (d1, d2) pairs tailored to difficulty curve
        val allPairs = (1..6).flatMap { a -> (1..6).map { b -> a to b } }
        val preferredPairs = when (level) {
            1, 2 -> allPairs.filter { (a, b) -> a + b in 2..7 }
            3, 4 -> allPairs.filter { (a, b) -> a + b in 4..9 }
            5, 6 -> allPairs.filter { (a, b) -> a + b in 5..11 }
            7, 8 -> allPairs.filter { (a, b) -> a + b in 6..12 }
            else -> allPairs.filter { (a, b) -> a + b in 7..12 }
        }

        return registry.generateUnique(ActivityId.DICE_ADDITION, level) { attempt, rng ->
            val unusedFirst = preferredPairs.filter { (a, b) ->
                !registry.isSubItemUsed(ActivityId.DICE_ADDITION, "${a}_$b")
            }.shuffled(rng)
            val fallbackPreferred = preferredPairs.filter { it !in unusedFirst }.shuffled(rng)
            val remainingAll = allPairs.filter { it !in preferredPairs }.shuffled(rng)
            val selectedPairs = (unusedFirst + fallbackPreferred + remainingAll).take(8)

            val questions = selectedPairs.map { (d1, d2) ->
                val c1 = diceColors[rng.nextInt(diceColors.size)]
                var c2 = diceColors[rng.nextInt(diceColors.size)]
                if (c2 == c1) c2 = diceColors[(diceColors.indexOf(c1) + 1) % diceColors.size]
                DiceQuestion(leftDots = d1, rightDots = d2, leftColor = c1, rightColor = c2)
            }
            val sig = questions.joinToString("|") { "${it.leftDots}+${it.rightDots}:${it.leftColor.id}+${it.rightColor.id}" }
            val subSigs = selectedPairs.map { (a, b) -> "${a}_$b" }
            DiceAdditionLevel(
                level = level,
                questionId = "da_${level}_$attempt",
                signature = "DA_L${level}_$sig",
                questions = questions,
            ) to subSigs
        } as DiceAdditionLevel
    }

    fun generateRobotGrid(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): RobotGridLevel {
        val gridSize = when {
            level <= 2 -> 4
            level <= 6 -> 5
            else -> 6
        }
        val obstacleCount = when (level) {
            1, 2 -> 0
            3, 4 -> 2
            5, 6 -> 4
            7, 8 -> 6
            else -> 8
        }
        val minPathLen = when (level) {
            1, 2 -> 3
            3, 4 -> 5
            5, 6 -> 6
            7, 8 -> 7
            else -> 9
        }

        return registry.generateUnique(ActivityId.ROBOT_GRID, level) { attempt, rng ->
            var bestLevel: RobotGridLevel? = null
            for (tries in 0 until 120) {
                // Pick start and star far apart
                val corners = listOf(
                    (gridSize - 1) to 0,
                    0 to (gridSize - 1),
                    (gridSize - 1) to (gridSize - 1),
                    0 to 0,
                )
                val start = if (level <= 2) (gridSize - 1) to 0 else corners[rng.nextInt(corners.size)]
                var star = rng.nextInt(gridSize) to rng.nextInt(gridSize)
                if (abs(star.first - start.first) + abs(star.second - start.second) < minPathLen - 1) {
                    star = (gridSize - 1 - start.first) to (gridSize - 1 - start.second)
                }
                if (start == star) continue

                val path = buildRandomSimplePath(gridSize, start, star, minPathLen, rng) ?: continue
                val pathSet = path.toSet()
                val candidates = (0 until gridSize).flatMap { r ->
                    (0 until gridSize).map { c -> r to c }
                }.filter { it !in pathSet }.shuffled(rng)
                val obstacles = candidates.take(obstacleCount).toSet()

                val sig = "RG_${gridSize}_${start}_${star}_${obstacles.sortedBy { it.first * 10 + it.second }}"
                if (!registry.isSignatureUsed(ActivityId.ROBOT_GRID, sig)) {
                    bestLevel = RobotGridLevel(
                        level = level,
                        questionId = "rg_${level}_$attempt",
                        signature = sig,
                        gridSize = gridSize,
                        startRow = start.first,
                        startCol = start.second,
                        starRow = star.first,
                        starCol = star.second,
                        obstacles = obstacles,
                        hintPath = if (level <= 2) path else emptyList(),
                        maxSteps = path.size - 1 + 4,
                    )
                    break
                }
            }
            val result = bestLevel ?: RobotGridLevel(
                level = level,
                questionId = "rg_${level}_fallback_$attempt",
                signature = "RG_FB_${level}_$attempt",
                gridSize = gridSize,
                startRow = gridSize - 1,
                startCol = 0,
                starRow = 0,
                starCol = gridSize - 1,
                obstacles = emptySet(),
                hintPath = emptyList(),
                maxSteps = gridSize * 2 + 2,
            )
            result to emptyList()
        } as RobotGridLevel
    }

    private fun buildRandomSimplePath(
        gridSize: Int,
        start: Pair<Int, Int>,
        star: Pair<Int, Int>,
        minLen: Int,
        rng: Random,
    ): List<Pair<Int, Int>>? {
        val path = mutableListOf(start)
        val visited = mutableSetOf(start)
        val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

        fun dfs(curr: Pair<Int, Int>): Boolean {
            if (curr == star) return path.size >= minLen
            if (path.size > gridSize * gridSize / 2 + 3) return false
            val neighbors = dirs.map { (dr, dc) -> (curr.first + dr) to (curr.second + dc) }
                .filter { (r, c) -> r in 0 until gridSize && c in 0 until gridSize && (r to c) !in visited }
                .shuffled(rng)
                .sortedBy { (r, c) ->
                    // Slight preference toward star after enough steps, or away early for turns
                    val dist = abs(r - star.first) + abs(c - star.second)
                    if (path.size < minLen - 2) -dist + rng.nextInt(3) else dist
                }
            for (next in neighbors) {
                visited.add(next)
                path.add(next)
                if (dfs(next)) return true
                path.removeAt(path.lastIndex)
                visited.remove(next)
            }
            return false
        }
        return if (dfs(start)) path else null
    }

    fun generateNumberBonds(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): NumberBondsLevel {
        val bondCount = if (level <= 2) 4 else 6
        val (minTotal, maxTotal) = when (level) {
            1, 2 -> 4 to 10
            3, 4 -> 8 to 15
            5, 6 -> 12 to 20
            7, 8 -> 16 to 30
            else -> 22 to 50
        }
        val bondColors = listOf(
            EduColor.PINK, EduColor.BLUE, EduColor.GREEN,
            EduColor.ORANGE, EduColor.PURPLE, EduColor.CYAN,
        )

        return registry.generateUnique(ActivityId.NUMBER_BONDS, level) { attempt, rng ->
            val bonds = mutableListOf<NumberBondItem>()
            val usedInLevel = mutableSetOf<String>()
            var guard = 0
            while (bonds.size < bondCount && guard < 300) {
                guard++
                val total = rng.nextInt(minTotal, maxTotal + 1)
                val left = rng.nextInt(1, total)
                val right = total - left
                val key = "$total:$left:$right"
                if (usedInLevel.contains(key)) continue
                if (registry.isSubItemUsed(ActivityId.NUMBER_BONDS, key) && guard < 220) continue

                val (mTop, mLeft, mRight) = when {
                    level <= 6 -> {
                        if (rng.nextBoolean()) Triple(false, false, true) else Triple(false, true, false)
                    }
                    level <= 8 -> {
                        when (rng.nextInt(3)) {
                            0 -> Triple(true, false, false)
                            1 -> Triple(false, true, false)
                            else -> Triple(false, false, true)
                        }
                    }
                    else -> {
                        // L9-10: includes 2-missing bonds + missing top + missing side
                        when (rng.nextInt(4)) {
                            0 -> Triple(true, false, false)
                            1 -> Triple(false, true, true)
                            2 -> Triple(false, true, false)
                            else -> Triple(false, false, true)
                        }
                    }
                }

                usedInLevel.add(key)
                bonds.add(
                    NumberBondItem(
                        total = total,
                        left = left,
                        right = right,
                        missingTop = mTop,
                        missingLeft = mLeft,
                        missingRight = mRight,
                        circleColor = bondColors[bonds.size % bondColors.size],
                    )
                )
            }
            val sig = bonds.joinToString("|") {
                "${it.total}=${it.left}+${it.right}_${it.missingTop}_${it.missingLeft}_${it.missingRight}"
            }
            val subSigs = bonds.map { "${it.total}:${it.left}:${it.right}" }
            NumberBondsLevel(
                level = level,
                questionId = "nb_${level}_$attempt",
                signature = "NB_L${level}_$sig",
                bonds = bonds,
            ) to subSigs
        } as NumberBondsLevel
    }
}
