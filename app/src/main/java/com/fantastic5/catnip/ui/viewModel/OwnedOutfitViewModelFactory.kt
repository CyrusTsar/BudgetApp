package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fantastic5.catnip.remote.firestore.FirebaseOwnedOutfitRepository

class OwnedOutfitViewModelFactory(
    private val repository: FirebaseOwnedOutfitRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return OwnedOutfitViewModel(repository) as T
    }
}