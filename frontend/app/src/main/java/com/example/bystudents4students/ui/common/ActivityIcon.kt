package com.example.bystudents4students.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

fun getActivityIcon(activityName: String?): ImageVector {
    return when (activityName?.lowercase()) {
        "učenje" -> Icons.Rounded.School
        "projekat" -> Icons.Rounded.Work
        "kafa" -> Icons.Rounded.LocalCafe
        "bioskop" -> Icons.Rounded.Movie
        "druženje" -> Icons.Rounded.Group
        "sportska aktivnost" -> Icons.Rounded.SportsSoccer
        else -> Icons.Rounded.HelpOutline
    }
}