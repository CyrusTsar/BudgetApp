package com.fantastic5.catnip.ui.viewModel 
 
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fantastic5.catnip.remote.firestore.FirebaseGoalRepository
import com.fantastic5.catnip.remote.firestore.FirebaseQuestProgressService

/**
 * Factory for creating BudgetViewModel instances.
 * Injects the necessary DAOs into the GoalRepository and then into the ViewModel.
 */
class BudgetViewModelFactory(
    private val repository: FirebaseGoalRepository,
    private val questProgressService: FirebaseQuestProgressService
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(BudgetViewModel::class.java)) {

            return BudgetViewModel(
                repository = repository,
                questProgressService = questProgressService
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}