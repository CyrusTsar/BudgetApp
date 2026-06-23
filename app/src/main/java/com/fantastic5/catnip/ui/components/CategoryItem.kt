package com.fantastic5.catnip.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.data.model.Expense
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.filled.Edit
@Composable
fun CategoryItem(
    category: Category,
    onDelete: () -> Unit,
    expenses: List<Expense>,
    showExpenses: Boolean,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = category.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = category.amount.toString(),
                    style = MaterialTheme.typography.bodyLarge
                )

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit category"
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete category"
                    )
                }

            }
// show expenses created for a specific category
            if (showExpenses) {
                Spacer(modifier = Modifier.width(8.dp))
                if (expenses.isNotEmpty()) {
                    expenses.forEach { expense ->
                        Text(
                            text = "* ${expense.name} - R${expense.amount}",
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                } else {
                    Text( // validation if no expenses were created
                        text = "No expenses listed for this category.",
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

    }
}
