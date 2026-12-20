package com.example.model

import com.example.ui.theme.EduColor

enum class WorksheetSymbol(val label: String) {
    STAR("Star"),
    HEART("Heart"),
    TRIANGLE("Triangle"),
    SQUARE("Square"),
    CIRCLE("Circle"),
    DIAMOND("Diamond"),
    CRESCENT("Moon"),
    PLUS("Plus"),
    HEXAGON("Hexagon"),
    PENTAGON("Pentagon"),
}

enum class ArrowDirection(val label: String, val angleDegrees: Float) {
    UP("Up", 0f),
    UP_RIGHT("Up-Right", 45f),
    RIGHT("Right", 90f),
    DOWN_RIGHT("Down-Right", 135f),
    DOWN("Down", 180f),
    DOWN_LEFT("Down-Left", 225f),
    LEFT("Left", 270f),
    UP_LEFT("Up-Left", 315f),
}

enum class LineMarkSymbol(val label: String) {
    HORIZONTAL("Horizontal"),
    VERTICAL("Vertical"),
    SLASH("Slash"),
    BACKSLASH("Backslash"),
    DOUBLE_HORIZONTAL("Double Horizontal"),
    DOUBLE_VERTICAL("Double Vertical"),
    PLUS("Plus"),
    CROSS_X("Cross"),
    SQUARE_FRAME("Square"),
    CIRCLE_FRAME("Circle"),
}

enum class CountingObjectType(val label: String) {
    STAR("Stars"),
    HEART("Hearts"),
    SUN("Suns"),
    APPLE("Apples"),
    FLOWER("Flowers"),
    MOON("Moons"),
}

enum class GeoMarkerShape(val label: String) {
    TRIANGLE("Triangle"),
    INVERTED_TRIANGLE("Inverted Triangle"),
    CIRCLE("Circle"),
    SHIELD_PENTAGON("Shield"),
    HOUSE_PENTAGON("Pentagon"),
    DIAMOND("Diamond"),
    HEXAGON("Hexagon"),
}

enum class FractionShapeType {
    CIRCLE,
    RECTANGLE,
    SQUARE_GRID,
}

enum class TracingCategory(val title: String) {
    ALPHABET("A. Alphabet Tracing"),
    NUMBER("B. Number Tracing"),
    SHAPE("C. Shape Tracing"),
    LINE("D. Line Tracing"),
}

data class NormalizedPoint(val x: Float, val y: Float)

data class TracingTemplate(
    val id: String,
    val category: TracingCategory,
    val displayTitle: String,
    val strokes: List<List<NormalizedPoint>>,
    val closedShape: Boolean = false,
)

sealed interface WorksheetLevelData {
    val activityId: ActivityId
    val level: Int
    val questionId: String
    val signature: String

    // Activity 1: Symbol to Alphabet
    data class SymbolAlphaLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val keyMappings: List<SymbolAlphaKeyItem>,
        val rows: List<List<SymbolAlphaKeyItem>>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.SYMBOL_ALPHA
    }

    data class SymbolAlphaKeyItem(
        val symbol: WorksheetSymbol,
        val color: EduColor,
        val letter: Char,
    )

    // Activity 2: Color Dot Counting
    data class ColorDotCountLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val dots: List<PositionedDot>,
        val targetColors: List<ColorTargetCount>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.COLOR_DOT_COUNT
    }

    data class PositionedDot(
        val x: Float, // normalized -1..1 inside circle
        val y: Float,
        val color: EduColor,
    )

    data class ColorTargetCount(
        val color: EduColor,
        val count: Int,
    )

    // Activity 3: Dice Addition (exactly 8 questions)
    data class DiceAdditionLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val questions: List<DiceQuestion>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.DICE_ADDITION
    }

    data class DiceQuestion(
        val leftDots: Int,
        val rightDots: Int,
        val leftColor: EduColor,
        val rightColor: EduColor,
    ) {
        val answer: Int get() = leftDots + rightDots
    }

    // Activity 4: Arrow Direction and Color Patterns
    data class ArrowColorPatternLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val keyMappings: List<ArrowColorKeyItem>,
        val rows: List<List<ArrowColorKeyItem>>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.ARROW_COLOR_PATTERN
    }

    data class ArrowColorKeyItem(
        val color: EduColor,
        val direction: ArrowDirection,
    )

    // Activity 5: Robot Path Coding
    data class RobotGridLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val gridSize: Int,
        val startRow: Int,
        val startCol: Int,
        val starRow: Int,
        val starCol: Int,
        val obstacles: Set<Pair<Int, Int>>,
        val hintPath: List<Pair<Int, Int>>, // shown subtly on beginner levels
        val maxSteps: Int,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.ROBOT_GRID
    }

    // Activity 6: Color to Symbol Coding
    data class ColorSymbolCodeLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val keyMappings: List<ColorSymbolKeyItem>,
        val rows: List<List<ColorSymbolKeyItem>>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.COLOR_SYMBOL_CODE
    }

    data class ColorSymbolKeyItem(
        val color: EduColor,
        val symbol: LineMarkSymbol,
    )

    // Activity 7: Number Bonds
    data class NumberBondsLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val bonds: List<NumberBondItem>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.NUMBER_BONDS
    }

    data class NumberBondItem(
        val total: Int,
        val left: Int,
        val right: Int,
        val missingTop: Boolean,
        val missingLeft: Boolean,
        val missingRight: Boolean,
        val circleColor: EduColor,
    )

    // Activity 8: Shape and Color Marking
    data class ShapeColorMarkLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val rules: List<ColorMarkRule>,
        val rows: Int,
        val cols: Int,
        val gridColors: List<EduColor>, // rows * cols
    ) : WorksheetLevelData {
        override val activityId = ActivityId.SHAPE_COLOR_MARK
    }

    data class ColorMarkRule(
        val color: EduColor,
        val marker: LineMarkSymbol,
    )

    // Activity 9: Object Counting
    data class ObjectCountLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val panels: List<ObjectCountPanel>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.OBJECT_COUNT
    }

    data class ObjectCountPanel(
        val objectType: CountingObjectType,
        val positions: List<NormalizedPoint>, // count == positions.size
    )

    // Activity 10: Shape and Color Recognition
    data class ShapeColorRecogLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val rules: List<ShapeColorRule>,
        val rows: Int,
        val cols: Int,
        val gridColors: List<EduColor>, // rows * cols
    ) : WorksheetLevelData {
        override val activityId = ActivityId.SHAPE_COLOR_RECOG
    }

    data class ShapeColorRule(
        val shape: GeoMarkerShape,
        val color: EduColor,
    )

    // Activity 11: Fractions and Shape Coloring
    data class FractionsLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val items: List<FractionExercise>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.FRACTIONS
    }

    data class FractionExercise(
        val shapeType: FractionShapeType,
        val numerator: Int,
        val denominator: Int,
        val fillColor: EduColor,
    )

    // Activity 12: Number to Color Coding
    data class NumberColorCodeLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val keyMappings: List<NumberColorKeyItem>,
        val rows: List<List<Int>>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.NUMBER_COLOR_CODE
    }

    data class NumberColorKeyItem(
        val number: Int,
        val color: EduColor,
    )

    // Activity 13: Finger Tracing
    data class FingerTracingLevel(
        override val level: Int,
        override val questionId: String,
        override val signature: String,
        val tasks: List<TracingTemplate>,
    ) : WorksheetLevelData {
        override val activityId = ActivityId.FINGER_TRACING
    }
}
