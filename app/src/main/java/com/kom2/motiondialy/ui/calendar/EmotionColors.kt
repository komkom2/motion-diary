package com.kom2.motiondialy.ui.calendar

import androidx.compose.ui.graphics.Color

/** Blue (hue ~210) to orange (hue ~30) gradient colors for emotion picker. */
val EmotionGradientColors: List<Color> = listOf(
    Color(0xFF1565C0), // blue
    Color(0xFF1976D2),
    Color(0xFF1E88E5),
    Color(0xFF2196F3),
    Color(0xFF42A5F5),
    Color(0xFF64B5F6),
    Color(0xFF4DD0E1), // cyan
    Color(0xFF26A69A), // teal
    Color(0xFF66BB6A), // green
    Color(0xFF9CCC65),
    Color(0xFFC0CA33), // lime
    Color(0xFFD4E157),
    Color(0xFFFDD835), // yellow
    Color(0xFFFFB74D), // orange
    Color(0xFFFF9800),
    Color(0xFFF57C00),
    Color(0xFFE65100)  // deep orange
)

/** Default color for a day with no emotion set */
val DefaultDayEmotionColor = Color(0xFFE0E0E0)
