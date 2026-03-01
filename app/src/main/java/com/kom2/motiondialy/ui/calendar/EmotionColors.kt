package com.kom2.motiondialy.ui.calendar

import androidx.compose.ui.graphics.Color

/** Blue (hue ~210) to orange (hue ~30) gradient colors for emotion picker. */
val EmotionGradientColors = listOf(

// 🌊 Blue
Color(0xFF5C90D1),  // blue
Color(0xFF92A5E8),  // soft sky blue

// 💜 Purple
Color(0xFFC9B9FF),  // lavender
Color(0xFFE4C0FE),  // soft lilac

// 🌸 Pink
Color(0xFFFFC8FC),  // pastel pink
Color(0xFFFFCCDA),  // blush pink

// 🍊 Orange
Color(0xFFFFD0B1),  // peach
Color(0xFFFFE4BE),  // soft apricot

// 🌼 Yellow
Color(0xFFFFFACB),  // pastel yellow
Color(0xFFFFFDE2)   // creamy light yellow
)

/** Default color for a day with no emotion set */
val DefaultDayEmotionColor = Color(0xFFFFFFFF)
