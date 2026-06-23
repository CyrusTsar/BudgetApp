package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fantastic5.catnip.remote.firestore.FirebaseExpenseRepository
import com.fantastic5.catnip.remote.firestore.FirebaseGoalRepository

class AnalysisViewModelFactory(
    private val expenseRepository: FirebaseExpenseRepository,
    private val goalRepository: FirebaseGoalRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(AnalysisViewModel::class.java)) {

            return AnalysisViewModel(
                expenseRepository = expenseRepository,
                goalRepository = goalRepository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}