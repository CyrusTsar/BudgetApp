package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fantastic5.catnip.remote.firestore.FirebaseQuestRepository

class QuestViewModelFactory(
    private val repository: FirebaseQuestRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuestViewModel::class.java)) {
            return QuestViewModel(
                repository = repository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}