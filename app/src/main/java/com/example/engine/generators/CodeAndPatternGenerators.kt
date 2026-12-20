package com.example.engine.generators

import com.example.engine.QuestionUniquenessRegistry
import com.example.model.ActivityId
import com.example.model.ArrowDirection
import com.example.model.LineMarkSymbol
import com.example.model.WorksheetLevelData
import com.example.model.WorksheetLevelData.ArrowColorKeyItem
import com.example.model.WorksheetLevelData.ArrowColorPatternLevel
import com.example.model.WorksheetLevelData.ColorSymbolCodeLevel
import com.example.model.WorksheetLevelData.ColorSymbolKeyItem
import com.example.model.WorksheetLevelData.NumberColorCodeLevel
import com.example.model.WorksheetLevelData.NumberColorKeyItem
import com.example.model.WorksheetLevelData.SymbolAlphaKeyItem
import com.example.model.WorksheetLevelData.SymbolAlphaLevel
import com.example.model.WorksheetSymbol
import com.example.ui.theme.EduColor
import kotlin.random.Random

object CodeAndPatternGenerators {

    private val words3 = listOf(
        "CAT", "DOG", "SUN", "HAT", "BAT", "CUP", "PEN", "MAP", "BUS", "CAR",
        "BED", "BOX", "FOX", "BUG", "PIG", "COW", "ANT", "BEE", "OWL", "NET",
        "RED", "TOP", "POT", "JAR", "KEY", "FAN", "PAN", "LOG", "MUG", "RUG",
        "JET", "VAN", "TOY", "BOY", "GIRL".take(3), "FIN", "PIN", "TEN", "SIX", "TWO",
        "ICE", "NUT", "GEM", "WEB", "ZOO", "SKY", "SEA", "EAR", "EYE", "ARM",
    ).distinct()

    private val words4 = listOf(
        "STAR", "MOON", "TREE", "BIRD", "FISH", "FROG", "DUCK", "BEAR", "LION", "WOLF",
        "CAKE", "MILK", "BOOK", "DESK", "LAMP", "DOOR", "WALL", "ROOF", "RAIN", "SNOW",
        "WIND", "FIRE", "LEAF", "SEED", "ROSE", "LILY", "BOAT", "SHIP", "BIKE", "KITE",
        "BALL", "DOLL", "DRUM", "BELL", "RING", "KING", "CROWN".take(4), "BLUE", "GOLD", "PINK",
        "FAST", "JUMP", "PLAY", "SING", "READ", "DRAW", "HAND", "FOOT", "NOSE", "FACE",
    ).distinct()

    private val words5 = listOf(
        "APPLE", "GRAPE", "LEMON", "MANGO", "PEACH", "BERRY", "MELON", "CHAIR", "TABLE", "CLOCK",
        "HOUSE", "TRAIN", "PLANE", "TRUCK", "CLOUD", "STORM", "EARTH", "RIVER", "BEACH", "OCEAN",
        "TIGER", "ZEBRA", "HORSE", "SHEEP", "MOUSE", "WHALE", "SHARK", "SNAKE", "EAGLE", "ROBIN",
        "MUSIC", "PIANO", "PAINT", "BRUSH", "CHALK", "PAPER", "SMILE", "HAPPY", "BRAVE", "SMART",
        "HEART", "GREEN", "WHITE", "BLACK", "LIGHT", "NIGHT", "MAGIC", "SPACE", "ROBOT", "CROWN",
    ).distinct()

    private val words6 = listOf(
        "PLANET", "ROCKET", "GALAXY", "CASTLE", "DRAGON", "GARDEN", "FLOWER", "FOREST", "JUNGLE", "ISLAND",
        "BANANA", "ORANGE", "CHERRY", "CARROT", "TOMATO", "POTATO", "COOKIE", "MUFFIN", "PENCIL", "ERASER",
        "SCHOOL", "FRIEND", "FAMILY", "ANIMAL", "MONKEY", "RABBIT", "TURTLE", "PARROT", "PIGEON", "DONKEY",
        "SUMMER", "WINTER", "SPRING", "AUTUMN", "YELLOW", "PURPLE", "SILVER", "GOLDEN", "BRIGHT", "PUZZLE",
        "CIRCLE", "SQUARE", "BRIDGE", "STREAM", "MEADOW", "VALLEY", "CANYON", "DESERT", "WINDOW", "BASKET",
    ).distinct()

    fun generateSymbolAlpha(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): SymbolAlphaLevel {
        val keySize = when (level) {
            1, 2 -> 6
            3, 4 -> 7
            5, 6 -> 8
            7, 8 -> 9
            else -> 10
        }
        val rowCount = when (level) {
            1, 2 -> 3
            3, 4, 5, 6 -> 4
            else -> 5
        }
        val wordLength = when (level) {
            1, 2 -> 3
            3, 4 -> 4
            5, 6, 7 -> 5
            else -> 6
        }
        val pool = when (wordLength) {
            3 -> words3
            4 -> words4
            5 -> words5
            else -> words6
        }

        return registry.generateUnique(ActivityId.SYMBOL_ALPHA, level) { attempt, rng ->
            // Pick words whose combined distinct letters <= keySize
            val shuffledPool = pool.shuffled(rng)
            val chosenWords = mutableListOf<String>()
            val usedLetters = mutableSetOf<Char>()

            for (word in shuffledPool) {
                if (word.length != wordLength) continue
                val subSig = "W_${word}"
                if (chosenWords.isEmpty() && registry.isSubItemUsed(ActivityId.SYMBOL_ALPHA, subSig) && attempt < 150) {
                    continue
                }
                val union = usedLetters + word.toSet()
                if (union.size <= keySize && !chosenWords.contains(word)) {
                    chosenWords.add(word)
                    usedLetters.addAll(word.toSet())
                    if (chosenWords.size == rowCount) break
                }
            }

            // Fallback fill if strict letter budget was tight
            if (chosenWords.size < rowCount) {
                val alphabet = ('A'..'Z').shuffled(rng)
                while (usedLetters.size < keySize) {
                    usedLetters.add(alphabet.first { it !in usedLetters })
                }
                val keyChars = usedLetters.take(keySize)
                while (chosenWords.size < rowCount) {
                    val synth = buildString {
                        repeat(wordLength) { append(keyChars[rng.nextInt(keyChars.size)]) }
                    }
                    if (!chosenWords.contains(synth)) chosenWords.add(synth)
                }
            }

            val extraLetters = ('A'..'Z').filter { it !in usedLetters }.shuffled(rng)
            val finalLetters = (usedLetters.toList() + extraLetters).take(keySize).shuffled(rng)
            val symbols = WorksheetSymbol.entries.shuffled(rng).take(keySize)
            val colors = EduColor.entries.shuffled(rng).take(keySize)

            val keyItems = (0 until keySize).map { i ->
                SymbolAlphaKeyItem(symbol = symbols[i], color = colors[i], letter = finalLetters[i])
            }
            val letterLookup = keyItems.associateBy { it.letter }
            val rows = chosenWords.map { word -> word.map { ch -> letterLookup.getValue(ch) } }

            val keySig = keyItems.joinToString(",") { "${it.symbol.name}:${it.letter}" }
            val rowsSig = chosenWords.joinToString("|")
            val signature = "SA_L${level}_${rowsSig}_$keySig"
            val subSigs = chosenWords.map { "W_$it" }

            SymbolAlphaLevel(
                level = level,
                questionId = "sa_${level}_$attempt",
                signature = signature,
                keyMappings = keyItems,
                rows = rows,
            ) to subSigs
        } as SymbolAlphaLevel
    }

    fun generateArrowColorPattern(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): ArrowColorPatternLevel {
        val availableDirections = when (level) {
            1, 2 -> listOf(ArrowDirection.UP, ArrowDirection.DOWN, ArrowDirection.LEFT, ArrowDirection.RIGHT)
            3, 4 -> listOf(
                ArrowDirection.UP, ArrowDirection.DOWN, ArrowDirection.LEFT,
                ArrowDirection.RIGHT, ArrowDirection.UP_RIGHT,
            )
            5, 6 -> listOf(
                ArrowDirection.UP, ArrowDirection.DOWN, ArrowDirection.LEFT,
                ArrowDirection.RIGHT, ArrowDirection.UP_RIGHT, ArrowDirection.DOWN_RIGHT,
            )
            7, 8 -> listOf(
                ArrowDirection.UP, ArrowDirection.DOWN, ArrowDirection.LEFT,
                ArrowDirection.RIGHT, ArrowDirection.UP_RIGHT, ArrowDirection.DOWN_RIGHT,
                ArrowDirection.UP_LEFT,
            )
            else -> ArrowDirection.entries.toList()
        }
        val rowCount = when (level) {
            1, 2 -> 4
            3, 4 -> 5
            5, 6, 7, 8 -> 6
            else -> 7
        }
        val rowLen = when (level) {
            1, 2 -> 4
            3, 4, 5, 6 -> 5
            else -> 6
        }

        return registry.generateUnique(ActivityId.ARROW_COLOR_PATTERN, level) { attempt, rng ->
            val colors = EduColor.entries.shuffled(rng).take(availableDirections.size)
            val dirs = availableDirections.shuffled(rng)
            val keyItems = dirs.indices.map { idx ->
                ArrowColorKeyItem(color = colors[idx], direction = dirs[idx])
            }
            val rows = mutableListOf<List<ArrowColorKeyItem>>()
            val usedRows = mutableSetOf<String>()
            var guard = 0
            while (rows.size < rowCount && guard < 200) {
                guard++
                val seq = (0 until rowLen).map { keyItems[rng.nextInt(keyItems.size)] }
                val rowSig = seq.joinToString("-") { it.direction.name }
                if (usedRows.add(rowSig)) {
                    rows.add(seq)
                }
            }
            val keySig = keyItems.joinToString(",") { "${it.color.id}:${it.direction.name}" }
            val rowsSig = rows.joinToString("|") { row -> row.joinToString("-") { it.direction.name } }
            ArrowColorPatternLevel(
                level = level,
                questionId = "acp_${level}_$attempt",
                signature = "ACP_L${level}_${keySig}_$rowsSig",
                keyMappings = keyItems,
                rows = rows,
            ) to emptyList()
        } as ArrowColorPatternLevel
    }

    fun generateColorSymbolCode(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): ColorSymbolCodeLevel {
        val keySize = when (level) {
            1, 2 -> 3
            3, 4 -> 4
            5, 6 -> 5
            7, 8 -> 6
            else -> 7
        }
        val rowCount = when (level) {
            1, 2 -> 3
            3, 4, 5, 6 -> 4
            else -> 5
        }
        val rowLen = when (level) {
            1, 2 -> 4
            3, 4, 5, 6 -> 5
            else -> 6
        }
        val symbolPool = listOf(
            LineMarkSymbol.HORIZONTAL,
            LineMarkSymbol.VERTICAL,
            LineMarkSymbol.SLASH,
            LineMarkSymbol.BACKSLASH,
            LineMarkSymbol.DOUBLE_HORIZONTAL,
            LineMarkSymbol.DOUBLE_VERTICAL,
            LineMarkSymbol.PLUS,
            LineMarkSymbol.CROSS_X,
        )

        return registry.generateUnique(ActivityId.COLOR_SYMBOL_CODE, level) { attempt, rng ->
            val colors = EduColor.entries.shuffled(rng).take(keySize)
            val symbols = symbolPool.shuffled(rng).take(keySize)
            val keyItems = (0 until keySize).map { ColorSymbolKeyItem(colors[it], symbols[it]) }
            val rows = mutableListOf<List<ColorSymbolKeyItem>>()
            val seen = mutableSetOf<String>()
            var guard = 0
            while (rows.size < rowCount && guard < 200) {
                guard++
                val row = (0 until rowLen).map { keyItems[rng.nextInt(keyItems.size)] }
                val sig = row.joinToString("-") { it.symbol.name }
                if (seen.add(sig)) rows.add(row)
            }
            val keySig = keyItems.joinToString(",") { "${it.color.id}:${it.symbol.name}" }
            val rowsSig = rows.joinToString("|") { r -> r.joinToString("-") { it.color.id } }
            ColorSymbolCodeLevel(
                level = level,
                questionId = "csc_${level}_$attempt",
                signature = "CSC_L${level}_${keySig}_$rowsSig",
                keyMappings = keyItems,
                rows = rows,
            ) to emptyList()
        } as ColorSymbolCodeLevel
    }

    fun generateNumberColorCode(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): NumberColorCodeLevel {
        val keySize = when (level) {
            1, 2 -> 3
            3, 4 -> 4
            5, 6 -> 5
            7, 8 -> 6
            else -> 7
        }
        val rowCount = when (level) {
            1, 2 -> 4
            3, 4 -> 5
            else -> 6
        }
        val rowLen = when (level) {
            1, 2 -> 4
            3, 4, 5, 6 -> 5
            else -> 6
        }

        return registry.generateUnique(ActivityId.NUMBER_COLOR_CODE, level) { attempt, rng ->
            val colors = EduColor.entries.shuffled(rng).take(keySize)
            val keyItems = (1..keySize).map { num ->
                NumberColorKeyItem(number = num, color = colors[num - 1])
            }
            val rows = mutableListOf<List<Int>>()
            val seen = mutableSetOf<String>()
            var guard = 0
            while (rows.size < rowCount && guard < 300) {
                guard++
                val digits = (0 until rowLen).map { rng.nextInt(1, keySize + 1) }
                val sig = digits.joinToString("")
                if (seen.add(sig)) rows.add(digits)
            }
            val keySig = keyItems.joinToString(",") { "${it.number}:${it.color.id}" }
            val rowsSig = rows.joinToString("|") { it.joinToString("") }
            NumberColorCodeLevel(
                level = level,
                questionId = "ncc_${level}_$attempt",
                signature = "NCC_L${level}_${keySig}_$rowsSig",
                keyMappings = keyItems,
                rows = rows,
            ) to emptyList()
        } as NumberColorCodeLevel
    }
}
