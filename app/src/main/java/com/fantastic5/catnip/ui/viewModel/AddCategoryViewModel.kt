package com.fantastic5.catnip.ui.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.data.model.QuestEventType
import com.fantastic5.catnip.remote.firestore.FirebaseCategoryRepository
import com.fantastic5.catnip.remote.firestore.FirebaseQuestProgressService
import kotlinx.coroutines.launch



class AddCategoryViewModel(
    private val repository: FirebaseCategoryRepository,
    private val questProgressService: FirebaseQuestProgressService
) : ViewModel() {

    var isSaving by mutableStateOf(false)
        private set

    var amount by mutableStateOf("")

    var name by mutableStateOf("")
        private set

    fun onNameChange(newName: String) {
        name = newName
    }

    fun addCategory(
        userId: String,
        amountText: String,
        onDone: () -> Unit
    ) {
        if (userId.isBlank()) return
        if (name.isBlank()) return

        val amount = amountText.toDoubleOrNull() ?: return

        viewModelScope.launch {

            try {

                isSaving = true

                val category = Category(
                    categoryId = "",
                    userId = userId,
                    name = name.trim(),
                    amount = amount
                )

                repository.addCategory(
                    userId = userId,
                    category = category
                )

                questProgressService.trackEvent(
                    userId = userId,
                    eventType = QuestEventType.ADD_CATEGORY
                )

                name = ""
                this@AddCategoryViewModel.amount = ""

                onDone()

            } finally {

                isSaving = false
            }
        }
    }
}