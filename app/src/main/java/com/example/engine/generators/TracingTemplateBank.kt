package com.example.engine.generators

import com.example.engine.QuestionUniquenessRegistry
import com.example.model.ActivityId
import com.example.model.NormalizedPoint
import com.example.model.TracingCategory
import com.example.model.TracingTemplate
import com.example.model.WorksheetLevelData.FingerTracingLevel
import kotlin.math.cos
import kotlin.math.sin

object TracingTemplateBank {

    private fun p(x: Float, y: Float) = NormalizedPoint(x, y)

    private fun circlePoints(cx: Float = 0.5f, cy: Float = 0.5f, rx: Float = 0.30f, ry: Float = 0.30f, steps: Int = 36): List<NormalizedPoint> {
        return (0..steps).map { i ->
            val angle = -Math.PI / 2.0 + (2.0 * Math.PI * i / steps)
            p(cx + (rx * cos(angle)).toFloat(), cy + (ry * sin(angle)).toFloat())
        }
    }

    private fun arcPoints(cx: Float, cy: Float, rx: Float, ry: Float, startDeg: Float, sweepDeg: Float, steps: Int = 20): List<NormalizedPoint> {
        return (0..steps).map { i ->
            val rad = Math.toRadians((startDeg + sweepDeg * i / steps).toDouble())
            p(cx + (rx * cos(rad)).toFloat(), cy + (ry * sin(rad)).toFloat())
        }
    }

    private val lineTemplates: List<TracingTemplate> = listOf(
        TracingTemplate("L_H1", TracingCategory.LINE, "Straight Line", listOf(listOf(p(0.15f, 0.50f), p(0.85f, 0.50f)))),
        TracingTemplate("L_V1", TracingCategory.LINE, "Vertical Line", listOf(listOf(p(0.50f, 0.15f), p(0.50f, 0.85f)))),
        TracingTemplate("L_D1", TracingCategory.LINE, "Slant Up", listOf(listOf(p(0.18f, 0.80f), p(0.82f, 0.20f)))),
        TracingTemplate("L_D2", TracingCategory.LINE, "Slant Down", listOf(listOf(p(0.18f, 0.20f), p(0.82f, 0.80f)))),
        TracingTemplate("L_ARC", TracingCategory.LINE, "Rainbow Arch", listOf(arcPoints(0.50f, 0.65f, 0.34f, 0.34f, 180f, 180f))),
        TracingTemplate("L_UARC", TracingCategory.LINE, "Smile Curve", listOf(arcPoints(0.50f, 0.35f, 0.34f, 0.34f, 180f, -180f))),
        TracingTemplate("L_ZIG1", TracingCategory.LINE, "Zigzag Path", listOf(listOf(p(0.12f, 0.68f), p(0.37f, 0.32f), p(0.62f, 0.68f), p(0.88f, 0.32f)))),
        TracingTemplate("L_ZIG2", TracingCategory.LINE, "Mountain Peaks", listOf(listOf(p(0.10f, 0.72f), p(0.26f, 0.28f), p(0.42f, 0.72f), p(0.58f, 0.28f), p(0.74f, 0.72f), p(0.90f, 0.28f)))),
        TracingTemplate(
            "L_WAVE1",
            TracingCategory.LINE,
            "Ocean Wave",
            listOf(
                (0..32).map { i ->
                    val t = i / 32f
                    p(0.12f + t * 0.76f, 0.50f - 0.18f * sin(t * Math.PI * 2.0).toFloat())
                }
            ),
        ),
        TracingTemplate(
            "L_WAVE2",
            TracingCategory.LINE,
            "Bumpy Waves",
            listOf(
                (0..40).map { i ->
                    val t = i / 40f
                    p(0.10f + t * 0.80f, 0.50f - 0.18f * sin(t * Math.PI * 4.0).toFloat())
                }
            ),
        ),
        TracingTemplate(
            "L_STEP",
            TracingCategory.LINE,
            "Castle Steps",
            listOf(listOf(p(0.14f, 0.72f), p(0.32f, 0.72f), p(0.32f, 0.42f), p(0.52f, 0.42f), p(0.52f, 0.72f), p(0.70f, 0.72f), p(0.70f, 0.28f), p(0.88f, 0.28f))),
        ),
        TracingTemplate(
            "L_SPIRAL",
            TracingCategory.LINE,
            "Swirl Loop",
            listOf(
                (0..44).map { i ->
                    val t = i / 44f
                    val ang = t * Math.PI * 3.5
                    val r = 0.06f + t * 0.28f
                    p(0.50f + (r * cos(ang)).toFloat(), 0.50f + (r * sin(ang)).toFloat())
                }
            ),
        ),
    )

    private val shapeTemplates: List<TracingTemplate> = listOf(
        TracingTemplate("S_CIRCLE", TracingCategory.SHAPE, "Circle", listOf(circlePoints()), closedShape = true),
        TracingTemplate("S_SQUARE", TracingCategory.SHAPE, "Square", listOf(listOf(p(0.24f, 0.24f), p(0.76f, 0.24f), p(0.76f, 0.76f), p(0.24f, 0.76f), p(0.24f, 0.24f))), closedShape = true),
        TracingTemplate("S_RECT", TracingCategory.SHAPE, "Rectangle", listOf(listOf(p(0.16f, 0.30f), p(0.84f, 0.30f), p(0.84f, 0.70f), p(0.16f, 0.70f), p(0.16f, 0.30f))), closedShape = true),
        TracingTemplate("S_TRI", TracingCategory.SHAPE, "Triangle", listOf(listOf(p(0.50f, 0.20f), p(0.80f, 0.76f), p(0.20f, 0.76f), p(0.50f, 0.20f))), closedShape = true),
        TracingTemplate("S_DIAMOND", TracingCategory.SHAPE, "Diamond", listOf(listOf(p(0.50f, 0.18f), p(0.78f, 0.50f), p(0.50f, 0.82f), p(0.22f, 0.50f), p(0.50f, 0.18f))), closedShape = true),
        TracingTemplate("S_OVAL", TracingCategory.SHAPE, "Oval", listOf(circlePoints(0.5f, 0.5f, 0.36f, 0.22f)), closedShape = true),
        TracingTemplate(
            "S_PENT",
            TracingCategory.SHAPE,
            "Pentagon",
            listOf(
                (0..5).map { i ->
                    val a = -Math.PI / 2.0 + 2.0 * Math.PI * i / 5.0
                    p(0.50f + (0.32 * cos(a)).toFloat(), 0.52f + (0.32 * sin(a)).toFloat())
                }
            ),
            closedShape = true,
        ),
        TracingTemplate(
            "S_HEX",
            TracingCategory.SHAPE,
            "Hexagon",
            listOf(
                (0..6).map { i ->
                    val a = -Math.PI / 2.0 + 2.0 * Math.PI * i / 6.0
                    p(0.50f + (0.32 * cos(a)).toFloat(), 0.50f + (0.32 * sin(a)).toFloat())
                }
            ),
            closedShape = true,
        ),
        TracingTemplate(
            "S_STAR",
            TracingCategory.SHAPE,
            "Star",
            listOf(
                (0..10).map { i ->
                    val a = -Math.PI / 2.0 + Math.PI * i / 5.0
                    val r = if (i % 2 == 0) 0.34f else 0.14f
                    p(0.50f + (r * cos(a)).toFloat(), 0.52f + (r * sin(a)).toFloat())
                }
            ),
            closedShape = true,
        ),
        TracingTemplate(
            "S_HEART",
            TracingCategory.SHAPE,
            "Heart",
            listOf(
                listOf(p(0.50f, 0.34f)) +
                    arcPoints(0.36f, 0.34f, 0.14f, 0.14f, 0f, -180f, 12) +
                    listOf(p(0.22f, 0.42f), p(0.50f, 0.80f), p(0.78f, 0.42f)) +
                    arcPoints(0.64f, 0.34f, 0.14f, 0.14f, 0f, -180f, 12) +
                    listOf(p(0.50f, 0.34f))
            ),
            closedShape = true,
        ),
    )

    private val numberTemplates: List<TracingTemplate> = listOf(
        TracingTemplate("N_0", TracingCategory.NUMBER, "Number 0", listOf(circlePoints(0.5f, 0.5f, 0.22f, 0.30f)), closedShape = true),
        TracingTemplate("N_1", TracingCategory.NUMBER, "Number 1", listOf(listOf(p(0.38f, 0.30f), p(0.52f, 0.20f), p(0.52f, 0.80f)))),
        TracingTemplate("N_2", TracingCategory.NUMBER, "Number 2", listOf(arcPoints(0.50f, 0.34f, 0.18f, 0.14f, 180f, 200f) + listOf(p(0.32f, 0.80f), p(0.70f, 0.80f)))),
        TracingTemplate("N_3", TracingCategory.NUMBER, "Number 3", listOf(arcPoints(0.48f, 0.35f, 0.18f, 0.15f, 210f, 240f) + arcPoints(0.48f, 0.65f, 0.19f, 0.15f, 270f, 240f))),
        TracingTemplate("N_4", TracingCategory.NUMBER, "Number 4", listOf(listOf(p(0.60f, 0.20f), p(0.30f, 0.58f), p(0.72f, 0.58f)), listOf(p(0.60f, 0.20f), p(0.60f, 0.80f)))),
        TracingTemplate("N_5", TracingCategory.NUMBER, "Number 5", listOf(listOf(p(0.68f, 0.20f), p(0.34f, 0.20f), p(0.34f, 0.46f)) + arcPoints(0.48f, 0.62f, 0.20f, 0.18f, 230f, 250f))),
        TracingTemplate("N_6", TracingCategory.NUMBER, "Number 6", listOf(arcPoints(0.52f, 0.34f, 0.20f, 0.14f, -30f, -150f) + listOf(p(0.32f, 0.64f)) + circlePoints(0.50f, 0.64f, 0.18f, 0.16f, 24))),
        TracingTemplate("N_7", TracingCategory.NUMBER, "Number 7", listOf(listOf(p(0.30f, 0.22f), p(0.70f, 0.22f), p(0.42f, 0.80f)))),
        TracingTemplate("N_8", TracingCategory.NUMBER, "Number 8", listOf(circlePoints(0.50f, 0.35f, 0.16f, 0.15f, 20) + circlePoints(0.50f, 0.65f, 0.18f, 0.15f, 20))),
        TracingTemplate("N_9", TracingCategory.NUMBER, "Number 9", listOf(circlePoints(0.50f, 0.36f, 0.18f, 0.16f, 24) + listOf(p(0.68f, 0.36f), p(0.68f, 0.80f)))),
    ) + listOf(10, 12, 14, 15, 20, 24, 30, 45).map { twoDigit ->
        val d1 = twoDigit / 10
        val d2 = twoDigit % 10
        TracingTemplate(
            id = "N_$twoDigit",
            category = TracingCategory.NUMBER,
            displayTitle = "Number $twoDigit",
            strokes = shiftDigit(d1, -0.19f) + shiftDigit(d2, 0.19f),
        )
    }

    private fun shiftDigit(digit: Int, dx: Float): List<List<NormalizedPoint>> {
        val base = when (digit) {
            0 -> listOf(circlePoints(0.5f, 0.5f, 0.12f, 0.26f, 20))
            1 -> listOf(listOf(p(0.44f, 0.30f), p(0.52f, 0.22f), p(0.52f, 0.78f)))
            2 -> listOf(arcPoints(0.50f, 0.35f, 0.12f, 0.12f, 180f, 200f) + listOf(p(0.38f, 0.78f), p(0.62f, 0.78f)))
            3 -> listOf(arcPoints(0.49f, 0.36f, 0.12f, 0.13f, 210f, 240f) + arcPoints(0.49f, 0.64f, 0.13f, 0.13f, 270f, 240f))
            4 -> listOf(listOf(p(0.58f, 0.22f), p(0.38f, 0.56f), p(0.64f, 0.56f)), listOf(p(0.58f, 0.22f), p(0.58f, 0.78f)))
            else -> listOf(listOf(p(0.60f, 0.22f), p(0.40f, 0.22f), p(0.40f, 0.46f)) + arcPoints(0.49f, 0.62f, 0.13f, 0.15f, 230f, 250f))
        }
        return base.map { stroke -> stroke.map { pt -> p(pt.x + dx, pt.y) } }
    }

    private val alphabetTemplates: List<TracingTemplate> = listOf(
        TracingTemplate("A_U_A", TracingCategory.ALPHABET, "Letter A", listOf(listOf(p(0.50f, 0.18f), p(0.24f, 0.80f)), listOf(p(0.50f, 0.18f), p(0.76f, 0.80f)), listOf(p(0.34f, 0.56f), p(0.66f, 0.56f)))),
        TracingTemplate("A_U_B", TracingCategory.ALPHABET, "Letter B", listOf(listOf(p(0.32f, 0.20f), p(0.32f, 0.80f)), listOf(p(0.32f, 0.20f), p(0.58f, 0.20f), p(0.68f, 0.34f), p(0.58f, 0.48f), p(0.32f, 0.48f)), listOf(p(0.32f, 0.48f), p(0.60f, 0.48f), p(0.70f, 0.64f), p(0.60f, 0.80f), p(0.32f, 0.80f)))),
        TracingTemplate("A_U_C", TracingCategory.ALPHABET, "Letter C", listOf(arcPoints(0.54f, 0.50f, 0.26f, 0.30f, -45f, -270f))),
        TracingTemplate("A_U_D", TracingCategory.ALPHABET, "Letter D", listOf(listOf(p(0.32f, 0.20f), p(0.32f, 0.80f)), listOf(p(0.32f, 0.20f)) + arcPoints(0.44f, 0.50f, 0.28f, 0.30f, -90f, 180f) + listOf(p(0.32f, 0.80f)))),
        TracingTemplate("A_U_E", TracingCategory.ALPHABET, "Letter E", listOf(listOf(p(0.34f, 0.20f), p(0.34f, 0.80f)), listOf(p(0.34f, 0.20f), p(0.68f, 0.20f)), listOf(p(0.34f, 0.50f), p(0.62f, 0.50f)), listOf(p(0.34f, 0.80f), p(0.68f, 0.80f)))),
        TracingTemplate("A_U_F", TracingCategory.ALPHABET, "Letter F", listOf(listOf(p(0.34f, 0.20f), p(0.34f, 0.80f)), listOf(p(0.34f, 0.20f), p(0.68f, 0.20f)), listOf(p(0.34f, 0.50f), p(0.62f, 0.50f)))),
        TracingTemplate("A_U_G", TracingCategory.ALPHABET, "Letter G", listOf(arcPoints(0.52f, 0.50f, 0.26f, 0.30f, -45f, -280f) + listOf(p(0.74f, 0.54f), p(0.54f, 0.54f)))),
        TracingTemplate("A_U_H", TracingCategory.ALPHABET, "Letter H", listOf(listOf(p(0.30f, 0.20f), p(0.30f, 0.80f)), listOf(p(0.70f, 0.20f), p(0.70f, 0.80f)), listOf(p(0.30f, 0.50f), p(0.70f, 0.50f)))),
        TracingTemplate("A_U_I", TracingCategory.ALPHABET, "Letter I", listOf(listOf(p(0.50f, 0.20f), p(0.50f, 0.80f)), listOf(p(0.34f, 0.20f), p(0.66f, 0.20f)), listOf(p(0.34f, 0.80f), p(0.66f, 0.80f)))),
        TracingTemplate("A_U_J", TracingCategory.ALPHABET, "Letter J", listOf(listOf(p(0.62f, 0.20f), p(0.62f, 0.64f)) + arcPoints(0.46f, 0.64f, 0.16f, 0.16f, 0f, 170f))),
        TracingTemplate("A_U_K", TracingCategory.ALPHABET, "Letter K", listOf(listOf(p(0.32f, 0.20f), p(0.32f, 0.80f)), listOf(p(0.68f, 0.20f), p(0.32f, 0.52f), p(0.68f, 0.80f)))),
        TracingTemplate("A_U_L", TracingCategory.ALPHABET, "Letter L", listOf(listOf(p(0.34f, 0.20f), p(0.34f, 0.80f), p(0.68f, 0.80f)))),
        TracingTemplate("A_U_M", TracingCategory.ALPHABET, "Letter M", listOf(listOf(p(0.22f, 0.80f), p(0.28f, 0.20f), p(0.50f, 0.56f), p(0.72f, 0.20f), p(0.78f, 0.80f)))),
        TracingTemplate("A_U_N", TracingCategory.ALPHABET, "Letter N", listOf(listOf(p(0.28f, 0.80f), p(0.28f, 0.20f), p(0.72f, 0.80f), p(0.72f, 0.20f)))),
        TracingTemplate("A_U_O", TracingCategory.ALPHABET, "Letter O", listOf(circlePoints(0.5f, 0.5f, 0.26f, 0.30f)), closedShape = true),
        TracingTemplate("A_U_P", TracingCategory.ALPHABET, "Letter P", listOf(listOf(p(0.34f, 0.20f), p(0.34f, 0.80f)), listOf(p(0.34f, 0.20f)) + arcPoints(0.48f, 0.36f, 0.20f, 0.16f, -90f, 180f) + listOf(p(0.34f, 0.52f)))),
        TracingTemplate("A_U_R", TracingCategory.ALPHABET, "Letter R", listOf(listOf(p(0.34f, 0.20f), p(0.34f, 0.80f)), listOf(p(0.34f, 0.20f)) + arcPoints(0.48f, 0.35f, 0.20f, 0.15f, -90f, 180f) + listOf(p(0.34f, 0.50f), p(0.68f, 0.80f)))),
        TracingTemplate("A_U_S", TracingCategory.ALPHABET, "Letter S", listOf(arcPoints(0.50f, 0.35f, 0.18f, 0.15f, -20f, -220f) + arcPoints(0.50f, 0.65f, 0.18f, 0.15f, -90f, 230f))),
        TracingTemplate("A_U_T", TracingCategory.ALPHABET, "Letter T", listOf(listOf(p(0.24f, 0.20f), p(0.76f, 0.20f)), listOf(p(0.50f, 0.20f), p(0.50f, 0.80f)))),
        TracingTemplate("A_U_U", TracingCategory.ALPHABET, "Letter U", listOf(listOf(p(0.28f, 0.20f), p(0.28f, 0.58f)) + arcPoints(0.50f, 0.58f, 0.22f, 0.22f, 180f, -180f) + listOf(p(0.72f, 0.20f)))),
        TracingTemplate("A_U_V", TracingCategory.ALPHABET, "Letter V", listOf(listOf(p(0.24f, 0.20f), p(0.50f, 0.80f), p(0.76f, 0.20f)))),
        TracingTemplate("A_U_W", TracingCategory.ALPHABET, "Letter W", listOf(listOf(p(0.18f, 0.20f), p(0.34f, 0.80f), p(0.50f, 0.44f), p(0.66f, 0.80f), p(0.82f, 0.20f)))),
        TracingTemplate("A_U_X", TracingCategory.ALPHABET, "Letter X", listOf(listOf(p(0.26f, 0.20f), p(0.74f, 0.80f)), listOf(p(0.74f, 0.20f), p(0.26f, 0.80f)))),
        TracingTemplate("A_U_Y", TracingCategory.ALPHABET, "Letter Y", listOf(listOf(p(0.26f, 0.20f), p(0.50f, 0.50f), p(0.74f, 0.20f)), listOf(p(0.50f, 0.50f), p(0.50f, 0.80f)))),
        TracingTemplate("A_U_Z", TracingCategory.ALPHABET, "Letter Z", listOf(listOf(p(0.26f, 0.20f), p(0.74f, 0.20f), p(0.26f, 0.80f), p(0.74f, 0.80f)))),
        // Lowercase letters
        TracingTemplate("A_L_a", TracingCategory.ALPHABET, "Letter a", listOf(circlePoints(0.46f, 0.58f, 0.18f, 0.20f, 24), listOf(p(0.64f, 0.38f), p(0.64f, 0.78f)))),
        TracingTemplate("A_L_b", TracingCategory.ALPHABET, "Letter b", listOf(listOf(p(0.34f, 0.18f), p(0.34f, 0.78f)), circlePoints(0.52f, 0.58f, 0.18f, 0.20f, 24))),
        TracingTemplate("A_L_c", TracingCategory.ALPHABET, "Letter c", listOf(arcPoints(0.54f, 0.56f, 0.20f, 0.22f, -45f, -270f))),
        TracingTemplate("A_L_d", TracingCategory.ALPHABET, "Letter d", listOf(circlePoints(0.48f, 0.58f, 0.18f, 0.20f, 24), listOf(p(0.66f, 0.18f), p(0.66f, 0.78f)))),
        TracingTemplate("A_L_e", TracingCategory.ALPHABET, "Letter e", listOf(listOf(p(0.34f, 0.56f), p(0.68f, 0.56f)) + arcPoints(0.50f, 0.56f, 0.18f, 0.20f, 0f, -310f))),
        TracingTemplate("A_L_h", TracingCategory.ALPHABET, "Letter h", listOf(listOf(p(0.34f, 0.18f), p(0.34f, 0.78f)), listOf(p(0.34f, 0.52f)) + arcPoints(0.50f, 0.52f, 0.16f, 0.16f, 180f, 180f) + listOf(p(0.66f, 0.78f)))),
        TracingTemplate("A_L_i", TracingCategory.ALPHABET, "Letter i", listOf(listOf(p(0.50f, 0.42f), p(0.50f, 0.78f)), listOf(p(0.48f, 0.24f), p(0.52f, 0.24f)))),
        TracingTemplate("A_L_l", TracingCategory.ALPHABET, "Letter l", listOf(listOf(p(0.50f, 0.20f), p(0.50f, 0.78f)))),
        TracingTemplate("A_L_m", TracingCategory.ALPHABET, "Letter m", listOf(listOf(p(0.22f, 0.78f), p(0.22f, 0.42f)) + arcPoints(0.36f, 0.50f, 0.14f, 0.14f, 180f, 180f) + listOf(p(0.50f, 0.78f), p(0.50f, 0.50f)) + arcPoints(0.64f, 0.50f, 0.14f, 0.14f, 180f, 180f) + listOf(p(0.78f, 0.78f)))),
        TracingTemplate("A_L_n", TracingCategory.ALPHABET, "Letter n", listOf(listOf(p(0.32f, 0.42f), p(0.32f, 0.78f)), listOf(p(0.32f, 0.52f)) + arcPoints(0.50f, 0.52f, 0.18f, 0.16f, 180f, 180f) + listOf(p(0.68f, 0.78f)))),
        TracingTemplate("A_L_o", TracingCategory.ALPHABET, "Letter o", listOf(circlePoints(0.50f, 0.56f, 0.20f, 0.22f, 28)), closedShape = true),
        TracingTemplate("A_L_p", TracingCategory.ALPHABET, "Letter p", listOf(listOf(p(0.34f, 0.36f), p(0.34f, 0.86f)), circlePoints(0.52f, 0.54f, 0.18f, 0.18f, 24))),
        TracingTemplate("A_L_s", TracingCategory.ALPHABET, "Letter s", listOf(arcPoints(0.50f, 0.46f, 0.14f, 0.12f, -20f, -220f) + arcPoints(0.50f, 0.68f, 0.14f, 0.12f, -90f, 230f))),
        TracingTemplate("A_L_t", TracingCategory.ALPHABET, "Letter t", listOf(listOf(p(0.50f, 0.20f), p(0.50f, 0.78f), p(0.62f, 0.78f)), listOf(p(0.34f, 0.40f), p(0.66f, 0.40f)))),
        TracingTemplate("A_L_u", TracingCategory.ALPHABET, "Letter u", listOf(listOf(p(0.32f, 0.38f), p(0.32f, 0.62f)) + arcPoints(0.50f, 0.62f, 0.18f, 0.16f, 180f, -180f) + listOf(p(0.68f, 0.38f), p(0.68f, 0.78f)))),
        TracingTemplate("A_L_v", TracingCategory.ALPHABET, "Letter v", listOf(listOf(p(0.30f, 0.38f), p(0.50f, 0.78f), p(0.70f, 0.38f)))),
        TracingTemplate("A_L_z", TracingCategory.ALPHABET, "Letter z", listOf(listOf(p(0.30f, 0.40f), p(0.70f, 0.40f), p(0.30f, 0.78f), p(0.70f, 0.78f)))),
    )

    fun generateFingerTracing(
        level: Int,
        registry: QuestionUniquenessRegistry,
    ): FingerTracingLevel {
        val taskCount = if (level <= 4) 2 else 3
        val simpleLines = lineTemplates.take(6)
        val advLines = lineTemplates.drop(6)
        val simpleShapes = shapeTemplates.take(5)
        val advShapes = shapeTemplates.drop(5)
        val singleDigits = numberTemplates.filter { it.id.length == 3 }
        val twoDigits = numberTemplates.filter { it.id.length > 3 }
        val upperLetters = alphabetTemplates.filter { it.id.startsWith("A_U_") }
        val lowerLetters = alphabetTemplates.filter { it.id.startsWith("A_L_") }

        val levelPool: List<TracingTemplate> = when (level) {
            1 -> simpleLines + simpleShapes.take(3)
            2 -> simpleLines + singleDigits.take(5) + upperLetters.take(6)
            3 -> simpleShapes + upperLetters.take(12) + singleDigits
            4 -> advLines.take(3) + lowerLetters.take(8) + singleDigits
            5 -> upperLetters + simpleShapes + advLines.take(4)
            6 -> lowerLetters + advShapes + singleDigits
            7 -> upperLetters + lowerLetters + twoDigits.take(4)
            8 -> advShapes + twoDigits + advLines
            9 -> upperLetters.drop(10) + lowerLetters.drop(6) + twoDigits + advShapes
            else -> advLines + advShapes + twoDigits + upperLetters + lowerLetters
        }

        return registry.generateUnique(ActivityId.FINGER_TRACING, level) { attempt, rng ->
            val unused = levelPool.filter { !registry.isSubItemUsed(ActivityId.FINGER_TRACING, it.id) }.shuffled(rng)
            val rest = levelPool.filter { it !in unused }.shuffled(rng)
            val ordered = (unused + rest).distinctBy { it.id }
            // Try to diversify categories in the same level
            val chosen = mutableListOf<TracingTemplate>()
            val cats = TracingCategory.entries.shuffled(rng)
            for (cat in cats) {
                if (chosen.size >= taskCount) break
                ordered.firstOrNull { it.category == cat && it !in chosen }?.let { chosen.add(it) }
            }
            for (item in ordered) {
                if (chosen.size >= taskCount) break
                if (item !in chosen) chosen.add(item)
            }

            val sig = "FT_L${level}_" + chosen.joinToString("|") { it.id }
            val subSigs = chosen.map { it.id }
            FingerTracingLevel(
                level = level,
                questionId = "ft_${level}_$attempt",
                signature = sig,
                tasks = chosen,
            ) to subSigs
        } as FingerTracingLevel
    }
}
