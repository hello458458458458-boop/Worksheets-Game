package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ActivityId
import com.example.model.ArrowDirection
import com.example.model.CountingObjectType
import com.example.model.GeoMarkerShape
import com.example.model.LineMarkSymbol
import com.example.model.WorksheetSymbol
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandSky
import com.example.ui.theme.EduColor
import com.example.ui.theme.InkDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WorksheetSymbolGraphic(
    symbol: WorksheetSymbol,
    color: Color,
    size: Dp = 28.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        drawWorksheetSymbol(symbol, color, center, this.size.minDimension * 0.42f)
    }
}

fun DrawScope.drawWorksheetSymbol(
    symbol: WorksheetSymbol,
    color: Color,
    center: Offset,
    r: Float,
) {
    when (symbol) {
        WorksheetSymbol.STAR -> {
            val path = Path()
            for (i in 0 until 10) {
                val a = -PI / 2.0 + PI * i / 5.0
                val rad = if (i % 2 == 0) r else r * 0.44f
                val x = center.x + (rad * cos(a)).toFloat()
                val y = center.y + (rad * sin(a)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = color)
        }
        WorksheetSymbol.HEART -> {
            val path = Path().apply {
                moveTo(center.x, center.y + r * 0.85f)
                cubicTo(center.x - r * 1.25f, center.y + r * 0.05f, center.x - r * 0.85f, center.y - r * 0.95f, center.x, center.y - r * 0.30f)
                cubicTo(center.x + r * 0.85f, center.y - r * 0.95f, center.x + r * 1.25f, center.y + r * 0.05f, center.x, center.y + r * 0.85f)
                close()
            }
            drawPath(path, color = color)
        }
        WorksheetSymbol.TRIANGLE -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r * 0.92f)
                lineTo(center.x + r * 0.92f, center.y + r * 0.78f)
                lineTo(center.x - r * 0.92f, center.y + r * 0.78f)
                close()
            }
            drawPath(path, color = color)
        }
        WorksheetSymbol.SQUARE -> {
            drawRoundRect(
                color = color,
                topLeft = Offset(center.x - r * 0.82f, center.y - r * 0.82f),
                size = Size(r * 1.64f, r * 1.64f),
                cornerRadius = CornerRadius(r * 0.18f, r * 0.18f),
            )
        }
        WorksheetSymbol.CIRCLE -> {
            drawCircle(color = color, radius = r * 0.86f, center = center)
        }
        WorksheetSymbol.DIAMOND -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r * 0.95f)
                lineTo(center.x + r * 0.85f, center.y)
                lineTo(center.x, center.y + r * 0.95f)
                lineTo(center.x - r * 0.85f, center.y)
                close()
            }
            drawPath(path, color = color)
        }
        WorksheetSymbol.CRESCENT -> {
            val outer = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(center.x - r * 0.85f, center.y - r * 0.85f, center.x + r * 0.85f, center.y + r * 0.85f))
            }
            val inner = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(center.x - r * 0.40f, center.y - r * 0.92f, center.x + r * 1.15f, center.y + r * 0.70f))
            }
            val crescent = Path().apply {
                op(outer, inner, androidx.compose.ui.graphics.PathOperation.Difference)
            }
            drawPath(crescent, color = color)
        }
        WorksheetSymbol.PLUS -> {
            val arm = r * 0.34f
            drawRoundRect(
                color = color,
                topLeft = Offset(center.x - arm, center.y - r * 0.86f),
                size = Size(arm * 2f, r * 1.72f),
                cornerRadius = CornerRadius(arm * 0.4f, arm * 0.4f),
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(center.x - r * 0.86f, center.y - arm),
                size = Size(r * 1.72f, arm * 2f),
                cornerRadius = CornerRadius(arm * 0.4f, arm * 0.4f),
            )
        }
        WorksheetSymbol.HEXAGON -> {
            val path = Path()
            for (i in 0 until 6) {
                val a = -PI / 2.0 + PI * i / 3.0
                val x = center.x + (r * 0.9f * cos(a)).toFloat()
                val y = center.y + (r * 0.9f * sin(a)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = color)
        }
        WorksheetSymbol.PENTAGON -> {
            val path = Path()
            for (i in 0 until 5) {
                val a = -PI / 2.0 + 2.0 * PI * i / 5.0
                val x = center.x + (r * 0.9f * cos(a)).toFloat()
                val y = center.y + (r * 0.9f * sin(a)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = color)
        }
    }
}

@Composable
fun ArrowDirectionGraphic(
    direction: ArrowDirection,
    color: Color = InkDark,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        drawArrowDirection(direction, color, center, this.size.minDimension * 0.38f)
    }
}

fun DrawScope.drawArrowDirection(
    direction: ArrowDirection,
    color: Color,
    center: Offset,
    r: Float,
) {
    rotate(degrees = direction.angleDegrees, pivot = center) {
        val strokeW = (r * 0.28f).coerceAtLeast(2.5f)
        drawLine(
            color = color,
            start = Offset(center.x, center.y + r * 0.85f),
            end = Offset(center.x, center.y - r * 0.65f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round,
        )
        val head = Path().apply {
            moveTo(center.x - r * 0.56f, center.y - r * 0.16f)
            lineTo(center.x, center.y - r * 0.85f)
            lineTo(center.x + r * 0.56f, center.y - r * 0.16f)
        }
        drawPath(
            path = head,
            color = color,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun LineMarkSymbolGraphic(
    symbol: LineMarkSymbol,
    color: Color = InkDark,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        drawLineMarkSymbol(symbol, color, center, this.size.minDimension * 0.38f)
    }
}

fun DrawScope.drawLineMarkSymbol(
    symbol: LineMarkSymbol,
    color: Color,
    center: Offset,
    r: Float,
    strokeWidth: Float = (r * 0.24f).coerceAtLeast(2.6f),
) {
    when (symbol) {
        LineMarkSymbol.HORIZONTAL -> {
            drawLine(color, Offset(center.x - r, center.y), Offset(center.x + r, center.y), strokeWidth, StrokeCap.Round)
        }
        LineMarkSymbol.VERTICAL -> {
            drawLine(color, Offset(center.x, center.y - r), Offset(center.x, center.y + r), strokeWidth, StrokeCap.Round)
        }
        LineMarkSymbol.SLASH -> {
            drawLine(color, Offset(center.x - r * 0.78f, center.y + r * 0.78f), Offset(center.x + r * 0.78f, center.y - r * 0.78f), strokeWidth, StrokeCap.Round)
        }
        LineMarkSymbol.BACKSLASH -> {
            drawLine(color, Offset(center.x - r * 0.78f, center.y - r * 0.78f), Offset(center.x + r * 0.78f, center.y + r * 0.78f), strokeWidth, StrokeCap.Round)
        }
        LineMarkSymbol.DOUBLE_HORIZONTAL -> {
            val d = r * 0.38f
            drawLine(color, Offset(center.x - r * 0.85f, center.y - d), Offset(center.x + r * 0.85f, center.y - d), strokeWidth, StrokeCap.Round)
            drawLine(color, Offset(center.x - r * 0.85f, center.y + d), Offset(center.x + r * 0.85f, center.y + d), strokeWidth, StrokeCap.Round)
        }
        LineMarkSymbol.DOUBLE_VERTICAL -> {
            val d = r * 0.38f
            drawLine(color, Offset(center.x - d, center.y - r * 0.85f), Offset(center.x - d, center.y + r * 0.85f), strokeWidth, StrokeCap.Round)
            drawLine(color, Offset(center.x + d, center.y - r * 0.85f), Offset(center.x + d, center.y + r * 0.85f), strokeWidth, StrokeCap.Round)
        }
        LineMarkSymbol.PLUS -> {
            drawLine(color, Offset(center.x - r * 0.85f, center.y), Offset(center.x + r * 0.85f, center.y), strokeWidth, StrokeCap.Round)
            drawLine(color, Offset(center.x, center.y - r * 0.85f), Offset(center.x, center.y + r * 0.85f), strokeWidth, StrokeCap.Round)
        }
        LineMarkSymbol.CROSS_X -> {
            drawLine(color, Offset(center.x - r * 0.72f, center.y - r * 0.72f), Offset(center.x + r * 0.72f, center.y + r * 0.72f), strokeWidth, StrokeCap.Round)
            drawLine(color, Offset(center.x - r * 0.72f, center.y + r * 0.72f), Offset(center.x + r * 0.72f, center.y - r * 0.72f), strokeWidth, StrokeCap.Round)
        }
        LineMarkSymbol.SQUARE_FRAME -> {
            drawRoundRect(
                color = color,
                topLeft = Offset(center.x - r * 0.95f, center.y - r * 0.95f),
                size = Size(r * 1.9f, r * 1.9f),
                cornerRadius = CornerRadius(r * 0.2f, r * 0.2f),
                style = Stroke(width = strokeWidth),
            )
        }
        LineMarkSymbol.CIRCLE_FRAME -> {
            drawCircle(
                color = color,
                radius = r * 0.96f,
                center = center,
                style = Stroke(width = strokeWidth),
            )
        }
    }
}

@Composable
fun GeoMarkerShapeGraphic(
    shape: GeoMarkerShape,
    strokeColor: Color = InkDark,
    innerDotColor: Color? = null,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension * 0.44f
        drawGeoMarkerOutline(shape, strokeColor, center, r, strokeWidth = (r * 0.16f).coerceAtLeast(2.4f))
        if (innerDotColor != null) {
            drawCircle(color = innerDotColor, radius = r * 0.34f, center = center)
        }
    }
}

fun DrawScope.drawGeoMarkerOutline(
    shape: GeoMarkerShape,
    color: Color,
    center: Offset,
    r: Float,
    strokeWidth: Float = 3f,
) {
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (shape) {
        GeoMarkerShape.TRIANGLE -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r * 0.95f, center.y + r * 0.80f)
                lineTo(center.x - r * 0.95f, center.y + r * 0.80f)
                close()
            }
            drawPath(path, color = color, style = stroke)
        }
        GeoMarkerShape.INVERTED_TRIANGLE -> {
            val path = Path().apply {
                moveTo(center.x - r * 0.95f, center.y - r * 0.78f)
                lineTo(center.x + r * 0.95f, center.y - r * 0.78f)
                lineTo(center.x, center.y + r)
                close()
            }
            drawPath(path, color = color, style = stroke)
        }
        GeoMarkerShape.CIRCLE -> {
            drawCircle(color = color, radius = r * 0.92f, center = center, style = stroke)
        }
        GeoMarkerShape.SHIELD_PENTAGON -> {
            val path = Path().apply {
                moveTo(center.x - r * 0.82f, center.y - r * 0.78f)
                lineTo(center.x + r * 0.82f, center.y - r * 0.78f)
                lineTo(center.x + r * 0.82f, center.y + r * 0.15f)
                lineTo(center.x, center.y + r * 0.95f)
                lineTo(center.x - r * 0.82f, center.y + r * 0.15f)
                close()
            }
            drawPath(path, color = color, style = stroke)
        }
        GeoMarkerShape.HOUSE_PENTAGON -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r * 0.95f)
                lineTo(center.x + r * 0.85f, center.y - r * 0.18f)
                lineTo(center.x + r * 0.85f, center.y + r * 0.82f)
                lineTo(center.x - r * 0.85f, center.y + r * 0.82f)
                lineTo(center.x - r * 0.85f, center.y - r * 0.18f)
                close()
            }
            drawPath(path, color = color, style = stroke)
        }
        GeoMarkerShape.DIAMOND -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r * 0.88f, center.y)
                lineTo(center.x, center.y + r)
                lineTo(center.x - r * 0.88f, center.y)
                close()
            }
            drawPath(path, color = color, style = stroke)
        }
        GeoMarkerShape.HEXAGON -> {
            val path = Path()
            for (i in 0 until 6) {
                val a = -PI / 2.0 + PI * i / 3.0
                val x = center.x + (r * 0.94f * cos(a)).toFloat()
                val y = center.y + (r * 0.94f * sin(a)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = color, style = stroke)
        }
    }
}

fun DrawScope.drawCountingObject(
    type: CountingObjectType,
    center: Offset,
    r: Float,
    highlighted: Boolean = false,
) {
    if (highlighted) {
        drawCircle(color = BrandAmber.copy(alpha = 0.25f), radius = r * 1.35f, center = center)
        drawCircle(color = BrandAmber, radius = r * 1.35f, center = center, style = Stroke(width = 2.5f))
    }
    when (type) {
        CountingObjectType.STAR -> drawWorksheetSymbol(WorksheetSymbol.STAR, Color(0xFFFACC15), center, r)
        CountingObjectType.HEART -> drawWorksheetSymbol(WorksheetSymbol.HEART, Color(0xFFEC4899), center, r)
        CountingObjectType.SUN -> {
            val sunColor = Color(0xFFF97316)
            for (i in 0 until 8) {
                val a = i * PI / 4.0
                drawLine(
                    color = sunColor,
                    start = Offset(center.x + (r * 0.65f * cos(a)).toFloat(), center.y + (r * 0.65f * sin(a)).toFloat()),
                    end = Offset(center.x + (r * 1.05f * cos(a)).toFloat(), center.y + (r * 1.05f * sin(a)).toFloat()),
                    strokeWidth = (r * 0.16f).coerceAtLeast(2f),
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(color = Color(0xFFFB923C), radius = r * 0.54f, center = center)
        }
        CountingObjectType.APPLE -> {
            drawCircle(color = Color(0xFFEF4444), radius = r * 0.78f, center = Offset(center.x, center.y + r * 0.1f))
            // Stem
            drawLine(
                color = Color(0xFF78350F),
                start = Offset(center.x, center.y - r * 0.55f),
                end = Offset(center.x + r * 0.08f, center.y - r * 0.95f),
                strokeWidth = (r * 0.16f).coerceAtLeast(2f),
                cap = StrokeCap.Round,
            )
            // Leaf
            val leaf = Path().apply {
                moveTo(center.x + r * 0.05f, center.y - r * 0.75f)
                quadraticTo(center.x + r * 0.55f, center.y - r * 1.05f, center.x + r * 0.58f, center.y - r * 0.62f)
                quadraticTo(center.x + r * 0.25f, center.y - r * 0.55f, center.x + r * 0.05f, center.y - r * 0.75f)
                close()
            }
            drawPath(leaf, color = Color(0xFF22C55E))
        }
        CountingObjectType.FLOWER -> {
            val petalColor = Color(0xFFA855F7)
            for (i in 0 until 5) {
                val a = -PI / 2.0 + 2.0 * PI * i / 5.0
                drawCircle(
                    color = petalColor,
                    radius = r * 0.36f,
                    center = Offset(center.x + (r * 0.50f * cos(a)).toFloat(), center.y + (r * 0.50f * sin(a)).toFloat()),
                )
            }
            drawCircle(color = Color(0xFFFACC15), radius = r * 0.30f, center = center)
        }
        CountingObjectType.MOON -> drawWorksheetSymbol(WorksheetSymbol.CRESCENT, Color(0xFF14B8A6), center, r)
    }
}

@Composable
fun DiceFaceGraphic(
    dots: Int,
    color: EduColor,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = color.color,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
        )
        val pipR = w * 0.095f
        val left = w * 0.26f
        val mid = w * 0.50f
        val right = w * 0.74f
        val top = h * 0.26f
        val midY = h * 0.50f
        val bot = h * 0.74f

        val pips = when (dots) {
            1 -> listOf(Offset(mid, midY))
            2 -> listOf(Offset(left, top), Offset(right, bot))
            3 -> listOf(Offset(left, top), Offset(mid, midY), Offset(right, bot))
            4 -> listOf(Offset(left, top), Offset(right, top), Offset(left, bot), Offset(right, bot))
            5 -> listOf(Offset(left, top), Offset(right, top), Offset(mid, midY), Offset(left, bot), Offset(right, bot))
            else -> listOf(Offset(left, top), Offset(right, top), Offset(left, midY), Offset(right, midY), Offset(left, bot), Offset(right, bot))
        }
        pips.forEach { pt ->
            drawCircle(color = Color.White, radius = pipR, center = pt)
        }
    }
}

@Composable
fun ActivityIconGraphic(
    activityId: ActivityId,
    size: Dp = 42.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val c = center
        val r = w * 0.34f
        drawCircle(color = activityId.accentColor.copy(alpha = 0.14f), radius = w * 0.48f, center = c)
        when (activityId) {
            ActivityId.SYMBOL_ALPHA -> {
                drawWorksheetSymbol(WorksheetSymbol.STAR, BrandAmber, Offset(c.x - r * 0.35f, c.y - r * 0.2f), r * 0.58f)
                drawWorksheetSymbol(WorksheetSymbol.HEART, BrandCoral, Offset(c.x + r * 0.38f, c.y + r * 0.25f), r * 0.52f)
            }
            ActivityId.COLOR_DOT_COUNT -> {
                drawCircle(color = EduColor.GREEN.color, radius = r * 0.34f, center = Offset(c.x - r * 0.42f, c.y - r * 0.30f))
                drawCircle(color = EduColor.BLUE.color, radius = r * 0.34f, center = Offset(c.x + r * 0.42f, c.y - r * 0.25f))
                drawCircle(color = EduColor.ORANGE.color, radius = r * 0.34f, center = Offset(c.x, c.y + r * 0.42f))
            }
            ActivityId.DICE_ADDITION -> {
                drawRoundRect(
                    color = BrandCoral,
                    topLeft = Offset(c.x - r * 0.72f, c.y - r * 0.72f),
                    size = Size(r * 1.44f, r * 1.44f),
                    cornerRadius = CornerRadius(r * 0.3f, r * 0.3f),
                )
                drawCircle(color = Color.White, radius = r * 0.14f, center = Offset(c.x - r * 0.32f, c.y - r * 0.32f))
                drawCircle(color = Color.White, radius = r * 0.14f, center = c)
                drawCircle(color = Color.White, radius = r * 0.14f, center = Offset(c.x + r * 0.32f, c.y + r * 0.32f))
            }
            ActivityId.ARROW_COLOR_PATTERN -> {
                drawArrowDirection(ArrowDirection.UP_RIGHT, BrandPurple, c, r * 0.85f)
            }
            ActivityId.ROBOT_GRID -> {
                drawRoundRect(
                    color = BrandSky,
                    topLeft = Offset(c.x - r * 0.65f, c.y - r * 0.55f),
                    size = Size(r * 1.3f, r * 1.1f),
                    cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                )
                drawCircle(color = Color.White, radius = r * 0.16f, center = Offset(c.x - r * 0.26f, c.y - r * 0.08f))
                drawCircle(color = Color.White, radius = r * 0.16f, center = Offset(c.x + r * 0.26f, c.y - r * 0.08f))
                drawLine(Color.White, Offset(c.x - r * 0.26f, c.y + r * 0.28f), Offset(c.x + r * 0.26f, c.y + r * 0.28f), 3f, StrokeCap.Round)
            }
            ActivityId.COLOR_SYMBOL_CODE -> {
                drawRoundRect(
                    color = BrandAmber.copy(alpha = 0.25f),
                    topLeft = Offset(c.x - r * 0.72f, c.y - r * 0.72f),
                    size = Size(r * 1.44f, r * 1.44f),
                    cornerRadius = CornerRadius(r * 0.25f, r * 0.25f),
                )
                drawLineMarkSymbol(LineMarkSymbol.CROSS_X, InkDark, c, r * 0.55f, 4f)
            }
            ActivityId.NUMBER_BONDS -> {
                drawLine(InkDark, Offset(c.x, c.y - r * 0.35f), Offset(c.x - r * 0.55f, c.y + r * 0.5f), 2.5f)
                drawLine(InkDark, Offset(c.x, c.y - r * 0.35f), Offset(c.x + r * 0.55f, c.y + r * 0.5f), 2.5f)
                drawCircle(color = BrandCoral, radius = r * 0.38f, center = Offset(c.x, c.y - r * 0.45f))
                drawCircle(color = Color.White, radius = r * 0.28f, center = Offset(c.x - r * 0.55f, c.y + r * 0.5f))
                drawCircle(color = BrandCoral, radius = r * 0.28f, center = Offset(c.x - r * 0.55f, c.y + r * 0.5f), style = Stroke(2.5f))
                drawCircle(color = Color.White, radius = r * 0.28f, center = Offset(c.x + r * 0.55f, c.y + r * 0.5f))
                drawCircle(color = BrandCoral, radius = r * 0.28f, center = Offset(c.x + r * 0.55f, c.y + r * 0.5f), style = Stroke(2.5f))
            }
            ActivityId.SHAPE_COLOR_MARK -> {
                drawCircle(color = BrandBlue, radius = r * 0.52f, center = c)
                drawLineMarkSymbol(LineMarkSymbol.SQUARE_FRAME, InkDark, c, r * 0.78f, 3.2f)
            }
            ActivityId.OBJECT_COUNT -> {
                drawCountingObject(CountingObjectType.APPLE, c, r * 0.85f)
            }
            ActivityId.SHAPE_COLOR_RECOG -> {
                drawGeoMarkerOutline(GeoMarkerShape.TRIANGLE, InkDark, c, r * 0.92f, 3.2f)
                drawCircle(color = BrandMint, radius = r * 0.32f, center = Offset(c.x, c.y + r * 0.22f))
            }
            ActivityId.FRACTIONS -> {
                drawArc(
                    color = BrandPurple,
                    startAngle = -90f,
                    sweepAngle = 270f,
                    useCenter = true,
                    topLeft = Offset(c.x - r * 0.8f, c.y - r * 0.8f),
                    size = Size(r * 1.6f, r * 1.6f),
                )
                drawCircle(color = InkDark, radius = r * 0.8f, center = c, style = Stroke(2.8f))
            }
            ActivityId.NUMBER_COLOR_CODE -> {
                drawCircle(color = EduColor.ORANGE.color, radius = r * 0.36f, center = Offset(c.x - r * 0.45f, c.y))
                drawCircle(color = EduColor.PURPLE.color, radius = r * 0.36f, center = Offset(c.x + r * 0.45f, c.y))
            }
            ActivityId.FINGER_TRACING -> {
                val p = Path().apply {
                    moveTo(c.x - r * 0.8f, c.y + r * 0.45f)
                    quadraticTo(c.x - r * 0.2f, c.y - r * 0.85f, c.x + r * 0.8f, c.y - r * 0.1f)
                }
                drawPath(
                    p,
                    color = BrandMint,
                    style = Stroke(width = 5f, cap = StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                )
                drawCircle(color = BrandBlue, radius = r * 0.22f, center = Offset(c.x - r * 0.8f, c.y + r * 0.45f))
            }
        }
    }
}
