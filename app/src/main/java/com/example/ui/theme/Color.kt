package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand & Worksheet Palette
val BrandBlue = Color(0xFF2563EB)
val BrandBlueLight = Color(0xFFDBEAFE)
val BrandSky = Color(0xFF0EA5E9)
val BrandMint = Color(0xFF10B981)
val BrandMintLight = Color(0xFFD1FAE5)
val BrandAmber = Color(0xFFF59E0B)
val BrandAmberLight = Color(0xFFFEF3C7)
val BrandCoral = Color(0xFFF43F5E)
val BrandCoralLight = Color(0xFFFFE4E6)
val BrandPurple = Color(0xFF8B5CF6)
val BrandPurpleLight = Color(0xFFEDE9FE)

// Paper & Ink Tokens
val DeskCanvas = Color(0xFFF3F6FB)
val WorksheetWhite = Color(0xFFFFFFFF)
val WorksheetBorder = Color(0xFFE2E8F0)
val WorksheetBorderStrong = Color(0xFFCBD5E1)
val InkDark = Color(0xFF0F172A)
val InkMuted = Color(0xFF64748B)
val InkSubtle = Color(0xFF94A3B8)

// Educational Object Palette (consistent across dots, dice, color coding, shapes)
enum class EduColor(
    val id: String,
    val label: String,
    val color: Color,
    val contentColor: Color = Color.White,
) {
    RED("red", "Red", Color(0xFFEF4444)),
    BLUE("blue", "Blue", Color(0xFF2563EB)),
    GREEN("green", "Green", Color(0xFF16A34A)),
    YELLOW("yellow", "Yellow", Color(0xFFFACC15), Color(0xFF1E293B)),
    PURPLE("purple", "Purple", Color(0xFF8B5CF6)),
    ORANGE("orange", "Orange", Color(0xFFF97316)),
    PINK("pink", "Pink", Color(0xFFEC4899)),
    CYAN("cyan", "Cyan", Color(0xFF06B6D4)),
    BROWN("brown", "Brown", Color(0xFF92400E)),
    LIME("lime", "Lime", Color(0xFF84CC16), Color(0xFF1E293B)),
}
