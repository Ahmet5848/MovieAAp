package com.example.movieaap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieaap.Data.MovieRepository
import com.example.movieaap.model.Movie
import com.example.movieaap.model.MovieDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Arama ekranının durumuna 'aiRecommendation' eklendi
data class SearchUiState(
    val query: String = "",
    val searchResults: List<Movie> = emptyList(),
    val aiRecommendation: MovieDetail? = null, // Yapay zeka sonucu burada tutulacak
    val isLoading: Boolean = false,
    val infoMessage: String? = "Filmleri aramak için yazmaya başlayın."
)

class SearchViewModel(private val repository: MovieRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null

    // --- YAPAY ZEKA ÖNERİSİNİ TETİKLEYEN YENİ FONKSİYON ---
    fun getAiRecommendation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, infoMessage = "Yapay zeka film öneriyor...") }
            try {
                val recommendation = repository.getAiRecommendation() // Repository'deki köprüye gider
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        aiRecommendation = recommendation, // Gelen filmi ekrana gönderiyoruz
                        infoMessage = if (recommendation == null) "Yapay zeka şu an öneri yapamadı." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, infoMessage = "Bağlantı hatası!") }
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500L)
            if (newQuery.isNotBlank()) {
                performSearch(newQuery)
            } else {
                _uiState.update {
                    it.copy(
                        searchResults = emptyList(),
                        infoMessage = "Filmleri aramak için yazmaya başlayın."
                    )
                }
            }
        }
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, infoMessage = null) }
            val results = repository.searchMovies(query)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    searchResults = results,
                    infoMessage = if (results.isEmpty()) "Sonuç bulunamadı." else null
                )
            }
        }
    }
}