package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiGenerator
import com.example.data.AppDatabase
import com.example.data.OpenerRepository
import com.example.data.SavedOpener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiGenerationUiState {
    object Idle : AiGenerationUiState
    object Generating : AiGenerationUiState
    data class Success(val response: String) : AiGenerationUiState
    data class Error(val errorMessage: String) : AiGenerationUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = OpenerRepository(database.savedOpenerDao())

    // Favorites List Flow
    val savedOpeners: StateFlow<List<SavedOpener>> = repository.allSavedOpeners
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Form states
    var recipientName = MutableStateFlow("")
    var interests = MutableStateFlow("")
    var selectedVibe = MutableStateFlow("Filmy Romance 🎬")
    var selectedLanguage = MutableStateFlow("Tanglish 🗣️")

    // UI state of AI Generator
    private val _aiState = MutableStateFlow<AiGenerationUiState>(AiGenerationUiState.Idle)
    val aiState: StateFlow<AiGenerationUiState> = _aiState.asStateFlow()

    // Last generated message
    private val _lastGeneratedMessage = MutableStateFlow("")
    val lastGeneratedMessage: StateFlow<String> = _lastGeneratedMessage.asStateFlow()

    fun generateOpeners() {
        val name = recipientName.value
        val keywords = interests.value
        val vibe = selectedVibe.value
        val lang = selectedLanguage.value

        viewModelScope.launch {
            _aiState.value = AiGenerationUiState.Generating
            val result = GeminiGenerator.generateIcebreaker(name, keywords, vibe, lang)
            result.onSuccess { text ->
                _lastGeneratedMessage.value = text
                _aiState.value = AiGenerationUiState.Success(text)
            }.onFailure { err ->
                _aiState.value = AiGenerationUiState.Error(err.message ?: "Failed to connect to Gemini API. Check your internet connection or secrets key.")
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiGenerationUiState.Idle
        _lastGeneratedMessage.value = ""
    }

    fun toggleFavorite(text: String, category: String) {
        viewModelScope.launch {
            val isAlreadySaved = savedOpeners.value.any { it.text == text }
            if (isAlreadySaved) {
                repository.deleteByText(text)
            } else {
                repository.insert(SavedOpener(text = text, category = category))
            }
        }
    }

    fun deleteSavedOpener(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun isFavorited(text: String): Boolean {
        return savedOpeners.value.any { it.text == text }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(application) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
