package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fantastic5.catnip.remote.firestore.FirebaseAuthRepository

//Title: Android: Correct way to initialize ViewModel with dependencies, ViewModelProviderFactory
//Author: Josip Domazet
//Date: 9 May 2023
//Version: [14 May 2023]
//Available: <https://stackoverflow.com/questions/76210060/android-correct-way-to-initialize-viewmodel-with-dependencies-viewmodelprovide>

class AuthViewModelFactory(
    private val repository: FirebaseAuthRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}