package com.fantastic5.catnip.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fantastic5.catnip.ui.viewModel.BudgetUiState
import com.fantastic5.catnip.ui.viewModel.BudgetViewModel
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    budgetVm: BudgetViewModel,
    userId: String?,
    onContinue: () -> Unit
) {
    // Collect states from ViewModel
    val monthlyGoal by budgetVm.monthlyGoal.collectAsStateWithLifecycle()
    val categoryGoals by budgetVm.categoryGoals.collectAsStateWithLifecycle()
    val allMonthlyGoals by budgetVm.allMonthlyGoals.collectAsStateWithLifecycle()
    val categories by budgetVm.categories.collectAsStateWithLifecycle()
    val uiState by budgetVm.uiState.collectAsStateWithLifecycle()

    val now = LocalDate.now()
    // Local state for input fields
    var monthText by remember { mutableStateOf(now.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)) }
    var yearText by remember { mutableStateOf(now.year.toString()) }
    var minGoalText by remember { mutableStateOf("") }
    var maxGoalText by remember { mutableStateOf("") }

    // State for category selection dropdown
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    // Helper to get month as Int from user input string
    val monthInt = remember(monthText) {
        try {
            Month.valueOf(monthText.uppercase()).value
        } catch (e: Exception) {
            monthText.toIntOrNull() ?: now.monthValue
        }
    }
    val yearInt = yearText.toIntOrNull() ?: now.year

    // Load goals from database whenever month, year, or user changes
    LaunchedEffect(monthInt, yearInt, userId) {
        if (userId !== null) {
            budgetVm.loadGoals(userId, monthInt, yearInt)
        }
    }

    // Automatically update text fields when a different category is selected
    // or when the underlying data for the current selection changes.
    LaunchedEffect(monthlyGoal, categoryGoals, selectedCategoryId) {
        val currentGoal = if (selectedCategoryId == null) {
            monthlyGoal
        } else {
            categoryGoals.find { it.categoryId == selectedCategoryId }
        }

        if (currentGoal != null) {
            minGoalText = currentGoal.minGoal.toString()
            maxGoalText = currentGoal.maxGoal.toString()
        } else {
            minGoalText = ""
            maxGoalText = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Budgeting Goals", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(24.dp))

        // Category Selector Dropdown
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            val selectedCategoryName = if (selectedCategoryId == null) {
                "Overall Monthly Goal"
            } else {
                categories.find { it.categoryId == selectedCategoryId }?.name ?: "Select Category"
            }

            OutlinedTextField(
                value = selectedCategoryName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Target",
                    color = MaterialTheme.colorScheme.onSurface)
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                shape = RoundedCornerShape(20.dp),
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                    focusedContainerColor = Color(0xFFFFF4EA),
                    unfocusedContainerColor = Color(0xFFFFF4EA),
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                modifier = Modifier
                    .menuAnchor(
                        type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                        enabled = true
                    )
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Overall Monthly Goal") },
                    onClick = {
                        selectedCategoryId = null
                        expanded = false
                    }
                )
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = {
                            selectedCategoryId = category.categoryId
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Display current goal information for the selected category
        val displayGoal = if (selectedCategoryId == null) monthlyGoal else categoryGoals.find { it.categoryId == selectedCategoryId }
        val targetName = if (selectedCategoryId == null) "Overall" else categories.find { it.categoryId == selectedCategoryId }?.name ?: ""

        if (displayGoal != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Goal for $targetName ($monthText $yearText)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Current Minimum: R${String.format(Locale.ENGLISH, "%.2f", displayGoal.minGoal)}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Current Maximum: R${String.format(Locale.ENGLISH, "%.2f", displayGoal.maxGoal)}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            Text("No goals set for $targetName in $monthText $yearText", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(32.dp))

        Text("Update $targetName Goal", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(16.dp))

        // Input fields for updating goals
        OutlinedTextField(
            value = monthText,
            onValueChange = { monthText = it },
            placeholder = { Text("Month (e.g., January or 1)", color = MaterialTheme.colorScheme.onSurface)},
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text
            ),
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFFFF4EA),
                unfocusedContainerColor = Color(0xFFFFF4EA),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )


        Spacer(Modifier.height(15.dp))

        OutlinedTextField(
            value = yearText,
            onValueChange = { yearText = it },
            placeholder = { Text("Year") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFFFF4EA),
                unfocusedContainerColor = Color(0xFFFFF4EA),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )


        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = minGoalText,
            onValueChange = { minGoalText = it },
            label = { Text("Minimum Monthly Goal", color = MaterialTheme.colorScheme.onSurface) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFFFF4EA),
                unfocusedContainerColor = Color(0xFFFFF4EA),

                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,

                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color.DarkGray,

                cursorColor = Color.Black,

                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Gray
            )
        )

        Spacer(Modifier.height(8.dp))


        OutlinedTextField(
            value = maxGoalText,
            onValueChange = { maxGoalText = it },
            label = { Text("Maximum Monthly Goal",  color = MaterialTheme.colorScheme.onSurface) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFFFF4EA),
                unfocusedContainerColor = Color(0xFFFFF4EA),

                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,

                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color.DarkGray,

                cursorColor = Color.Black,

                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Gray
            )
        )

        Spacer(Modifier.height(16.dp))

        // Display operation status (Error or Success)
        if (uiState is BudgetUiState.Error) {
            Text(
                text = (uiState as BudgetUiState.Error).message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        } else if (uiState is BudgetUiState.Success) {
            Text(
                text = "Goals saved successfully!",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            enabled = !budgetVm.isSaving,
            onClick = {
                val categoryId = selectedCategoryId

                if (categoryId == null) {

                    budgetVm.saveMonthlyGoal(
                        userId,
                        monthInt,
                        yearInt,
                        minGoalText,
                        maxGoalText
                    )

                } else {

                    budgetVm.saveCategoryGoal(
                        userId,
                        categoryId,
                        monthInt,
                        yearInt,
                        minGoalText,
                        maxGoalText
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {

            if (budgetVm.isSaving) {

                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    "Save Goal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }
        // History Lists with Delete icons
        if (allMonthlyGoals.isNotEmpty()) {
            Text("Monthly Goal History", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 32.dp, bottom = 16.dp))
            allMonthlyGoals.forEach { goal ->
                val mName = Month.of(goal.month).getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                HistoryItem(
                    title = "$mName ${goal.year}",
                    subtitle = "R${String.format(Locale.ENGLISH, "%.2f", goal.minGoal)} - R${String.format(Locale.ENGLISH, "%.2f", goal.maxGoal)}",
                    onDelete = { budgetVm.deleteGoal(goal.goalId, userId, monthInt, yearInt) }
                )
            }
        }

        if (categoryGoals.isNotEmpty()) {
            Text("Category Goals for $monthText", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 32.dp, bottom = 16.dp))
            categoryGoals.forEach { goal ->
                val cName = categories.find { it.categoryId == goal.categoryId }?.name ?: "Unknown"
                HistoryItem(
                    title = cName,
                    subtitle = "R${String.format(Locale.ENGLISH, "%.2f", goal.minGoal)} - R${String.format(Locale.ENGLISH, "%.2f", goal.maxGoal)}",
                    onDelete = { budgetVm.deleteGoal(goal.goalId, userId, monthInt, yearInt) }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text("Done", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
fun HistoryItem(title: String, subtitle: String, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete,
            "Delete") }
    }
}
