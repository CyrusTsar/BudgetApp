package com.fantastic5.catnip.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fantastic5.catnip.remote.firestore.FirebaseOwnedOutfitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.asStateFlow

class OwnedOutfitViewModel(
    private val repository: FirebaseOwnedOutfitRepository
) : ViewModel() {

    private val _userId = MutableStateFlow<String?>(null)
    private val _savedOutfit = MutableStateFlow<Map<String, Any>>(emptyMap())
    val savedOutfit = _savedOutfit.asStateFlow()

    val ownedOutfits = _userId
        .filter { !it.isNullOrBlank() }
        .flatMapLatest { repository.observeOwnedOutfits(it!!) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun setUserId(userId: String?) {
        _userId.value = userId
    }

    // Move this outside of setUserId
    fun loadSavedOutfit(userId: String) {
        viewModelScope.launch {
            repository.observeEquippedOutfit(userId).collect { data ->
                _savedOutfit.value = data
            }
        }
    }

    fun saveOutfit(userId: String, outfitState: Map<String, Boolean>) {
        viewModelScope.launch {
            repository.saveEquippedOutfit(userId, outfitState)
        }
    }

    fun unlock(outfitId: String) {
        viewModelScope.launch {
            _userId.value?.let {
                repository.unlockOutfit(it, outfitId)
            }
        }
    }
}