package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.data.model.Quest
import com.fantastic5.catnip.remote.firestore.FirebaseQuestRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuestItemUiState(
    val quest: Quest,
    val progress: Int,
    val completed: Boolean,
    val rewardClaimed: Boolean
)


sealed class QuestUiState {
    data object Loading : QuestUiState()
    data class Success(val quests: List<QuestItemUiState>) : QuestUiState()
    data class Error(val message: String) : QuestUiState()
}

class QuestViewModel(
    private val repository: FirebaseQuestRepository
) : ViewModel() {

    private val _userId = MutableStateFlow<String?>(null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<QuestUiState> = _userId
        .filter { !it.isNullOrBlank() }
        .flatMapLatest { userId ->
            combine(
                repository.getAllQuests(),
                repository.getUserQuests(userId!!)
            ) { quests, userQuests ->

                val userQuestMap = userQuests.associateBy { it.questId }

                val items = quests.map { quest ->
                    val userQuest = userQuestMap[quest.questId]

                    QuestItemUiState(
                        quest = quest,
                        progress = userQuest?.progress ?: 0,
                        completed = userQuest?.completed ?: false,
                        rewardClaimed = userQuest?.rewardClaimed ?: false
                    )
                }.sortedWith(
                    compareBy<QuestItemUiState> { it.completed }
                        .thenBy { it.rewardClaimed }
                )

                QuestUiState.Success(items)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            QuestUiState.Loading
        )

    fun setUserId(userId: String?) {
        _userId.value = userId
    }


    fun claimReward(userId: String?, quest: Quest) {
        if (userId.isNullOrBlank()) {
            _message.value = "Please log in first"
            return
        }

        viewModelScope.launch {
            val result = repository.claimReward(userId, quest)

            _message.value = result.fold(
                onSuccess = { "You earned ${quest.rewardCatnip} Catnip!" },
                onFailure = { it.message ?: "Could not claim reward" }
            )
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}