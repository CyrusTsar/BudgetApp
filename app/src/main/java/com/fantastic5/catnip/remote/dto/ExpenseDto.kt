package com.fantastic5.catnip.remote.dto

data class ExpenseDto(
    val expenseId: String = "",
    val userId: String = "",
    val categoryId: String = "",
    val name: String = "",
    val amount: Double = 0.0,
    val startDate: String = "",
    val endDate: String = "",
    val category: String = "",
    val imageUri: String? = null
)