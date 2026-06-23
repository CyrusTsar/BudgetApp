package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.remote.firestore.FirebaseWalletRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WalletViewModel(
    private val repository: FirebaseWalletRepository
) : ViewModel() {

    private val _userId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val catnipBalance: StateFlow<Int> = _userId
        .filter { !it.isNullOrBlank() }
        .flatMapLatest { userId ->
            repository.observeWallet(userId!!)
        }
        .map { wallet -> wallet?.catnip ?: 0 }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

    fun setUserId(userId: String?) {
        _userId.value = userId
    }

    fun spendCatnip(amount: Int) {
        viewModelScope.launch {
            _userId.value?.let { userId ->
                repository.spendCatnip(userId, amount)
            }
        }
    }
}