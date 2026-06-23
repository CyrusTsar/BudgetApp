package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fantastic5.catnip.remote.firestore.FirebaseCategoryRepository
import com.fantastic5.catnip.remote.firestore.FirebaseExpenseRepository
import com.fantastic5.catnip.remote.supabase.SupabaseImageRepository

class EntriesViewModelFactory(
    private val repository: FirebaseExpenseRepository,
    private val imageRepository: SupabaseImageRepository,
    private val categoryRepository: FirebaseCategoryRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(EntriesViewModel::class.java)) {

            return EntriesViewModel(
                repository = repository,
                imageRepository = imageRepository,
                categoryRepository = categoryRepository,
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}