package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.data.model.AnalysisUiState
import com.fantastic5.catnip.data.model.ChartSlice
import com.fantastic5.catnip.data.model.Expense
import com.fantastic5.catnip.remote.firestore.FirebaseExpenseRepository
import com.fantastic5.catnip.remote.firestore.FirebaseGoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

class AnalysisViewModel(
    private val expenseRepository: FirebaseExpenseRepository,
    private val goalRepository: FirebaseGoalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        AnalysisUiState(
            selectedWeek = currentWeek()
        )
    )

    private val formatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy")

    val state = _state.asStateFlow()

    fun observeExpenses(userId: String) {

        viewModelScope.launch {

            expenseRepository
                .getExpenses(userId)
                .collect { expenses ->

                    updateState(expenses)
                }
        }
    }

    fun updateSearch(query: String) {

        _state.update {
            it.copy(
                searchQuery = query
            )
        }

        updateState(_state.value.expenses)
    }

    fun nextMonth() {

        _state.update {

            if (it.selectedMonth == 12) {

                it.copy(
                    selectedMonth = 1,
                    selectedYear = it.selectedYear + 1
                )

            } else {

                it.copy(
                    selectedMonth = it.selectedMonth + 1
                )
            }
        }

        updateState(_state.value.expenses)
    }

    fun previousMonth() {

        _state.update {

            if (it.selectedMonth == 1) {

                it.copy(
                    selectedMonth = 12,
                    selectedYear = it.selectedYear - 1
                )

            } else {

                it.copy(
                    selectedMonth = it.selectedMonth - 1
                )
            }
        }

        updateState(_state.value.expenses)
    }


    private fun expenseMonth(dateString: String): Int {
        return try {
            LocalDate.parse(dateString, formatter).monthValue
        } catch (e: Exception) {
            -1
        }
    }

    private fun expenseYear(dateString: String): Int {
        return try {
            LocalDate.parse(dateString, formatter).year
        } catch (e: Exception) {
            -1
        }
    }

    private fun updateState(
        expenses: List<Expense>
    ) {

        val query = _state.value.searchQuery
        val selectedMonth = _state.value.selectedMonth
        val selectedYear = _state.value.selectedYear

        val filteredExpenses =
            expenses
                .filter { expense ->
                    expenseMonth(expense.startDate) == selectedMonth &&
                            expenseYear(expense.startDate) == selectedYear
                }
                .filter { expense ->
                    query.isBlank() ||
                            expense.category.contains(query, ignoreCase = true)
                }

        // Suggestions come from ALL categories
        val categories =
            expenses
                .map {
                    it.category
                }
                .distinct()
                .sorted()

        _state.update {

            it.copy(
                expenses = expenses,
                filteredExpenses = filteredExpenses,
                chartData = buildChartData(
                    filteredExpenses
                ),
                categories = categories
            )
        }
    }

    private fun buildChartData(
        expenses: List<Expense>
    ): List<ChartSlice> {

        if (expenses.isEmpty()) {
            return emptyList()
        }

        val total =
            expenses.sumOf {
                it.amount
            }

        return expenses
            .groupBy {
                it.category
            }
            .map { (category, categoryExpenses) ->

                val categoryTotal =
                    categoryExpenses.sumOf {
                        it.amount
                    }

                ChartSlice(
                    category = category,
                    amount = categoryTotal,
                    percentage =
                        (
                                (categoryTotal / total) * 100
                                ).toFloat()
                )
            }
            .sortedByDescending {
                it.amount
            }
    }

    fun loadGoals(
        userId: String,
        month: Int,
        year: Int
    ) {

        viewModelScope.launch {

            val goal =
                goalRepository.getMonthlyGoal(
                    userId,
                    month,
                    year
                )

            _state.update {

                it.copy(
                    minGoal = goal?.minGoal ?: 0.0,
                    maxGoal = goal?.maxGoal ?: 0.0
                )
            }
        }
    }

    fun refreshGoals(
        userId: String
    ) {

        viewModelScope.launch {

            val goal =
                goalRepository.getMonthlyGoal(
                    userId,
                    _state.value.selectedMonth,
                    _state.value.selectedYear
                )

            _state.update {

                it.copy(
                    minGoal = goal?.minGoal ?: 0.0,
                    maxGoal = goal?.maxGoal ?: 0.0
                )
            }
        }
    }

    private fun currentWeek(): Int {

        return LocalDate.now()
            .get(
                WeekFields.of(
                    Locale.getDefault()
                ).weekOfYear()
            )
    }
}