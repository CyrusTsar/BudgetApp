package com.fantastic5.catnip.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.fantastic5.catnip.ui.viewModel.AddEntryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryScreen(
    userId: String?,
    addEntryVm: AddEntryViewModel,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {

    // image upload

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            addEntryVm.updateImage(it.toString())
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var isStartDatePicker by remember { mutableStateOf(true) }
    val categories by addEntryVm.categories.collectAsState(initial = emptyList())

    LaunchedEffect(userId) {
        addEntryVm.loadCategories(userId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Add Expense Entry", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(24.dp))
// expense name
        OutlinedTextField(
            value = addEntryVm.name,
            onValueChange = { addEntryVm.updateName(it) },
            label = { Text("Expense") },
            placeholder = { Text("Expense Name") },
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

        Spacer(modifier = Modifier.height(12.dp))
// expense amount
        OutlinedTextField(
            value = addEntryVm.amount,
            onValueChange = { addEntryVm.updateAmount(it) },
            label = { Text("R") },
            placeholder = { Text("Amount") },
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

        Spacer(modifier = Modifier.height(20.dp))

        // date selection
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    isStartDatePicker = true
                    showDatePicker = true
                }
        ) {
            TextField(
                value = addEntryVm.startDate,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("📅 Select Start Date") }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    isStartDatePicker = false
                    showDatePicker = true
                }
        ) {
            TextField(
                value = addEntryVm.endDate,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("📅 Select End Date") }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // selecting category from previously created category

        Text("Select Category")

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->

                FilterChip(
                    selected = addEntryVm.selectedCategory?.categoryId == category.categoryId,
                    onClick = {
                        addEntryVm.updateCategory(category)
                    },
                    label = {
                        Text(category.name)
                    },
                    //leadingIcon = if (addEntryVm.selectedCategory == category) {
                    leadingIcon = if (addEntryVm.selectedCategory?.categoryId == category.categoryId) {
                        {
                            Icon(
                                imageVector = Icons.Filled.Done,
                                contentDescription = " 1 Selected",
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        }
                    } else null
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // image upload
        Button(
            onClick = { imagePicker.launch("image/*") }
        ) {
            Text("Upload Image")
        }

        Spacer(modifier = Modifier.height(12.dp))

// Show selected image + remove button
        addEntryVm.imageUri?.let { uri ->

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopEnd
            ) {

                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Selected Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                IconButton(
                    onClick = {
                        addEntryVm.imageUri = null
                    },
                    modifier = Modifier
                        .padding(6.dp)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove Image",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))

        addEntryVm.errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // save button and validation messages
        Button(
            enabled = !addEntryVm.isSaving,
            onClick = {
                when {
                    userId.isNullOrBlank() -> {
                        addEntryVm.setError("User not found. Please log in again.")
                    }

                    addEntryVm.name.isBlank() -> {
                        addEntryVm.setError("Please enter an expense name.")
                    }

                    addEntryVm.amount.toDoubleOrNull() == null -> {
                        addEntryVm.setError("Please enter a valid amount.")
                    }

                    addEntryVm.startDate.isBlank() -> {
                        addEntryVm.setError("Please select a start date.")
                    }

                    addEntryVm.endDate.isBlank() -> {
                        addEntryVm.setError("Please select an end date.")
                    }

                    addEntryVm.selectedCategory == null -> {
                        addEntryVm.setError("Please select a category.")
                    }

                    else -> {
                        addEntryVm.saveExpense(
                            userId = userId,
                            onSuccess = onContinue
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {

            if (addEntryVm.isSaving) {

                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )

            } else {

                Text("Add Expense",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp)
            }
        }
// added for image
        addEntryVm.imageUri?.let { uri ->
            Text(text = "Image selected")
        }
    }
    // calendar selection
    if (showDatePicker) {
        DatePickerModal(
            onDateSelected = { millis ->
                millis?.let {
                    val date = convertMillisToDate(it)

                    if (isStartDatePicker) {
                        addEntryVm.updateStartDate(date)
                    } else {
                        addEntryVm.updateEndDate(date)
                    }
                }
            },
            onDismiss = { showDatePicker = false }
        )
    }

}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}
@Composable
fun DatePickerModal(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}