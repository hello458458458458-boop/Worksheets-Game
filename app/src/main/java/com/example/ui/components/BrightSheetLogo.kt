package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandSky
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original BrightSheet SVG-equivalent vector logo rendered with Compose Canvas.
 * Combines a crisp rounded worksheet page, colorful geometric learning shapes,
 * and a friendly diagonal pencil drawing a dotted path.
 */
@Composable
fun BrightSheetLogoMark(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Blue rounded badge backdrop
        drawRoundRect(
            brush = Brush.linearGradient(listOf(BrandBlue, BrandSky)),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
            size = Size(w, h),
        )

        // Subtle worksheet shadow
        val pageLeft = w * 0.19f
        val pageTop = h * 0.15f
        val pageW = w * 0.56f
        val pageH = h * 0.70f
        drawRoundRect(
            color = Color(0x300F172A),
            topLeft = Offset(pageLeft + w * 0.03f, pageTop + h * 0.03f),
            size = Size(pageW, pageH),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
        )

        // White worksheet sheet with folded corner
        val fold = w * 0.13f
        val pagePath = Path().apply {
            val r = w * 0.07f
            moveTo(pageLeft + r, pageTop)
            lineTo(pageLeft + pageW - fold, pageTop)
            lineTo(pageLeft + pageW, pageTop + fold)
            lineTo(pageLeft + pageW, pageTop + pageH - r)
            quadraticTo(pageLeft + pageW, pageTop + pageH, pageLeft + pageW - r, pageTop + pageH)
            lineTo(pageLeft + r, pageTop + pageH)
            quadraticTo(pageLeft, pageTop + pageH, pageLeft, pageTop + pageH - r)
            lineTo(pageLeft, pageTop + r)
            quadraticTo(pageLeft, pageTop, pageLeft + r, pageTop)
            close()
        }
        drawPath(pagePath, color = Color.White)

        // Corner fold triangle
        val foldPath = Path().apply {
            moveTo(pageLeft + pageW - fold, pageTop)
            lineTo(pageLeft + pageW - fold, pageTop + fold)
            lineTo(pageLeft + pageW, pageTop + fold)
            close()
        }
        drawPath(foldPath, color = BrandBlueLight)

        // Header bars on sheet
        drawRoundRect(
            color = Color(0xFFCBD5E1),
            topLeft = Offset(pageLeft + w * 0.08f, pageTop + h * 0.10f),
            size = Size(w * 0.24f, h * 0.045f),
            cornerRadius = CornerRadius(4f, 4f),
        )

        // Star (Amber)
        drawStar(
            center = Offset(pageLeft + pageW * 0.30f, pageTop + pageH * 0.39f),
            outerR = w * 0.085f,
            color = BrandAmber,
        )

        // Triangle (Mint)
        val triCx = pageLeft + pageW * 0.68f
        val triCy = pageTop + pageH * 0.40f
        val triR = w * 0.085f
        val triPath = Path().apply {
            moveTo(triCx, triCy - triR)
            lineTo(triCx + triR * 0.9f, triCy + triR * 0.78f)
            lineTo(triCx - triR * 0.9f, triCy + triR * 0.78f)
            close()
        }
        drawPath(triPath, color = BrandMint)

        // Circle (Coral)
        drawCircle(
            color = BrandCoral,
            radius = w * 0.072f,
            center = Offset(pageLeft + pageW * 0.30f, pageTop + pageH * 0.71f),
        )

        // Square (Purple)
        drawRoundRect(
            color = BrandPurple,
            topLeft = Offset(pageLeft + pageW * 0.56f, pageTop + pageH * 0.61f),
            size = Size(w * 0.13f, w * 0.13f),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f),
        )

        // Friendly diagonal pencil
        rotate(degrees = 28f, pivot = Offset(w * 0.78f, h * 0.60f)) {
            val px = w * 0.72f
            val py = h * 0.36f
            val pw = w * 0.11f
            val ph = h * 0.34f
            // Eraser
            drawRoundRect(
                color = Color(0xFFFB7185),
                topLeft = Offset(px, py),
                size = Size(pw, ph * 0.20f),
                cornerRadius = CornerRadius(pw * 0.3f, pw * 0.3f),
            )
            // Ferrule
            drawRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(px, py + ph * 0.18f),
                size = Size(pw, ph * 0.10f),
            )
            // Body
            drawRect(
                color = BrandAmber,
                topLeft = Offset(px, py + ph * 0.28f),
                size = Size(pw, ph * 0.58f),
            )
            // Tip
            val tip = Path().apply {
                moveTo(px, py + ph * 0.86f)
                lineTo(px + pw, py + ph * 0.86f)
                lineTo(px + pw * 0.5f, py + ph * 1.08f)
                close()
            }
            drawPath(tip, color = Color(0xFFFEF3C7))
            val lead = Path().apply {
                moveTo(px + pw * 0.32f, py + ph * 0.98f)
                lineTo(px + pw * 0.68f, py + ph * 0.98f)
                lineTo(px + pw * 0.5f, py + ph * 1.08f)
                close()
            }
            drawPath(lead, color = InkDark)
        }
    }
}

@Composable
fun BrightSheetWordmark(
    logoSize: Dp = 48.dp,
    showTagline: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        BrightSheetLogoMark(size = logoSize)
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = "BrightSheet",
                style = MaterialTheme.typography.headlineMedium,
                color = InkDark,
            )
            if (showTagline) {
                Text(
                    text = "Playful Learning Worksheets",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                )
            }
        }
    }
}

private fun DrawScope.drawStar(center: Offset, outerR: Float, color: Color) {
    val innerR = outerR * 0.44f
    val path = Path()
    for (i in 0 until 10) {
        val angle = -PI / 2.0 + PI * i / 5.0
        val r = if (i % 2 == 0) outerR else innerR
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color, style = androidx.compose.ui.graphics.drawscope.Fill)
    drawPath(path, color = color, style = Stroke(width = 1.5f, join = StrokeJoin.Round, cap = StrokeCap.Round))
}
