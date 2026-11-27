package com.morphic.habittracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Light Mode Palette — warm-neutral canvas, crisp white cards, deep slate-indigo primary, muted teal secondary
val LightPrimary = Color(0xFF4A5BD6)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE0E4FF)
val LightOnPrimaryContainer = Color(0xFF0E1B6C)

val LightSecondary = Color(0xFF00897B)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFBDF2EA)
val LightOnSecondaryContainer = Color(0xFF00201C)

val LightTertiary = Color(0xFFD97706)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFEF3C7)
val LightOnTertiaryContainer = Color(0xFF451A03)

val LightBackground = Color(0xFFF7F7F5)
val LightOnBackground = Color(0xFF17191E)
val LightSurface = Color(0xFFF7F7F5)
val LightOnSurface = Color(0xFF17191E)
val LightSurfaceVariant = Color(0xFFEAEAE6)
val LightOnSurfaceVariant = Color(0xFF4D515C)

val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFFBFBF9)
val LightSurfaceContainer = Color(0xFFFFFFFF)
val LightSurfaceContainerHigh = Color(0xFFF1F1ED)
val LightSurfaceContainerHighest = Color(0xFFE7E7E2)

val LightOutline = Color(0xFF7B7F8A)
val LightOutlineVariant = Color(0xFFE0E1DC)

val LightError = Color(0xFFDC2626)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF7F1D1D)

// Dark Mode Palette — deep charcoal-obsidian canvas, elevated slate cards, soft periwinkle primary, soft mint secondary
val DarkPrimary = Color(0xFF9BA8FF)
val DarkOnPrimary = Color(0xFF121F6E)
val DarkPrimaryContainer = Color(0xFF2B3A96)
val DarkOnPrimaryContainer = Color(0xFFE0E4FF)

val DarkSecondary = Color(0xFF5EEAD4)
val DarkOnSecondary = Color(0xFF003831)
val DarkSecondaryContainer = Color(0xFF0F4F47)
val DarkOnSecondaryContainer = Color(0xFFBDF2EA)

val DarkTertiary = Color(0xFFFBBF24)
val DarkOnTertiary = Color(0xFF451A03)
val DarkTertiaryContainer = Color(0xFF5C3A05)
val DarkOnTertiaryContainer = Color(0xFFFEF3C7)

val DarkBackground = Color(0xFF101216)
val DarkOnBackground = Color(0xFFECEEF2)
val DarkSurface = Color(0xFF101216)
val DarkOnSurface = Color(0xFFECEEF2)
val DarkSurfaceVariant = Color(0xFF252933)
val DarkOnSurfaceVariant = Color(0xFFA6ACBA)

val DarkSurfaceContainerLowest = Color(0xFF0C0E12)
val DarkSurfaceContainerLow = Color(0xFF15181E)
val DarkSurfaceContainer = Color(0xFF1A1D24)
val DarkSurfaceContainerHigh = Color(0xFF222630)
val DarkSurfaceContainerHighest = Color(0xFF2B303C)

val DarkOutline = Color(0xFF6B7280)
val DarkOutlineVariant = Color(0xFF2B303B)

val DarkError = Color(0xFFF87171)
val DarkOnError = Color(0xFF601010)
val DarkErrorContainer = Color(0xFF7F1D1D)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

// Semantic Brand Accents
val LightStreakAmber = Color(0xFFF59E0B)
val LightStreakAmberContainer = Color(0xFFFEF3C7)
val LightOnStreakAmberContainer = Color(0xFF92400E)

val DarkStreakAmber = Color(0xFFFBBF24)
val DarkStreakAmberContainer = Color(0xFF3A2A09)
val DarkOnStreakAmberContainer = Color(0xFFFDE68A)

val LightSuccess = Color(0xFF16A34A)
val DarkSuccess = Color(0xFF4ADE80)

/**
 * Curated habit accent swatch paired with accessible light/dark container tints.
 */
@Immutable
data class HabitSwatch(
    val key: String,
    val label: String,
    val colorArgb: Long,
    val color: Color,
    val lightContainer: Color,
    val darkContainer: Color,
    val onAccent: Color,
)

object HabitSwatches {
    val Indigo = HabitSwatch(
        key = "indigo",
        label = "Indigo",
        colorArgb = 0xFF4A5BD6,
        color = Color(0xFF4A5BD6),
        lightContainer = Color(0xFF4A5BD6).copy(alpha = 0.15f),
        darkContainer = Color(0xFF9BA8FF).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Teal = HabitSwatch(
        key = "teal",
        label = "Teal",
        colorArgb = 0xFF00897B,
        color = Color(0xFF00897B),
        lightContainer = Color(0xFF00897B).copy(alpha = 0.15f),
        darkContainer = Color(0xFF5EEAD4).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Coral = HabitSwatch(
        key = "coral",
        label = "Coral",
        colorArgb = 0xFFE8634A,
        color = Color(0xFFE8634A),
        lightContainer = Color(0xFFE8634A).copy(alpha = 0.15f),
        darkContainer = Color(0xFFFF8A75).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Amber = HabitSwatch(
        key = "amber",
        label = "Amber",
        colorArgb = 0xFFD97706,
        color = Color(0xFFD97706),
        lightContainer = Color(0xFFF59E0B).copy(alpha = 0.15f),
        darkContainer = Color(0xFFFBBF24).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Emerald = HabitSwatch(
        key = "emerald",
        label = "Emerald",
        colorArgb = 0xFF10B981,
        color = Color(0xFF10B981),
        lightContainer = Color(0xFF10B981).copy(alpha = 0.15f),
        darkContainer = Color(0xFF34D399).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Violet = HabitSwatch(
        key = "violet",
        label = "Violet",
        colorArgb = 0xFF7C3AED,
        color = Color(0xFF7C3AED),
        lightContainer = Color(0xFF7C3AED).copy(alpha = 0.15f),
        darkContainer = Color(0xFFA78BFA).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Rose = HabitSwatch(
        key = "rose",
        label = "Rose",
        colorArgb = 0xFFE11D48,
        color = Color(0xFFE11D48),
        lightContainer = Color(0xFFE11D48).copy(alpha = 0.15f),
        darkContainer = Color(0xFFFB7185).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Sky = HabitSwatch(
        key = "sky",
        label = "Sky",
        colorArgb = 0xFF0284C7,
        color = Color(0xFF0284C7),
        lightContainer = Color(0xFF0284C7).copy(alpha = 0.15f),
        darkContainer = Color(0xFF38BDF8).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Terracotta = HabitSwatch(
        key = "terracotta",
        label = "Terracotta",
        colorArgb = 0xFFC2410C,
        color = Color(0xFFC2410C),
        lightContainer = Color(0xFFC2410C).copy(alpha = 0.15f),
        darkContainer = Color(0xFFFB923C).copy(alpha = 0.22f),
        onAccent = Color.White,
    )
    val Slate = HabitSwatch(
        key = "slate",
        label = "Slate",
        colorArgb = 0xFF475569,
        color = Color(0xFF475569),
        lightContainer = Color(0xFF475569).copy(alpha = 0.15f),
        darkContainer = Color(0xFF94A3B8).copy(alpha = 0.22f),
        onAccent = Color.White,
    )

    val all: List<HabitSwatch> = listOf(
        Indigo,
        Teal,
        Coral,
        Amber,
        Emerald,
        Violet,
        Rose,
        Sky,
        Terracotta,
        Slate,
    )

    fun fromArgb(argb: Long): HabitSwatch {
        return all.firstOrNull { it.colorArgb == argb } ?: HabitSwatch(
            key = "custom",
            label = "Custom",
            colorArgb = argb,
            color = Color(argb),
            lightContainer = Color(argb).copy(alpha = 0.15f),
            darkContainer = Color(argb).copy(alpha = 0.22f),
            onAccent = Color.White,
        )
    }
}
