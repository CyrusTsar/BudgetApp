package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fantastic5.catnip.remote.firestore.FirebaseCategoryRepository
import com.fantastic5.catnip.remote.firestore.FirebaseQuestProgressService

class AddCategoryViewModelFactory(
    private val repository: FirebaseCategoryRepository,
    private val questProgressService: FirebaseQuestProgressService
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(AddCategoryViewModel::class.java)) {

            return AddCategoryViewModel(
                repository = repository,
                questProgressService = questProgressService
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}