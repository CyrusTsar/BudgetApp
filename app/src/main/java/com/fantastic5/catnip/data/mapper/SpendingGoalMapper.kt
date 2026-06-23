package com.fantastic5.catnip.data.mapper

import com.fantastic5.catnip.data.model.SpendingGoalEntity
import com.fantastic5.catnip.remote.dto.SpendingGoalDto

fun SpendingGoalDto.toSpendingGoal(): SpendingGoalEntity {
    return SpendingGoalEntity(
        goalId = goalId,
        userId = userId,
        categoryId = categoryId,
        month = month,
        year = year,
        minGoal = minGoal,
        maxGoal = maxGoal
    )
}

fun SpendingGoalEntity.toDto(): SpendingGoalDto {
    return SpendingGoalDto(
        goalId = goalId,
        userId = userId,
        categoryId = categoryId,
        month = month,
        year = year,
        minGoal = minGoal,
        maxGoal = maxGoal
    )
}