package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandSky

enum class ActivityId(
    val number: Int,
    val title: String,
    val shortTitle: String,
    val description: String,
    val worksheetPrompt: String,
    val accentColor: Color,
) {
    SYMBOL_ALPHA(
        number = 1,
        title = "Symbol to Alphabet",
        shortTitle = "Secret Words",
        description = "Decode symbols into alphabet letters using the key.",
        worksheetPrompt = "Use the keys, write the secret words!",
        accentColor = BrandBlue,
    ),
    COLOR_DOT_COUNT(
        number = 2,
        title = "Color Dot Counting",
        shortTitle = "Color Dots",
        description = "Count how many dots of each color are in the circle.",
        worksheetPrompt = "Count each colored dot and write the number!",
        accentColor = BrandMint,
    ),
    DICE_ADDITION(
        number = 3,
        title = "Dice Addition",
        shortTitle = "Dice Math",
        description = "Count the dots on both dice and add them together.",
        worksheetPrompt = "Count the dots and write the answers!",
        accentColor = BrandCoral,
    ),
    ARROW_COLOR_PATTERN(
        number = 4,
        title = "Arrow & Color Patterns",
        shortTitle = "Arrow Code",
        description = "Match colored blocks to their arrow directions.",
        worksheetPrompt = "Match each colored block to its arrow direction!",
        accentColor = BrandPurple,
    ),
    ROBOT_GRID(
        number = 5,
        title = "Robot Path Coding",
        shortTitle = "Robot Path",
        description = "Build an arrow code to guide the robot to the star.",
        worksheetPrompt = "Help the robot reach the star. Write the arrow code!",
        accentColor = BrandSky,
    ),
    COLOR_SYMBOL_CODE(
        number = 6,
        title = "Color to Symbol Coding",
        shortTitle = "Symbol Code",
        description = "Match each colored square to its line symbol.",
        worksheetPrompt = "Use the color key to write the matching symbols!",
        accentColor = BrandAmber,
    ),
    NUMBER_BONDS(
        number = 7,
        title = "Number Bonds",
        shortTitle = "Number Bonds",
        description = "Find the missing number to complete each number bond.",
        worksheetPrompt = "Find the missing number in each bond.",
        accentColor = BrandCoral,
    ),
    SHAPE_COLOR_MARK(
        number = 8,
        title = "Shape & Color Marking",
        shortTitle = "Mark Dots",
        description = "Stamp the matching line or frame marker on colored dots.",
        worksheetPrompt = "Tap a marker tool and mark every matching colored dot!",
        accentColor = BrandBlue,
    ),
    OBJECT_COUNT(
        number = 9,
        title = "Object Counting",
        shortTitle = "Count Objects",
        description = "Count the stars, hearts, suns, apples, flowers, and moons.",
        worksheetPrompt = "Count the objects in each box. Write the number!",
        accentColor = BrandAmber,
    ),
    SHAPE_COLOR_RECOG(
        number = 10,
        title = "Shape & Color Match",
        shortTitle = "Shape Match",
        description = "Draw the matching geometric shape around each colored dot.",
        worksheetPrompt = "Select a shape and place it on every matching colored dot!",
        accentColor = BrandMint,
    ),
    FRACTIONS(
        number = 11,
        title = "Fractions Coloring",
        shortTitle = "Fractions",
        description = "Color the exact number of equal parts for each fraction.",
        worksheetPrompt = "Color the correct fraction of each shape!",
        accentColor = BrandPurple,
    ),
    NUMBER_COLOR_CODE(
        number = 12,
        title = "Number to Color Code",
        shortTitle = "Color Code",
        description = "Color the circles using the number-to-color key.",
        worksheetPrompt = "Use the number key to color each circle row!",
        accentColor = BrandSky,
    ),
    FINGER_TRACING(
        number = 13,
        title = "Finger Tracing",
        shortTitle = "Tracing",
        description = "Trace letters, numbers, shapes, and lines with your finger.",
        worksheetPrompt = "Follow the dotted path from Start to Finish!",
        accentColor = BrandMint,
    );

    companion object {
        const val LEVELS_PER_ACTIVITY = 10
        val TOTAL_LEVELS: Int = entries.size * LEVELS_PER_ACTIVITY

        fun fromNumber(number: Int): ActivityId = entries.first { it.number == number }
    }
}
