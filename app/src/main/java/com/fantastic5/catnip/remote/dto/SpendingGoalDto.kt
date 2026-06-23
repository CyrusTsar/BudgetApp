package com.fantastic5.catnip.remote.dto

data class SpendingGoalDto(
    val goalId: String = "",
    val userId: String = "",
    val categoryId: String = "OVERALL",
    val month: Int = 0,
    val year: Int = 0,
    val minGoal: Double = 0.0,
    val maxGoal: Double = 0.0
)