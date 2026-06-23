package com.fantastic5.catnip.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fantastic5.catnip.ui.components.MiniProgressBar
import com.fantastic5.catnip.ui.theme.AccentTeal
import com.fantastic5.catnip.ui.theme.AppBackground
import com.fantastic5.catnip.ui.theme.CardColor
import com.fantastic5.catnip.ui.theme.DangerRed
import com.fantastic5.catnip.ui.theme.SuccessGreen
import com.fantastic5.catnip.ui.viewModel.BudgetViewModel
import com.fantastic5.catnip.ui.viewModel.EntriesViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The main dashboard screen of the application.
 * Displays total monthly funds, navigation buttons, and a progress bar showing
 * spending status relative to the user's minimum and maximum goals.
 */
@Composable
fun HomeScreen(
    userId: String?,
    budgetVm: BudgetViewModel,
    entriesVm: EntriesViewModel,
    onOpenProfile: () -> Unit,
    onOpenCategory: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenAddEntry: () -> Unit,
    onOpenBudget: () -> Unit,
    onOpenExpenses: () -> Unit
) {
    // Current date for filtering monthly data
    val now = LocalDate.now()
    val month = now.monthValue
    val year = now.year

    // Trigger data loading when the screen is launched or the userId changes
    LaunchedEffect(userId) {
        if (userId != null) {
            // Load budget goals for the current month
            budgetVm.loadGoals(userId, month, year)
            // Set userId for entries view model to start observing expenses
            entriesVm.setUserId(userId)
        }
    }

    // Collect states from ViewModels
    val monthlyGoal by budgetVm.monthlyGoal.collectAsStateWithLifecycle()
    val expenses by entriesVm.expenses.collectAsStateWithLifecycle()

    /**
     * Calculate the total spending for the current month.
     * Re-calculates whenever the list of expenses changes.
     */
    val totalSpending = remember(expenses) {
        expenses.filter { expense ->
            try {
                // Parse the expense date and check if it matches the current month and year
                val date = LocalDate.parse(expense.startDate, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                date.monthValue == month && date.year == year
            } catch (e: Exception) {
                false
            }
        }.sumOf { it.amount }
    }

    // Extract min and max goals from the monthly goal entity
    val minGoal = monthlyGoal?.minGoal ?: 0.0
    val maxGoal = monthlyGoal?.maxGoal ?: 0.0

    /**
     * Calculate progress percentage for the progress bar.
     * Progress is based on total spending vs the maximum goal.
     */
    val progress = if (maxGoal > 0) (totalSpending / maxGoal).toFloat() else 0f
    
    /**
     * Determine the status message and color based on spending relative to goals.
     */
    val statusText = when {
        maxGoal == 0.0 -> "Set your monthly budget goal!"
        totalSpending > maxGoal -> "You've exceeded your maximum goal!"
        totalSpending < minGoal -> "You're well below your minimum goal. Keep it up!"
        else -> "You're staying within your goal range. Good job!"
    }

    val statusColor = when {
        maxGoal == 0.0 -> MaterialTheme.colorScheme.onSurfaceVariant
        totalSpending > maxGoal -> Color(0xFFE53935) // Red
        totalSpending < minGoal -> Color(0xFF43A047) // Green
        else -> Color(0xFF1E88E5) // Blue
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // --- Top Right Corner: Monthly Funds Display ---
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "Monthly Funds",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "R${String.format(Locale.ENGLISH, "%.2f", maxGoal)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // --- Main Content Column ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Welcome Back!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            // --- Spending Progress Section ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Spending Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Custom progress bar component
                    MiniProgressBar(progress = progress)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Spending vs Goal numbers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Spent: R${String.format(Locale.ENGLISH, "%.2f", totalSpending)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Goal: R${String.format(Locale.ENGLISH, "%.2f", maxGoal)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Dynamic status message
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                    
                    // Display target range if goals are set
                    if (minGoal > 0) {
                        Text(
                            text = "Target range: R${String.format(Locale.ENGLISH, "%.2f", minGoal)} - R${String.format(Locale.ENGLISH, "%.2f", maxGoal)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // --- Navigation Buttons Grid ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Quick Access",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 4.dp)
                )
                
                // Categories and Expenses buttons in a row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeNavButton(
                        text = "Categories",
                        icon = Icons.Default.Menu,
                        onClick = onOpenCategory,
                        modifier = Modifier.weight(1f)
                    )
                    HomeNavButton(
                        text = "Expenses",
                        icon = Icons.Default.List,
                        onClick = onOpenExpenses,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Monthly Budget button (Full width)
                HomeNavButton(
                    text = "Monthly Budget",
                    icon = Icons.Default.DateRange,
                    onClick = onOpenBudget,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // --- Bottom Action: Add New Expense Button ---
            Button(
                onClick = onOpenAddEntry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add New Expense", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Reusable navigation button for the Home Screen.
 */
@Composable
fun HomeNavButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}
