package com.fantastic5.catnip.ui.viewModel

// added
import android.R
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.data.model.Expense
import com.fantastic5.catnip.remote.firestore.FirebaseCategoryRepository
import com.fantastic5.catnip.remote.firestore.FirebaseExpenseRepository
import com.fantastic5.catnip.remote.supabase.SupabaseImageRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EntriesViewModel(
    private val repository: FirebaseExpenseRepository,
    private val imageRepository: SupabaseImageRepository,
    private val categoryRepository: FirebaseCategoryRepository
) : ViewModel()
{
    private val _userId = MutableStateFlow<String?>(null)

    private val _categories = kotlinx.coroutines.flow.MutableStateFlow<List<Category>>(emptyList())
    val categories = _categories.asStateFlow()

    fun loadCategories(userId: String?) {
        if (userId.isNullOrBlank()) return

        viewModelScope.launch {
            categoryRepository.getCategories(userId).collect { categoryList ->
                _categories.value = categoryList
            }
        }
    }
    var startSearchDate = mutableStateOf("")
        private set
    var endSearchDate = mutableStateOf("")
        private set

    fun updateDateRange(
        startDate: String,
        endDate: String
    ){
        startSearchDate.value = startDate
        endSearchDate.value = endDate
    }

    fun clearDateRange(){
        startSearchDate.value =""
        endSearchDate.value =""
    }

//    fun updateSearchDate(input: String) {
//        searchDate.value = input
//    }

    fun setUserId(userId: String?) {
        _userId.value = userId
    }

    // added to allow editing of expense by user
    fun updateExpense(expense: Expense){
        viewModelScope.launch{
            repository.updateExpense(
                userId = expense.userId,
                expense = expense
            )
        }
    }

    // add for delete expenses
    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                // delete image first if it exists
                expense.imageUri
                    ?.takeIf { it.isNotBlank() }
                    ?.let { imageRepository.deleteExpenseImage(it) }

            } catch (e: Exception) {
                Log.e("EntriesViewModel", "Failed to delete image", e)
            }

            // always delete firestore document
            repository.deleteExpense(
                userId = expense.userId,
                expenseId = expense.expenseId
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val expenses: StateFlow<List<Expense>> = _userId
        .filter { !it.isNullOrBlank() }
        .flatMapLatest { userId ->
            repository.getExpenses(userId!!)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
}