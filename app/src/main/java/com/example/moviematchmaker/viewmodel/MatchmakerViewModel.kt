// In app/src/main/java/com/example/moviematchmaker/viewmodel/MatchmakerViewModel.kt

package com.example.moviematchmaker.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviematchmaker.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MovieSuggestion(val title: String, val reason: String)

data class MatchmakerUiState(
    val taste1: String = "",
    val taste2: String = "",
    val suggestions: List<MovieSuggestion> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class MatchmakerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MatchmakerUiState())
    val uiState: StateFlow<MatchmakerUiState> = _uiState.asStateFlow()

    private val generativeModel: GenerativeModel

    init {
        generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }

    fun updateTaste1(newTaste: String) {
        _uiState.value = _uiState.value.copy(taste1 = newTaste)
    }

    fun updateTaste2(newTaste: String) {
        _uiState.value = _uiState.value.copy(taste2 = newTaste)
    }

    fun findMatch() {
        if (_uiState.value.taste1.isBlank() || _uiState.value.taste2.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please enter both tastes.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, suggestions = emptyList())
            try {
                // A more robust prompt asking for a specific separator (::)
                val prompt = """
                    Suggest 3 movies that are a good mix of these two different tastes:
                    Taste 1: "${_uiState.value.taste1}"
                    Taste 2: "${_uiState.value.taste2}"

                    Strictly format EACH suggestion on a new line like this:
                    Movie Title :: A one-sentence reason why it's a good match.
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                Log.d("GeminiResponse", "Response: ${response.text}") // For debugging

                val suggestionsList = parseSuggestions(response.text)

                if (suggestionsList.isEmpty()) {
                    _uiState.value = _uiState.value.copy(error = "Could not find any suggestions. Try different tastes!")
                } else {
                    _uiState.value = _uiState.value.copy(suggestions = suggestionsList)
                }

            } catch (e: Exception) {
                Log.e("GeminiError", "Error: ${e.message}", e) // For debugging
                _uiState.value = _uiState.value.copy(error = "An error occurred: ${e.message}")
            } finally {
                // This 'finally' block ensures the loading spinner is ALWAYS turned off.
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    // Improved parsing function that uses "::" as a separator
    private fun parseSuggestions(text: String?): List<MovieSuggestion> {
        if (text.isNullOrBlank()) return emptyList()

        return text.lines()
            .mapNotNull { line ->
                val parts = line.split("::", limit = 2)
                if (parts.size == 2) {
                    val title = parts[0].trim()
                    val reason = parts[1].trim()
                    if (title.isNotEmpty() && reason.isNotEmpty()) {
                        MovieSuggestion(title, reason)
                    } else {
                        null
                    }
                } else {
                    null
                }
            }
    }
}

