package com.rizz.mandiri.assignment.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val MovieShapes = Shapes(
    // Chips, badges, small buttons
    extraSmall = RoundedCornerShape(4.dp),
    // Input fields, small cards
    small = RoundedCornerShape(8.dp),
    // Movie poster cards, dialogs
    medium = RoundedCornerShape(12.dp),
    // Bottom sheets, feature cards
    large = RoundedCornerShape(16.dp),
    // Full-bleed hero panels
    extraLarge = RoundedCornerShape(24.dp)
)
