package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fantastic5.catnip.remote.firestore.FirebaseCategoryRepository
import com.fantastic5.catnip.remote.firestore.FirebaseExpenseRepository
import com.fantastic5.catnip.remote.firestore.FirebaseQuestProgressService
import com.fantastic5.catnip.remote.supabase.SupabaseImageRepository

class AddEntryViewModelFactory(
    private val expenseRepository: FirebaseExpenseRepository,
    private val categoryRepository: FirebaseCategoryRepository,
    private val imageRepository: SupabaseImageRepository,
    private val questProgressService: FirebaseQuestProgressService
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(AddEntryViewModel::class.java)) {

            return AddEntryViewModel(
                expenseRepository = expenseRepository,
                categoryRepository = categoryRepository,
                imageRepository = imageRepository,
                questProgressService = questProgressService
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}