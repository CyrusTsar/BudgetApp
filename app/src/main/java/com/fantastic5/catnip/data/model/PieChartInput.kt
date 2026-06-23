package com.fantastic5.catnip.data.model

import androidx.compose.ui.graphics.Color

data class PieChartInput(
    val color: Color,
    val value: Float,
    val description: String,
    val isTapped: Boolean = false
)