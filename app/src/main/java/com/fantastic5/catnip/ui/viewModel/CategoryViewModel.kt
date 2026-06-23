package com.fantastic5.catnip.ui.viewModel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.remote.firestore.FirebaseCategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val repository: FirebaseCategoryRepository
) : ViewModel() {

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    var searchText = mutableStateOf("")
        private set

    fun updateSearchText(input: String) {
        searchText.value = input
    }

    fun loadCategories(userId: String) {
        if (userId.isBlank()) return

        viewModelScope.launch {
            repository.getCategories(userId)
                .collect { categoryList ->
                    _categories.value = categoryList
                }
        }
    }

    // allow user to edit category created
    fun updateCategory(category: Category) {
        viewModelScope.launch {
            repository.updateCategory(
                userId = category.userId,
                category = category
            )
        }
    }

    fun addCategory(userId: String, name: String, amount: Double) {
        if (userId.isBlank()) return

        viewModelScope.launch {
            repository.addCategory(
                userId = userId,
                category = Category(
                    categoryId = "",
                    userId = userId,
                    name = name,
                    amount = amount
                )
            )
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(
                userId = category.userId,
                categoryId = category.categoryId
            )
        }
    }
}