package com.fantastic5.catnip.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fantastic5.catnip.R
import com.fantastic5.catnip.data.model.Expense
import com.fantastic5.catnip.ui.viewModel.EntriesViewModel
// added for delete
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.Icons
import androidx.compose.material3.CircularProgressIndicator
import coil.compose.SubcomposeAsyncImage
// added imports
import androidx.compose.material3.DateRangePicker
import java.text.SimpleDateFormat
import androidx.compose.material3.rememberDateRangePickerState
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.text.input.KeyboardType
import com.fantastic5.catnip.data.model.Category


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntriesScreen(
    userId: String?,
    entriesVm: EntriesViewModel,
    onContinue: () -> Unit,
    onOpenAddEntry: () -> Unit
) {

    var selectedExpense by remember {mutableStateOf<Expense?>(null)}
    var showDateRangePicker by remember { mutableStateOf(false) }
    var expenseDelete by remember { mutableStateOf<Expense?>(null) }

    LaunchedEffect(userId) {
        if (!userId.isNullOrBlank()) {
            entriesVm.setUserId(userId)
            entriesVm.loadCategories(userId)
        }
    }

    val expenses by entriesVm.expenses.collectAsStateWithLifecycle()
    val categories by entriesVm.categories.collectAsStateWithLifecycle()
    val startSearchDate = entriesVm.startSearchDate.value
    val endSearchDate = entriesVm.endSearchDate.value

    val formatDate = SimpleDateFormat("dd/MM/yyyy", LocalLocale.current.platformLocale)
// filter expenses
    val filteredExpenses =
        if (startSearchDate.isBlank() || endSearchDate.isBlank()) {
            expenses
        } else {
            val filterStart = formatDate.parse(startSearchDate)
            val filterEnd = formatDate.parse(endSearchDate)

            expenses.filter { expenses ->
                val expenseStart = formatDate.parse(expenses.startDate)

                val expenseEnd = formatDate.parse(expenses.endDate)
                expenseStart != null && expenseEnd != null &&
                        filterStart != null && filterEnd != null &&
                        expenseStart <= filterEnd && expenseEnd >= filterStart
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Expense Entries", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(24.dp))

//        Spacer(modifier = Modifier.height(12.dp))

        //Entry button goes before search
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onOpenAddEntry,
                modifier = Modifier
                    .width(180.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xfffff4ea),
                    contentColor = Color.Black
                )
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.addentry),
                    contentDescription = "Add Entry",
                    modifier = Modifier.size(50.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Add Entry")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDateRangePicker = true }
        ) {
            TextField(
                value = if (startSearchDate.isBlank()) {
                    ""
                } else {
                    "$startSearchDate - $endSearchDate"
                },
                onValueChange = {},
                readOnly = true,
                enabled = false,
                placeholder = {
                    Text(
                        "🔍 Select date range to filter",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        // clear filter button
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                entriesVm.clearDateRange()
            }
        ) {
            Text("Clear Filter")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // display expenses

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (expenses.isEmpty()) {
                item { // if no expenses created
                    Text("No expenses yet")
                }
            } else {
                items(filteredExpenses) { expense ->
                    ExpenseCard(
                        expense = expense,
                        onEdit = {
                            selectedExpense = expense
                        },
                        onDelete = {
                            expenseDelete = expense
                        },
                    )
                }
            }

        }

        selectedExpense?.let { expense ->
            EditExpenses(
                expense = expense,
                categories = categories,
                onDismiss = { selectedExpense = null },
                onSave = { updated ->
                    entriesVm.updateExpense(updated)
                    selectedExpense = null
                }
            )
        }
// validation for deletion of an expense by the user
        expenseDelete?.let { expense ->
            AlertDialog(
                onDismissRequest = { expenseDelete = null },
                title = { Text("Delete Selected Expense?") },
                text = {
                    Text("Are you sure you want to delete '${expense.name}'?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            entriesVm.deleteExpense(expense)
                            expenseDelete = null
                        }
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            expenseDelete = null
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
        Spacer(modifier = Modifier.height(12.dp))


    if (showDateRangePicker) {
        DateRangePickerModal(
            onDateRangeSelected = { range ->
                val startMillis = range.first
                val endMillis = range.second

                if (
                    startMillis != null &&
                    endMillis != null
                ) {
                    entriesVm.updateDateRange(
                        convertMillisToDate(startMillis),
                        convertMillisToDate(endMillis)
                    )
                }
            },
            onDismiss = {
                showDateRangePicker = false
            }
        )
    }

}
// display card for expenses
@Composable
fun ExpenseCard(expense: Expense,
                onDelete: () -> Unit,
                onEdit: () -> Unit)
{
    var showImage by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = expense.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("R ${expense.amount}")
            Text("Category: ${expense.category}")
            Text("From: ${expense.startDate}")
            Text("To: ${expense.endDate}")

            expense.imageUri?.let {
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { showImage = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Receipt")
                }
            }
            // delete button
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {

                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onEdit() }
                )

                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onDelete() }
                )
            }
        }
    }

    if (showImage && expense.imageUri != null) {

        AlertDialog(
            onDismissRequest = { showImage = false },

            confirmButton = {
                TextButton(
                    onClick = { showImage = false }
                ) {
                    Text("Close")
                }
            },

            text = {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {

                    SubcomposeAsyncImage(
                        model = expense.imageUri,
                        contentDescription = "Expense Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentScale = ContentScale.Crop,

                        loading = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        },

                        error = {
                            Text("Could not load receipt image")
                        }
                    )
                }
            }
        )
    }
}
// CODE ATTRIBUTION //

//Title: Button
//Author: Android Developers
//Date: 19 May 2026
//Version: 1
//Available: <https://developer.android.com/develop/ui/compose/components/button>

//Title: State and Jetpack Compose
//Author: Android Developers
//Date: 19 May 2026
//Version: 1
//Available: <https://developer.android.com/develop/ui/compose/state>

//Title: Chip
//Author: Android Developers
//Date: 19 May 2026
//Version: 1
//Available: <https://developer.android.com/develop/ui/compose/components/chip>

//Title: Full Guide: How to Form Validation With Jetpack Compose
//Author: Meet
//Date: 1 October 2024
//Version: Compose 2.8.6
//Available: <https://proandroiddev.com/full-guide-how-to-form-validation-with-jetpack-compose-01e0464ae884>

//Title: Full Guide: How to Form Validation With Jetpack Compose
//Author: Brandon Wever
//Date: 13 September 2021
//Version: 1
//Available: <https://medium.datadriveninvestor.com/basic-form-validation-in-android-with-jetpack-compose-55cb0b2ed7c0>

//Title: Validate input as the user types
//Author: Android Developers
//Date: 19 May 2026
//Version: API level 21
//Available: <https://developer.android.com/develop/ui/compose/quick-guides/content/validate-input>

//Title: Date pickers
//Author: Android Developers
//Date: 19 May 2026
//Version: 1
//Available: <https://developer.android.com/develop/ui/compose/components/datepickers>

// END OF CODE ATTRIBUTION//


// allow editing of expenses created
@Composable
fun EditExpenses(
    expense: Expense,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
){
    var name by remember { mutableStateOf(expense.name)}
    var amount by remember {mutableStateOf(expense.amount.toString())}
    var startDate by remember { mutableStateOf(expense.startDate) }
    var endDate by remember { mutableStateOf(expense.endDate) }
    var category by remember { mutableStateOf(expense.category) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {Text("Edit Expenses")},
        text = {
            Column{
                TextField(
                    value = name,
                    onValueChange = {name = it},
                    label = {Text("Name")}
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextField(
                    value = amount,
                    onValueChange = {amount = it},
                    label = {Text("Amount")},
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Start Date: $startDate")
                Button(onClick = { showStartDatePicker = true }) {
                    Text("Select Start Date")
                }
                Spacer(modifier = Modifier.height(12.dp))

                Text("End Date: $endDate")
                Button(onClick = { showEndDatePicker = true }) {
                    Text("Select End Date")
                }
                if( dateError.isNotEmpty())
                {
                    Text(
                        text = dateError,
                        color = Color.Red
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Select a category")
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp))
                {
                    items(categories) { existingCategory ->
                    FilterChip(
                            selected = category == existingCategory.name,
                            onClick ={
                                category = existingCategory.name
                            },
                            label = {
                                Text(existingCategory.name)
                            },
                        leadingIcon = if (category == existingCategory.name) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Done,
                                    contentDescription = "Selected",
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        } else null
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        },

        confirmButton = {
            val formatDates = SimpleDateFormat(
                "dd/MM/yyyy",
                LocalLocale.current.platformLocale
            )
            val start = formatDates.parse(startDate)
            val end = formatDates.parse(endDate)

            Button(
                enabled = dateError.isEmpty(),
                onClick = {
                if( start != null && end != null && end.before(start)) {
                    dateError = "Selected end date cannot be before the Start Date"
                return@Button
                }
                dateError=""

                val update = expense.copy(
                    name=name,
                    amount = amount.toDoubleOrNull() ?: expense.amount,
                    startDate = startDate,
                    endDate = endDate,
                    category = category
                )
                onSave(update)
            }){
                Text("Save Expense Changes")
            }
        },
        dismissButton ={
            TextButton(onClick = onDismiss){
                Text("Cancel")
            }
        }
    )
    if (showStartDatePicker) {
        DatePickerModal(
            onDateSelected = { millis ->
                millis?.let {
                    startDate = convertMillisToDate(it)
                }
            },
            onDismiss = { showStartDatePicker = false }
        )
    }
    if (showEndDatePicker) {
        DatePickerModal(
            onDateSelected = { millis ->
                millis?.let {
                    endDate = convertMillisToDate(it)

                    val formatDates = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    val start = formatDates.parse(startDate)
                    val end = formatDates.parse(endDate)

                    if( start != null && end != null && end.before(start)) {
                        dateError = "Selected end date cannot be before the Start Date"
                    }
                    dateError=""
                }
            },
            onDismiss = { showEndDatePicker = false }
        )
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
   fun DateRangePickerModal(
    onDateRangeSelected: (Pair<Long?, Long?>) -> Unit,
    onDismiss: () -> Unit
) {
       val dateRangePickerState = rememberDateRangePickerState()
       DatePickerDialog(
           onDismissRequest = onDismiss,
           confirmButton = {
               TextButton(
                   onClick = {
                       onDateRangeSelected(
                           Pair(
                               dateRangePickerState.selectedStartDateMillis,
                               dateRangePickerState.selectedEndDateMillis
                           )
                       )
                       onDismiss()
                   }
               ) {
                   Text("OK")
               }
           },
           dismissButton = {
               TextButton(onClick = onDismiss) {
                   Text("Cancel")
               }
           }
       ) {
           DateRangePicker(
               state = dateRangePickerState,

               title = {
                   Text("Select date range")
               },
               showModeToggle = false,

               modifier = Modifier
                   .fillMaxWidth()
                   .height(500.dp)
                   .padding(16.dp)
           )
       }
   }
