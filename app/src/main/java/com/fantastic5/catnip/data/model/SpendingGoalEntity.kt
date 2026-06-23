package com.fantastic5.catnip.data.model

/**
 * Represents a spending goal set by a user for a specific period (month/year).
 * Goals can be overall monthly goals or specific to a category.
 */

data class SpendingGoalEntity(
    val goalId: String = "",

    val userId: String,

    /**
     * The ID of the category this goal applies to.
     * categoryId = 0 indicates an overall monthly spending goal.
     * categoryId > 0 indicates a category-specific spending goal.
     */
    val categoryId: String = "OVERALL",

    val month: Int = 0,
    val year: Int = 0,
    val minGoal: Double = 0.0,
    val maxGoal: Double = 0.0
)
