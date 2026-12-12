package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Screenshot-Matched Warm Gold Header & Deep Teal Palette
val HeaderGold = Color(0xFFF6DF90)
val HeaderGoldDark = Color(0xFF2B2514)
val HeaderGoldText = Color(0xFF1F2A24)

val TealPrimary = Color(0xFF0E6B74)
val TealDark = Color(0xFF094E55)
val TealContainer = Color(0xFFD7EFF2)
val OnTealContainer = Color(0xFF07363B)

val GoldAccent = Color(0xFFC59B27)
val GoldSoft = Color(0xFFF7E7B4)
val HighlightYellow = Color(0xFFFCE883)

// Reading Log 2x2 Pastel Stat Card Colors (from Screenshot 3)
val StatMintBg = Color(0xFFEBF6EC)
val StatMintTint = Color(0xFF237A4B)
val StatBlueBg = Color(0xFFEAF3FA)
val StatBlueTint = Color(0xFF1A659E)
val StatAmberBg = Color(0xFFFDF3DF)
val StatAmberTint = Color(0xFFA86A11)
val StatPurpleBg = Color(0xFFF3ECFA)
val StatPurpleTint = Color(0xFF6B3FA0)

// Neutral Surfaces
val WarmPaper = Color(0xFFF8F8F5)
val SurfaceCardLight = Color(0xFFFFFFFF)
val OutlineLight = Color(0xFFDCE3DF)

val NightBackground = Color(0xFF0F1614)
val NightSurface = Color(0xFF17221E)
val NightSurfaceElevated = Color(0xFF1F2E28)
val NightTextPrimary = Color(0xFFEDE8DA)
val NightTextSecondary = Color(0xFFAAB8B1)
val TealNightPrimary = Color(0xFF56C4CE)

enum class MushafBgTheme(
    val id: String,
    val labelAr: String,
    val backgroundColor: Color,
    val pageSurfaceColor: Color,
    val textColor: Color,
    val secondaryTextColor: Color,
    val borderColor: Color,
    val accentColor: Color,
    val isDark: Boolean
) {
    WHITE(
        id = "WHITE",
        labelAr = "أبيض",
        backgroundColor = Color(0xFFF5F6F5),
        pageSurfaceColor = Color(0xFFFFFFFF),
        textColor = Color(0xFF1A221E),
        secondaryTextColor = Color(0xFF5A6B63),
        borderColor = Color(0xFFD8E0DC),
        accentColor = Color(0xFF0E6B74),
        isDark = false
    ),
    CREAM(
        id = "CREAM",
        labelAr = "كريمي",
        backgroundColor = Color(0xFFF4EBD7),
        pageSurfaceColor = Color(0xFFFBF5E6),
        textColor = Color(0xFF2B2115),
        secondaryTextColor = Color(0xFF6E5D47),
        borderColor = Color(0xFFE3D4B4),
        accentColor = Color(0xFF2B6E4F),
        isDark = false
    ),
    MINT(
        id = "MINT",
        labelAr = "أخضر فاتح",
        backgroundColor = Color(0xFFE2F0E6),
        pageSurfaceColor = Color(0xFFEDF7F0),
        textColor = Color(0xFF132A1E),
        secondaryTextColor = Color(0xFF476A56),
        borderColor = Color(0xFFC4DFCC),
        accentColor = Color(0xFF1E6E46),
        isDark = false
    ),
    SKY(
        id = "SKY",
        labelAr = "أزرق سماوي",
        backgroundColor = Color(0xFFE0ECF6),
        pageSurfaceColor = Color(0xFFEDF4FA),
        textColor = Color(0xFF142433),
        secondaryTextColor = Color(0xFF496278),
        borderColor = Color(0xFFC2D7E8),
        accentColor = Color(0xFF0E6B74),
        isDark = false
    ),
    NIGHT(
        id = "NIGHT",
        labelAr = "ليلي",
        backgroundColor = Color(0xFF0C1210),
        pageSurfaceColor = Color(0xFF141D1A),
        textColor = Color(0xFFECE6D8),
        secondaryTextColor = Color(0xFF9DB0A6),
        borderColor = Color(0xFF283A33),
        accentColor = Color(0xFF56C4CE),
        isDark = true
    );

    companion object {
        fun fromId(id: String): MushafBgTheme = entries.find { it.id == id } ?: WHITE
    }
}
