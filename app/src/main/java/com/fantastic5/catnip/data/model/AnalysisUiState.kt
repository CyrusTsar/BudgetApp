package com.fantastic5.catnip.data.model

import com.fantastic5.catnip.data.model.ChartSlice
import com.fantastic5.catnip.data.model.Expense
import java.time.LocalDate

data class AnalysisUiState(
    val categories: List<String> = emptyList(),//so that it auto suggests the already existing categories
    val expenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val chartData: List<ChartSlice> = emptyList(),
    val searchQuery: String = "",
    val selectedWeek: Int = 1,
    val catnip: Int = 10,
    val selectedDate: String? = null,//for the calendar
    val loading: Boolean = false,
    val minGoal: Double = 0.0,
    val maxGoal: Double = 0.0,
    val selectedMonth: Int = LocalDate.now().monthValue,
    val selectedYear: Int = LocalDate.now().year
)