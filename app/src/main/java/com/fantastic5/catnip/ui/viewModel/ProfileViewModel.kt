package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.remote.firestore.FirebaseExpenseRepository
import com.fantastic5.catnip.remote.firestore.FirebaseQuestRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class ProfileStats(
    val totalEntries: Int = 0,
    val completedQuests: Int = 0
)

class ProfileViewModel(
    private val expenseRepository: FirebaseExpenseRepository,
    private val questRepository: FirebaseQuestRepository
) : ViewModel() {

    private val _userId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val stats: StateFlow<ProfileStats> = _userId
        .filter { !it.isNullOrBlank() }
        .flatMapLatest { userId ->
            combine(
                expenseRepository.getExpenses(userId!!),
                questRepository.getUserQuests(userId)
            ) { expenses, quests ->
                ProfileStats(
                    totalEntries = expenses.size,
                    completedQuests = quests.count { it.completed }
                )
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ProfileStats()
        )

    fun setUserId(userId: String?) {
        _userId.value = userId
    }
}