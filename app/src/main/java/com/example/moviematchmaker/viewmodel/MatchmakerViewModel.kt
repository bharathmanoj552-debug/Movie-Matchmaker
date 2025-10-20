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
import kotlin.math.ceil

data class MovieSuggestion(val title: String, val reason: String)

data class MatchmakerUiState(
    val taste1: String = "",
    val taste2: String = "",
    val language: String = "",
    // ✏️ This now holds ALL suggestions we've fetched
    val allSuggestions: List<MovieSuggestion> = emptyList(),
    // ✏️ This tracks the current page number, starting from 0
    val currentPageIndex: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

// ✏️ A constant to define how many results we show per page
const val RESULTS_PER_PAGE = 3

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

    fun updateTaste1(newTaste: String) { _uiState.value = _uiState.value.copy(taste1 = newTaste) }
    fun updateTaste2(newTaste: String) { _uiState.value = _uiState.value.copy(taste2 = newTaste) }
    fun updateLanguage(newLanguage: String) { _uiState.value = _uiState.value.copy(language = newLanguage) }

    fun findMatch() {
        if (_uiState.value.taste1.isBlank() || _uiState.value.taste2.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please enter both tastes.")
            return
        }
        // When starting a new search, reset everything and fetch the first page
        _uiState.value = _uiState.value.copy(allSuggestions = emptyList(), currentPageIndex = 0)
        makeApiCall(previouslySuggested = emptyList())
    }

    // ✏️ New function to go to the PREVIOUS page
    fun previousPage() {
        val newIndex = (_uiState.value.currentPageIndex - 1).coerceAtLeast(0)
        _uiState.value = _uiState.value.copy(currentPageIndex = newIndex)
    }

    // ✏️ New function to go to the NEXT page
    fun nextPage() {
        val currentSuggestions = _uiState.value.allSuggestions
        val nextPageIndex = _uiState.value.currentPageIndex + 1

        // If the next page is already loaded, just navigate to it
        if ((nextPageIndex * RESULTS_PER_PAGE) < currentSuggestions.size) {
            _uiState.value = _uiState.value.copy(currentPageIndex = nextPageIndex)
        } else {
            // Otherwise, fetch more results from the API
            makeApiCall(previouslySuggested = currentSuggestions)
        }
    }

    private fun makeApiCall(previouslySuggested: List<MovieSuggestion>) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val languageConstraint = if (_uiState.value.language.isNotBlank()) {
                    "All suggested movies must be in the ${_uiState.value.language} language."
                } else { "" }

                val exclusionList = previouslySuggested.joinToString(", ") { it.title }
                val exclusionConstraint = if (exclusionList.isNotEmpty()) {
                    "Please suggest $RESULTS_PER_PAGE NEW movies and DO NOT include any of the following movies in your response: $exclusionList."
                } else { "Please suggest $RESULTS_PER_PAGE movies."}

                val prompt = """
                    Taste 1: "${_uiState.value.taste1}"
                    Taste 2: "${_uiState.value.taste2}"
                    $languageConstraint
                    $exclusionConstraint

                    Strictly format EACH suggestion on a new line like this:
                    Movie Title :: A one-sentence reason why it's a good match.
                """.trimIndent()

                val response = generativeModel.generateContent(prompt)
                Log.d("GeminiResponse", "Response: ${response.text}")

                val newSuggestions = parseSuggestions(response.text)

                if (newSuggestions.isEmpty()) {
                    _uiState.value = _uiState.value.copy(error = "Couldn't find any more suggestions.")
                } else {
                    // Add new results to the full list and move to the next page
                    val updatedList = previouslySuggested + newSuggestions
                    val newIndex = ceil(previouslySuggested.size.toDouble() / RESULTS_PER_PAGE).toInt()
                    _uiState.value = _uiState.value.copy(
                        allSuggestions = updatedList,
                        currentPageIndex = newIndex
                    )
                }

            } catch (e: Exception) {
                Log.e("GeminiError", "Error: ${e.message}", e)
                _uiState.value = _uiState.value.copy(error = "An error occurred: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun parseSuggestions(text: String?): List<MovieSuggestion> {
        if (text.isNullOrBlank()) return emptyList()
        return text.lines().mapNotNull { line ->
            val parts = line.split("::", limit = 2)
            if (parts.size == 2) {
                val title = parts[0].trim()
                val reason = parts[1].trim()
                if (title.isNotEmpty() && reason.isNotEmpty()) MovieSuggestion(title, reason) else null
            } else { null }
        }
    }
}