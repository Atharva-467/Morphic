package com.morphic.habittracker.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class HabitIconOption(
    val key: String,
    val label: String,
    val vector: ImageVector,
)

object HabitIcons {
    val all: List<HabitIconOption> = listOf(
        HabitIconOption("code", "Coding", Icons.Rounded.Code),
        HabitIconOption("book", "Reading", Icons.AutoMirrored.Rounded.MenuBook),
        HabitIconOption("brain", "Deep Study", Icons.Rounded.Psychology),
        HabitIconOption("timer", "Focus Timer", Icons.Rounded.Timer),
        HabitIconOption("language", "Language", Icons.Rounded.Language),
        HabitIconOption("science", "Science", Icons.Rounded.Science),
        HabitIconOption("writing", "Journaling", Icons.Rounded.EditNote),
        HabitIconOption("fitness", "Strength", Icons.Rounded.FitnessCenter),
        HabitIconOption("run", "Running", Icons.AutoMirrored.Rounded.DirectionsRun),
        HabitIconOption("meditation", "Mindfulness", Icons.Rounded.SelfImprovement),
        HabitIconOption("water", "Hydration", Icons.Rounded.WaterDrop),
        HabitIconOption("sleep", "Sleep", Icons.Rounded.Bedtime),
        HabitIconOption("nutrition", "Nutrition", Icons.Rounded.Restaurant),
        HabitIconOption("music", "Music", Icons.Rounded.MusicNote),
        HabitIconOption("art", "Creative", Icons.Rounded.Brush),
        HabitIconOption("finance", "Finance", Icons.Rounded.AccountBalanceWallet),
        HabitIconOption("checklist", "Habit", Icons.Rounded.CheckCircle),
        HabitIconOption("star", "Goal", Icons.Rounded.Star),
    )

    private val byKey: Map<String, HabitIconOption> = all.associateBy { it.key }

    fun vectorFor(key: String): ImageVector = byKey[key]?.vector ?: Icons.Rounded.CheckCircle

    fun labelFor(key: String): String = byKey[key]?.label ?: "Habit"
}
