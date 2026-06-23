package com.fantastic5.catnip.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fantastic5.catnip.R
import com.fantastic5.catnip.ui.components.CategoryItem
import com.fantastic5.catnip.ui.viewModel.AddCategoryViewModel
import com.fantastic5.catnip.ui.viewModel.CategoryViewModel
// added
import com.fantastic5.catnip.ui.viewModel.EntriesViewModel
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.text.font.FontWeight
import com.fantastic5.catnip.data.model.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    categoryViewModel: CategoryViewModel,
    addCategoryViewModel: AddCategoryViewModel,
    userId: String?,
    onBack: () -> Unit,
    entriesViewModel: EntriesViewModel
) {
    var showAddDialog by remember { mutableStateOf(false) }

    val categories by categoryViewModel.categories.collectAsStateWithLifecycle()
// added
    val expenses by entriesViewModel.expenses.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    var categoryDelete by remember { mutableStateOf<Category?>(null) }
    LaunchedEffect(userId) {
        userId?.let {
            categoryViewModel.loadCategories(it)
            // added
            entriesViewModel.setUserId(it)
        }
    }

    val searchText = categoryViewModel.searchText.value

    val filteredCategories = if (searchText.isBlank()) {
        categories
    } else {
        categories.filter {
            it.name.contains(searchText, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Categories", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(24.dp))

        Spacer(modifier = Modifier.height(12.dp))

        // Category button goes before search
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { showAddDialog = true },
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
                    contentDescription = "Add Category",
                    modifier = Modifier.size(50.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Add Category")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            TextField(
                value = searchText,
                onValueChange = {
                    categoryViewModel.updateSearchText(it)
                },
                placeholder = {
                    Text(
                        "Search",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.weight(1f),

            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (categories.isEmpty()) {
            Text( // validation if specific category does not exist
                text = "No categories added yet.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) { // changed
                items(filteredCategories) { category ->
                    val categoryExpenses = expenses.filter {
                        it.categoryId == category.categoryId
                    }
                    CategoryItem(
                        category = category,
                        expenses = categoryExpenses,
                        showExpenses = searchText.isNotBlank(),
                        onEdit = {
                            selectedCategory = category
                        },
                        onDelete = {
                            categoryDelete = category
                        }

                    )
                }
            }
        }
    }


    if (showAddDialog) {
        AddCategoryDialog(
            userId = userId,
            viewModel = addCategoryViewModel,
            onDismiss = { showAddDialog = false }
        )
    }

    selectedCategory?.let {
        EditCategory(
            category = it,
            onDismiss = { selectedCategory = null },
            onSave = { updated ->
                categoryViewModel.updateCategory(updated)
                selectedCategory = null
            }
        )
    }
// deletion of category validation message
    categoryDelete?.let { category ->
        AlertDialog(
            onDismissRequest = { categoryDelete = null },
            title = { Text("Delete Selected Category?") },
            text = {
                Text("Are you sure you want to delete '${category.name}'?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        categoryViewModel.deleteCategory(category)
                        categoryDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        categoryDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// allows user to edit an existing category
@Composable
fun EditCategory(
category: Category,
onDismiss:() -> Unit,
onSave: (Category) -> Unit
){
    var name by remember { mutableStateOf(category.name) }
    var amount by remember { mutableStateOf(category.amount.toString()) }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Category") },
        text = {
            Column {
                TextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = ""
                    },
                    label = { Text("Category Name:") }
                )
                Spacer(modifier = Modifier.height(12.dp))
                TextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                        error = ""
                    },
                    label = { Text("Category Amount:") }
                )
                if (error.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        color = Color.Red
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val Amount = amount.toDoubleOrNull()

                if (name.isBlank()) {
                    error = "Category name cannot be empty."
                    return@Button
                }
                if (Amount == null || Amount <= 0) {
                    error = "The amount must be greater than 0."
                    return@Button
                }
                val updatedCategory = category.copy(
                    name = name.trim(),
                    amount = Amount
                )

                onSave(updatedCategory)

            }) {
                Text("Save Changes")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
