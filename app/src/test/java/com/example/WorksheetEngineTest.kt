package com.example

import com.example.engine.QuestionUniquenessRegistry
import com.example.engine.WorksheetEngine
import com.example.model.ActivityId
import com.example.model.ArrowDirection
import com.example.model.NormalizedPoint
import com.example.model.WorksheetLevelData.*
import org.junit.Assert.*
import org.junit.Test

class WorksheetEngineTest {

    @Test
    fun `all 13 activities generate 10 unique levels with zero duplicate signatures`() {
        val registry = QuestionUniquenessRegistry()
        var totalGenerated = 0
        for (activity in ActivityId.entries) {
            val signatures = mutableSetOf<String>()
            for (level in 1..ActivityId.LEVELS_PER_ACTIVITY) {
                val data = WorksheetEngine.generateLevel(activity, level, registry)
                totalGenerated++
                assertEquals(activity, data.activityId)
                assertEquals(level, data.level)
                assertTrue(
                    "Duplicate signature detected for ${activity.name} level $level: ${data.signature}",
                    signatures.add(data.signature),
                )
            }
            assertEquals(10, signatures.size)
        }
        assertEquals(130, totalGenerated)
    }

    @Test
    fun `failed attempt generates fresh non-repeating level content on retry`() {
        val registry = QuestionUniquenessRegistry()
        for (activity in ActivityId.entries) {
            val firstAttempt = WorksheetEngine.generateLevel(activity, 5, registry)
            registry.markAttemptFailed(activity, 5)
            val secondAttempt = WorksheetEngine.generateLevel(activity, 5, registry)
            registry.markAttemptFailed(activity, 5)
            val thirdAttempt = WorksheetEngine.generateLevel(activity, 5, registry)

            assertNotEquals("Retry 1 repeated for ${activity.name}", firstAttempt.signature, secondAttempt.signature)
            assertNotEquals("Retry 2 repeated for ${activity.name}", secondAttempt.signature, thirdAttempt.signature)
            assertNotEquals("Retry 1 & 2 matched for ${activity.name}", firstAttempt.signature, thirdAttempt.signature)
        }
    }

    @Test
    fun `validators accept correct answers and reject single wrong answer across all 13 activities`() {
        val registry = QuestionUniquenessRegistry()

        // 1. Symbol Alpha
        val sa = WorksheetEngine.generateLevel(ActivityId.SYMBOL_ALPHA, 1, registry) as SymbolAlphaLevel
        val saCorrect = sa.rows.flatMapIndexed { r, row -> row.mapIndexed { c, item -> (r to c) to item.letter } }.toMap()
        assertTrue(WorksheetEngine.validateSymbolAlpha(sa, saCorrect))
        val saWrong = saCorrect.toMutableMap().apply { this[0 to 0] = if (this[0 to 0] == 'Z') 'A' else 'Z' }
        assertFalse(WorksheetEngine.validateSymbolAlpha(sa, saWrong))

        // 2. Color Dot Count
        val cdc = WorksheetEngine.generateLevel(ActivityId.COLOR_DOT_COUNT, 2, registry) as ColorDotCountLevel
        val cdcCorrect = cdc.targetColors.associate { it.color to it.count }
        assertTrue(WorksheetEngine.validateColorDotCount(cdc, cdcCorrect))
        val cdcWrong = cdcCorrect.toMutableMap().apply {
            val firstKey = keys.first()
            this[firstKey] = this.getValue(firstKey) + 1
        }
        assertFalse(WorksheetEngine.validateColorDotCount(cdc, cdcWrong))

        // 3. Dice Addition (8 questions)
        val da = WorksheetEngine.generateLevel(ActivityId.DICE_ADDITION, 3, registry) as DiceAdditionLevel
        assertEquals(8, da.questions.size)
        val daCorrect = da.questions.indices.associateWith { da.questions[it].answer }
        assertTrue(WorksheetEngine.validateDiceAddition(da, daCorrect))
        val daWrong = daCorrect.toMutableMap().apply { this[0] = 99 }
        assertFalse(WorksheetEngine.validateDiceAddition(da, daWrong))

        // 4. Arrow Color Pattern
        val acp = WorksheetEngine.generateLevel(ActivityId.ARROW_COLOR_PATTERN, 4, registry) as ArrowColorPatternLevel
        val acpCorrect = acp.rows.flatMapIndexed { r, row -> row.mapIndexed { c, item -> (r to c) to item.direction } }.toMap()
        assertTrue(WorksheetEngine.validateArrowColorPattern(acp, acpCorrect))
        val acpWrong = acpCorrect.toMutableMap().apply {
            this[0 to 0] = if (this[0 to 0] == ArrowDirection.UP) ArrowDirection.DOWN else ArrowDirection.UP
        }
        assertFalse(WorksheetEngine.validateArrowColorPattern(acp, acpWrong))

        // 5. Robot Grid
        val rg = WorksheetEngine.generateLevel(ActivityId.ROBOT_GRID, 1, registry) as RobotGridLevel
        val hintMoves = rg.hintPath.zipWithNext().map { (a, b) ->
            when {
                b.first < a.first -> ArrowDirection.UP
                b.first > a.first -> ArrowDirection.DOWN
                b.second < a.second -> ArrowDirection.LEFT
                else -> ArrowDirection.RIGHT
            }
        }
        val simOk = WorksheetEngine.simulateRobotPath(rg, hintMoves)
        assertTrue(simOk.reachedStar && !simOk.crashed)
        val simFail = WorksheetEngine.simulateRobotPath(rg, emptyList())
        assertFalse(simFail.reachedStar)

        // 6. Color Symbol Code
        val csc = WorksheetEngine.generateLevel(ActivityId.COLOR_SYMBOL_CODE, 2, registry) as ColorSymbolCodeLevel
        val cscCorrect = csc.rows.flatMapIndexed { r, row -> row.mapIndexed { c, item -> (r to c) to item.symbol } }.toMap()
        assertTrue(WorksheetEngine.validateColorSymbolCode(csc, cscCorrect))
        assertFalse(WorksheetEngine.validateColorSymbolCode(csc, cscCorrect.toMutableMap().apply { remove(0 to 0) }))

        // 7. Number Bonds
        val nb = WorksheetEngine.generateLevel(ActivityId.NUMBER_BONDS, 9, registry) as NumberBondsLevel
        val topAns = nb.bonds.indices.filter { nb.bonds[it].missingTop }.associateWith { nb.bonds[it].total }
        val leftAns = nb.bonds.indices.filter { nb.bonds[it].missingLeft }.associateWith { nb.bonds[it].left }
        val rightAns = nb.bonds.indices.filter { nb.bonds[it].missingRight }.associateWith { nb.bonds[it].right }
        assertTrue(WorksheetEngine.validateNumberBonds(nb, topAns, leftAns, rightAns))
        val badRight = rightAns.toMutableMap().apply {
            val k = keys.firstOrNull() ?: 0
            this[k] = 999
        }
        if (rightAns.isNotEmpty()) {
            assertFalse(WorksheetEngine.validateNumberBonds(nb, topAns, leftAns, badRight))
        }

        // 8. Shape Color Mark
        val scm = WorksheetEngine.generateLevel(ActivityId.SHAPE_COLOR_MARK, 3, registry) as ShapeColorMarkLevel
        val scmRules = scm.rules.associate { it.color to it.marker }
        val scmCorrect = scm.gridColors.indices.mapNotNull { idx ->
            scmRules[scm.gridColors[idx]]?.let { idx to it }
        }.toMap()
        assertTrue(WorksheetEngine.validateShapeColorMark(scm, scmCorrect))
        assertFalse(WorksheetEngine.validateShapeColorMark(scm, emptyMap()))

        // 9. Object Count
        val oc = WorksheetEngine.generateLevel(ActivityId.OBJECT_COUNT, 5, registry) as ObjectCountLevel
        val ocCorrect = oc.panels.indices.associateWith { oc.panels[it].positions.size }
        assertTrue(WorksheetEngine.validateObjectCount(oc, ocCorrect))
        assertFalse(WorksheetEngine.validateObjectCount(oc, ocCorrect.toMutableMap().apply { this[0] = 0 }))

        // 10. Shape Color Recog
        val scr = WorksheetEngine.generateLevel(ActivityId.SHAPE_COLOR_RECOG, 4, registry) as ShapeColorRecogLevel
        val scrRules = scr.rules.associate { it.color to it.shape }
        val scrCorrect = scr.gridColors.indices.mapNotNull { idx ->
            scrRules[scr.gridColors[idx]]?.let { idx to it }
        }.toMap()
        assertTrue(WorksheetEngine.validateShapeColorRecog(scr, scrCorrect))
        assertFalse(WorksheetEngine.validateShapeColorRecog(scr, emptyMap()))

        // 11. Fractions
        val frac = WorksheetEngine.generateLevel(ActivityId.FRACTIONS, 6, registry) as FractionsLevel
        val fracCorrect = frac.items.indices.associateWith { idx -> (0 until frac.items[idx].numerator).toSet() }
        assertTrue(WorksheetEngine.validateFractions(frac, fracCorrect))
        val fracWrong = fracCorrect.toMutableMap().apply { this[0] = emptySet() }
        assertFalse(WorksheetEngine.validateFractions(frac, fracWrong))

        // 12. Number Color Code
        val ncc = WorksheetEngine.generateLevel(ActivityId.NUMBER_COLOR_CODE, 5, registry) as NumberColorCodeLevel
        val nccLookup = ncc.keyMappings.associate { it.number to it.color }
        val nccCorrect = ncc.rows.flatMapIndexed { r, row ->
            row.mapIndexed { c, num -> (r to c) to nccLookup.getValue(num) }
        }.toMap()
        assertTrue(WorksheetEngine.validateNumberColorCode(ncc, nccCorrect))
        assertFalse(WorksheetEngine.validateNumberColorCode(ncc, nccCorrect.toMutableMap().apply { remove(0 to 0) }))

        // 13. Finger Tracing
        val ft = WorksheetEngine.generateLevel(ActivityId.FINGER_TRACING, 1, registry) as FingerTracingLevel
        val task = ft.tasks.first()
        val exactPath = mutableListOf<NormalizedPoint>()
        task.strokes.forEach { stroke ->
            for (i in 0 until stroke.size - 1) {
                val a = stroke[i]
                val b = stroke[i + 1]
                for (s in 0..10) {
                    val t = s / 10f
                    exactPath.add(NormalizedPoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
                }
            }
        }
        assertTrue(WorksheetEngine.evaluateTracing(task, exactPath).passed)
        assertFalse(WorksheetEngine.evaluateTracing(task, listOf(NormalizedPoint(0.01f, 0.01f))).passed)
    }
}
