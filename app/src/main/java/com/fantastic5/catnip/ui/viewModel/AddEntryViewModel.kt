package com.fantastic5.catnip.ui.viewModel


import android.util.Log
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.data.model.Expense
import com.fantastic5.catnip.data.model.QuestEventType
import com.fantastic5.catnip.remote.firestore.FirebaseCategoryRepository
import com.fantastic5.catnip.remote.firestore.FirebaseExpenseRepository
import com.fantastic5.catnip.remote.firestore.FirebaseQuestProgressService
import com.fantastic5.catnip.remote.supabase.SupabaseImageRepository
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddEntryViewModel(
    private val expenseRepository: FirebaseExpenseRepository,
    private val categoryRepository: FirebaseCategoryRepository,
    private val imageRepository: SupabaseImageRepository,
    private val questProgressService: FirebaseQuestProgressService
) : ViewModel() {

    var name by mutableStateOf("")
        private set

    var amount by mutableStateOf("")
        private set

    var startDate by mutableStateOf("")
        private set

    var endDate by mutableStateOf("")
        private set

    var imageUri by mutableStateOf<String?>(null)
        internal set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var selectedCategory by mutableStateOf<Category?>(null)
        private set

    var isSaving by mutableStateOf(false)
        private set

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

    fun setError(message: String) {
        errorMessage = message
    }

    val nameHasErrors by derivedStateOf {
        name.isNotEmpty() && name.length < 4
    }

    val amountHasErrors by derivedStateOf {
        if (amount.isNotEmpty()) {
            val value = amount.toDoubleOrNull()
            value == null || value <= 0
        } else {
            false
        }
    }

    val dateHasErrors by derivedStateOf {
        if (startDate.isNotEmpty() && endDate.isNotEmpty()) {
            startDate > endDate
        } else {
            false
        }
    }

    val formHasErrors by derivedStateOf {
        nameHasErrors || amountHasErrors || dateHasErrors
    }

    fun updateName(input: String) {
        name = input
        errorMessage = null
    }

    fun updateAmount(input: String) {
        amount = input
        errorMessage = null
    }

    fun updateStartDate(input: String) {
        startDate = input
        errorMessage = null
    }

    fun updateEndDate(input: String) {
        endDate = input
        errorMessage = null
    }

    fun updateImage(uri: String?) {
        imageUri = uri
    }

    fun updateCategory(category: Category) {
        selectedCategory = category
        errorMessage = null
    }

    fun saveExpense(
        userId: String?,
        onSuccess: () -> Unit
    ) {
        if (userId.isNullOrBlank()) {
            setError("User not found. Please log in again.")
            return
        }

        val category = selectedCategory ?: run {
            setError("Please select a category.")
            return
        }

        if (formHasErrors) {
            setError("Please fix the form errors.")
            return
        }

        viewModelScope.launch {
            try {

                isSaving = true

                Log.d("ADD_ENTRY", "Uploading image: $imageUri")

                val uploadedImageUrl = imageUri?.let { localUri ->
                    imageRepository.uploadExpenseImage(
                        userId = userId,
                        imageUri = localUri
                    )
                }

                Log.d("ADD_ENTRY", "Uploaded image URL: $uploadedImageUrl")

                val expense = Expense(
                    expenseId = "",
                    userId = userId,
                    categoryId = category.categoryId,
                    name = name.trim(),
                    amount = amount.toDoubleOrNull() ?: 0.0,
                    startDate = startDate,
                    endDate = endDate,
                    category = category.name,
                    imageUri = uploadedImageUrl
                )

                expenseRepository.addExpense(userId, expense)

                questProgressService.trackEvent(
                    userId = userId,
                    eventType = QuestEventType.ADD_EXPENSE
                )

                clearForm()
                onSuccess()

            } catch (e: Exception) {
                setError(e.message ?: "Failed to save expense")
            }
            finally {
                isSaving = false
            }
        }
    }

    private fun clearForm() {
        name = ""
        amount = ""
        startDate = ""
        endDate = ""
        imageUri = null
        selectedCategory = null
        errorMessage = null
    }
}