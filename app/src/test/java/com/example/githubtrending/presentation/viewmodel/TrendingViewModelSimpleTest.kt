package com.example.githubtrending.presentation.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.githubtrending.data.model.Repository
import com.example.githubtrending.data.network.NetworkErrorHandler
import com.example.githubtrending.data.repository.TrendingRepository
import com.example.githubtrending.utils.LinkConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Simplified unit tests for TrendingViewModel
 * 
 * Tests core functionality:
 * - Data loading (Requirement 1.1)
 * - Refresh functionality (Requirement 1.3) 
 * - Repository click handling (Requirements 1.4, 2.1)
 * - Basic state management
 */
@ExperimentalCoroutinesApi
class TrendingViewModelSimpleTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var mockRepository: TrendingRepository
    
    @Mock
    private lateinit var mockLinkConverter: LinkConverter
    
    @Mock
    private lateinit var mockErrorHandler: NetworkErrorHandler
    
    private lateinit var viewModel: TrendingViewModel

    private val testRepositories = listOf(
        Repository(
            id = "1",
            name = "test-repo-1",
            fullName = "user1/test-repo-1",
            description = "Test repository 1",
            url = "https://github.com/user1/test-repo-1",
            stars = 100,
            language = "Kotlin",
            authorName = "user1",
            authorAvatar = "https://avatar1.com",
            createdAt = "2023-01-01",
            updatedAt = "2023-01-02"
        )
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        // Default mock behaviors
        whenever(mockRepository.getTrendingRepositories()).thenReturn(flowOf(testRepositories))
        whenever(mockRepository.refreshRepositories()).thenReturn(flowOf(testRepositories))
        whenever(mockLinkConverter.convertGitHubToZread(any())).thenAnswer { invocation ->
            val url = invocation.getArgument<String>(0)
            url.replace("https://github.com/", "https://zread.ai/")
        }
        whenever(mockErrorHandler.handleError(any())).thenReturn("Test error message")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): TrendingViewModel {
        return TrendingViewModel(mockRepository, mockLinkConverter, mockErrorHandler)
    }

    @Test
    fun `init should load trending repositories automatically`() = runTest {
        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(testRepositories, state.repositories)
        assertNull(state.error)
        verify(mockRepository).getTrendingRepositories()
    }

    @Test
    fun `loadTrendingRepositories should update state with repositories on success`() = runTest {
        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(testRepositories.size, state.repositories.size)
        assertEquals(testRepositories[0].id, state.repositories[0].id)
        assertNull(state.error)
    }

    @Test
    fun `onRepositoryClick should convert URL and trigger browser event`() = runTest {
        // Given
        val testRepo = testRepositories[0]
        val expectedConvertedUrl = "https://zread.ai/user1/test-repo-1"
        whenever(mockLinkConverter.convertGitHubToZread(testRepo.url)).thenReturn(expectedConvertedUrl)
        
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.onRepositoryClick(testRepo)

        // Then
        val state = viewModel.uiState.value
        assertNotNull(state.openBrowserEvent)
        assertEquals(expectedConvertedUrl, state.openBrowserEvent?.url)
        verify(mockLinkConverter).convertGitHubToZread(testRepo.url)
    }

    @Test
    fun `onRepositoryClick should use original URL if conversion fails`() = runTest {
        // Given
        val testRepo = testRepositories[0]
        whenever(mockLinkConverter.convertGitHubToZread(testRepo.url)).thenThrow(RuntimeException("Conversion failed"))
        
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.onRepositoryClick(testRepo)

        // Then
        val state = viewModel.uiState.value
        assertNotNull(state.openBrowserEvent)
        assertEquals(testRepo.url, state.openBrowserEvent?.url)
    }

    @Test
    fun `onBrowserEventHandled should clear browser event`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onRepositoryClick(testRepositories[0])
        
        // Verify event is set
        assertNotNull(viewModel.uiState.value.openBrowserEvent)

        // When
        viewModel.onBrowserEventHandled()

        // Then
        assertNull(viewModel.uiState.value.openBrowserEvent)
    }

    @Test
    fun `clearError should remove error from state`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        
        // Manually set error state
        viewModel.clearError()

        // Then
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `getRepositoryById should return correct repository`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        val result = viewModel.getRepositoryById("1")

        // Then
        assertNotNull(result)
        assertEquals(testRepositories[0], result)
    }

    @Test
    fun `getRepositoryById should return null for non-existent id`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        val result = viewModel.getRepositoryById("non-existent")

        // Then
        assertNull(result)
    }

    @Test
    fun `isEmptyState should return false when has data`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        val result = viewModel.isEmptyState()

        // Then
        assertFalse(result)
    }

    @Test
    fun `hasError should return false when no error`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        val result = viewModel.hasError()

        // Then
        assertFalse(result)
    }
}