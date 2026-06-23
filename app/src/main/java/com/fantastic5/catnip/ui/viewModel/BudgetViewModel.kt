package com.fantastic5.catnip.ui.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.data.model.QuestEventType
import com.fantastic5.catnip.data.model.SpendingGoalEntity
import com.fantastic5.catnip.remote.firestore.FirebaseGoalRepository
import com.fantastic5.catnip.remote.firestore.FirebaseQuestProgressService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI State for the Budget Screen to track operation status.
 */
sealed class BudgetUiState {
    data object Idle : BudgetUiState()
    data object Success : BudgetUiState()
    data class Error(val message: String) : BudgetUiState()
}

const val OVERALL_CATEGORY_ID = "OVERALL"
/**
 * ViewModel for managing budget goals and categories.
 * Handles the logic for loading and saving goals, validating input, and maintaining UI state.
 */
class BudgetViewModel(
    private val repository: FirebaseGoalRepository,
    private val questProgressService: FirebaseQuestProgressService
) : ViewModel() {

    var isSaving by mutableStateOf(false)
        private set

    // Current overall monthly goal for the selected month/year
    private val _monthlyGoal = MutableStateFlow<SpendingGoalEntity?>(null)
    val monthlyGoal: StateFlow<SpendingGoalEntity?> = _monthlyGoal.asStateFlow()

    // List of category-specific goals for the selected month/year
    private val _categoryGoals = MutableStateFlow<List<SpendingGoalEntity>>(emptyList())
    val categoryGoals: StateFlow<List<SpendingGoalEntity>> = _categoryGoals.asStateFlow()

    // History of all overall monthly goals
    private val _allMonthlyGoals = MutableStateFlow<List<SpendingGoalEntity>>(emptyList())
    val allMonthlyGoals: StateFlow<List<SpendingGoalEntity>> = _allMonthlyGoals.asStateFlow()

    // List of available categories for the user
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    // Status of current UI operations (e.g., saving)
    private val _uiState = MutableStateFlow<BudgetUiState>(BudgetUiState.Idle)
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()


    /**
     * Loads all budget-related data for a specific user and date.
     */
    fun loadGoals(userId: String?, month: Int, year: Int) {
        if (userId == null) return
        viewModelScope.launch {
            _monthlyGoal.value = repository.getMonthlyGoal(userId, month, year)
            _categoryGoals.value = repository.getCategoryGoals(userId, month, year)
            _allMonthlyGoals.value = repository.getAllMonthlyGoals(userId)
            _categories.value = repository.getCategories(userId)
        }
    }

    /**
     * Fetches a goal for a specific category as a StateFlow.
     */
    fun getGoalForCategory(
        userId: String,
        categoryId: String,
        month: Int,
        year: Int
    ): StateFlow<SpendingGoalEntity?> {
        val flow = MutableStateFlow<SpendingGoalEntity?>(null)

        if (userId.isNotBlank()) {
            viewModelScope.launch {
                flow.value = repository.getGoalForCategory(
                    userId,
                    categoryId,
                    month,
                    year
                )
            }
        }

        return flow.asStateFlow()
    }


    /**
     * Saves an overall monthly goal (categoryId = 0).
     */
    fun saveMonthlyGoal(
        userId: String?,
        month: Int,
        year: Int,
        minGoal: String,
        maxGoal: String
    ) {
        saveGoal(userId, OVERALL_CATEGORY_ID, month, year, minGoal, maxGoal)
    }

    fun saveCategoryGoal(
        userId: String?,
        categoryId: String,
        month: Int,
        year: Int,
        minGoal: String,
        maxGoal: String
    ) {
        if (categoryId.isBlank()) {
            _uiState.value = BudgetUiState.Error("Invalid category")
            return
        }

        saveGoal(userId, categoryId, month, year, minGoal, maxGoal)
    }

    /**
     * Internal helper to validate and save goals.
     */
    private fun saveGoal(
        userId: String?,
        categoryId: String,
        month: Int,
        year: Int,
        minGoal: String,
        maxGoal: String
    ) {
        if (userId.isNullOrBlank()) {
            _uiState.value = BudgetUiState.Error("Please log in to save goals")
            return
        }

        val min = minGoal.toDoubleOrNull()
        val max = maxGoal.toDoubleOrNull()

        if (min == null || max == null) {
            _uiState.value = BudgetUiState.Error("Invalid numbers")
            return
        }

        if (min > max) {
            _uiState.value = BudgetUiState.Error("Min cannot be greater than max")
            return
        }

        viewModelScope.launch {
            viewModelScope.launch {

                try {

                    isSaving = true

                    val existing = repository.getGoalForCategory(
                        userId = userId,
                        categoryId = categoryId,
                        month = month,
                        year = year
                    )

                    val goal = existing?.copy(
                        minGoal = min,
                        maxGoal = max
                    ) ?: SpendingGoalEntity(
                        userId = userId,
                        categoryId = categoryId,
                        month = month,
                        year = year,
                        minGoal = min,
                        maxGoal = max
                    )

                    repository.saveGoal(goal)

                    questProgressService.trackEvent(
                        userId = userId,
                        eventType = QuestEventType.SET_BUDGET
                    )

                    loadGoals(userId, month, year)

                    _uiState.value = BudgetUiState.Success

                } catch (e: Exception) {

                    _uiState.value =
                        BudgetUiState.Error(
                            e.message ?: "Save failed"
                        )

                } finally {

                    isSaving = false
                }
            }
        }
    }

    /**
     * Deletes a specific budget goal.
     */
    fun deleteGoal(goalId: String, userId: String?, month: Int, year: Int) {
        if (userId == null) return
        viewModelScope.launch {
            try {
                repository.deleteGoal(goalId, userId)
                loadGoals(userId, month, year)
                _uiState.value = BudgetUiState.Success
            } catch (e: Exception) {
                _uiState.value = BudgetUiState.Error(e.message ?: "Delete failed")
            }
        }
    }

    /**
     * Resets the UI operation state to Idle.
     */
    fun resetUiState() {
        _uiState.value = BudgetUiState.Idle
    }
}
