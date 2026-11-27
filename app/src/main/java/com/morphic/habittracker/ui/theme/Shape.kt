package com.morphic.habittracker.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val MorphicShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

object MorphicTokens {
    val ChipShape = RoundedCornerShape(12.dp)
    val CardShape = RoundedCornerShape(20.dp)
    val HeroCardShape = RoundedCornerShape(28.dp)
    val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val PillShape = CircleShape
    val HeatmapCellRadius = 4.dp

    val ScreenHorizontalPadding = 16.dp
    val CardVerticalSpacing = 12.dp
    val CardInnerPadding = 16.dp
    val HeroCardInnerPadding = 20.dp
}
