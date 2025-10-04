package com.example.githubtrending.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.data.network.NetworkErrorHandler
import com.example.githubtrending.data.repository.TrendingRepository
import com.example.githubtrending.utils.LinkConverter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for managing trending repositories UI state and business logic
 * 
 * Handles data loading, refresh operations, and repository click events
 * Satisfies requirements: 1.1, 1.3, 1.4, 2.1
 */
@HiltViewModel
class TrendingViewModel @Inject constructor(
    private val repository: TrendingRepository,
    private val linkConverter: LinkConverter,
    private val errorHandler: NetworkErrorHandler
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrendingUiState())
    val uiState: StateFlow<TrendingUiState> = _uiState.asStateFlow()

    init {
        loadTrendingRepositories()
    }

    /**
     * Load trending repositories from repository
     * Requirement 1.1: Display GitHub trending repositories list
     */
    fun loadTrendingRepositories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            repository.getTrendingRepositories()
                .catch { exception ->
                    handleError(exception)
                }
                .collect { repositories ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        repositories = repositories,
                        error = null
                    )
                }
        }
    }

    /**
     * Refresh trending repositories data
     * Requirement 1.3: Pull-to-refresh functionality
     */
    fun onRefresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isRefreshing = true,
                error = null
            )

            repository.refreshRepositories()
                .catch { exception ->
                    handleRefreshError(exception)
                }
                .collect { repositories ->
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        repositories = repositories,
                        error = null
                    )
                }
        }
    }

    /**
     * Handle repository item click
     * Requirements 1.4, 2.1: Open browser with converted zread.ai URL
     */
    fun onRepositoryClick(repository: Repository) {
        try {
            val convertedUrl = linkConverter.convertGitHubToZread(repository.url)
            
            _uiState.value = _uiState.value.copy(
                openBrowserEvent = BrowserEvent(convertedUrl)
            )
        } catch (exception: Exception) {
            // If conversion fails, use original URL
            _uiState.value = _uiState.value.copy(
                openBrowserEvent = BrowserEvent(repository.url)
            )
        }
    }

    /**
     * Clear browser event after handling
     */
    fun onBrowserEventHandled() {
        _uiState.value = _uiState.value.copy(openBrowserEvent = null)
    }

    /**
     * Clear error state
     * Requirement 5.4: Clear error state on user action
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Retry loading data after error
     */
    fun retry() {
        clearError()
        loadTrendingRepositories()
    }

    /**
     * Handle loading errors
     */
    private fun handleError(exception: Throwable) {
        val errorMessage = errorHandler.handleError(exception)
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            error = errorMessage
        )
    }

    /**
     * Handle refresh errors
     */
    private fun handleRefreshError(exception: Throwable) {
        val errorMessage = errorHandler.handleError(exception)
        _uiState.value = _uiState.value.copy(
            isRefreshing = false,
            error = errorMessage
        )
    }

    /**
     * Get repository by ID for detailed view
     */
    fun getRepositoryById(id: String): Repository? {
        return _uiState.value.repositories.find { it.id == id }
    }

    /**
     * Check if data is empty and not loading
     */
    fun isEmptyState(): Boolean {
        val state = _uiState.value
        return state.repositories.isEmpty() && !state.isLoading && state.error == null
    }

    /**
     * Check if should show loading indicator
     * Requirement 1.6: Show loading indicator during data loading
     */
    fun shouldShowLoading(): Boolean {
        val state = _uiState.value
        return state.isLoading && state.repositories.isEmpty()
    }

    /**
     * Check if should show refresh indicator
     */
    fun shouldShowRefreshing(): Boolean {
        return _uiState.value.isRefreshing
    }

    /**
     * Check if has error
     */
    fun hasError(): Boolean {
        return _uiState.value.error != null
    }
}

/**
 * UI State data class for TrendingScreen
 */
data class TrendingUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val repositories: List<Repository> = emptyList(),
    val error: String? = null,
    val openBrowserEvent: BrowserEvent? = null
)

/**
 * Browser event data class for handling URL opening
 */
data class BrowserEvent(
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)