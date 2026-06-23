package com.fantastic5.catnip.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fantastic5.catnip.data.model.PieChartInput
import com.fantastic5.catnip.ui.components.CatnipBalanceBadge
import com.fantastic5.catnip.ui.components.PieChart
import com.fantastic5.catnip.ui.viewModel.AnalysisViewModel
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.Month
import java.util.Date
import java.util.Locale

@Composable
fun GraphScreen(
    analysisVm: AnalysisViewModel,
    userId: String,
    onContinue: () -> Unit
) {

    val state by analysisVm.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {

        if (userId.isNotBlank()) {

            analysisVm.observeExpenses(userId)

            analysisVm.loadGoals(
                userId = userId,
                month = LocalDate.now().monthValue,
                year = LocalDate.now().year
            )
        }
    }

    LaunchedEffect(
        state.selectedMonth,
        state.selectedYear
    ) {

        if (userId.isNotBlank()) {

            analysisVm.refreshGoals(userId)
        }
    }

    val totalSpent =
        state.filteredExpenses.sumOf {
            it.amount
        }

    val monthName =
        Month.of(state.selectedMonth)
            .name
            .lowercase()
            .replaceFirstChar {
                it.uppercase()
            }

    val chartColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.error,
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer
    )

    val pieData =
        state.chartData.mapIndexed { index, slice ->

            PieChartInput(
                color =
                    chartColors[
                        index % chartColors.size
                    ],
                value = slice.amount.toFloat(),
                description = slice.category
            )
        }

    // OLD SEARCH SUGGESTIONS
    val matchingCategories =
        state.categories.filter {

            it.contains(
                state.searchQuery,
                ignoreCase = true
            )
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        Text("Analysis", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(24.dp))

        // Month Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.Center,
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = {
                    analysisVm.previousMonth()
                }
            ) {

                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = null
                )
            }

            Text(
                "$monthName ${state.selectedYear}"
            )

            IconButton(
                onClick = {
                    analysisVm.nextMonth()
                }
            ) {

                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null
                )
            }
        }

        // Search
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = {

                analysisVm.updateSearch(it)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            label = {

                Text("Search Category")
            }
        )

        // Suggestions
        if (
            state.searchQuery.isNotBlank() &&
            matchingCategories.isNotEmpty()
        ) {

            Card(
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Column {

                    matchingCategories.forEach { category ->

                        Text(
                            text = category,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    analysisVm.updateSearch(
                                        category
                                    )
                                }
                                .padding(12.dp)
                        )

                        HorizontalDivider()
                    }
                }
            }
        }

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )

        // Pie Chart
        PieChart(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp),
            radius = 250f,
            innerRadius = 120f,
            input = pieData,
            centerText =
                "Spent\nR${
                    String.format(
                        "%.2f",
                        totalSpent
                    )
                }"
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )

        // Goal Card
        Card(
            modifier =
                Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(
                    16.dp
                )
            ) {

                Text(
                    text =
                        "Minimum Goal: R${
                            String.format(
                                "%.2f",
                                state.minGoal
                            )
                        }"
                )

                Text(
                    text =
                        "Maximum Goal: R${
                            String.format(
                                "%.2f",
                                state.maxGoal
                            )
                        }"
                )

//                Text(
//                    text =
//                        "Spent: R${
//                            String.format(
//                                "%.2f",
//                                totalSpent
//                            )
//                        }"
//                )
            }
        }

        // Breakdown
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            state.chartData.forEach { slice ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = slice.category)
                    Text(text = "${String.format("%.1f", slice.percentage)}%")
                }
            }
        }
    }
}