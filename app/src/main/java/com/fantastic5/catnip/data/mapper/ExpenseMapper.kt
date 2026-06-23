package com.fantastic5.catnip.data.mapper

import com.fantastic5.catnip.data.model.Expense
import com.fantastic5.catnip.remote.dto.ExpenseDto

fun ExpenseDto.toExpense(): Expense {
    return Expense(
        expenseId = expenseId,
        userId = userId,
        categoryId = categoryId,
        name = name,
        amount = amount,
        startDate = startDate,
        endDate = endDate,
        category = category,
        imageUri = imageUri
    )
}

fun Expense.toDto(): ExpenseDto {
    return ExpenseDto(
        expenseId = expenseId,
        userId = userId,
        categoryId = categoryId,
        name = name,
        amount = amount,
        startDate = startDate,
        endDate = endDate,
        category = category,
        imageUri = imageUri
    )
}