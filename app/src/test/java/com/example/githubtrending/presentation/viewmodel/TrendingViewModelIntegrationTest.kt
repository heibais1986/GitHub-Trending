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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

/**
 * Integration tests for TrendingViewModel with real LinkConverter and NetworkErrorHandler
 * 
 * Tests the ViewModel with actual utility classes to verify integration
 */
@ExperimentalCoroutinesApi
class TrendingViewModelIntegrationTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    private lateinit var mockRepository: TrendingRepository
    
    private lateinit var linkConverter: LinkConverter
    private lateinit var errorHandler: NetworkErrorHandler
    private lateinit var viewModel: TrendingViewModel

    private val testRepository = Repository(
        id = "1",
        name = "awesome-kotlin",
        fullName = "KotlinBy/awesome-kotlin",
        description = "A curated list of awesome Kotlin related stuff",
        url = "https://github.com/KotlinBy/awesome-kotlin",
        stars = 10000,
        language = "Kotlin",
        authorName = "KotlinBy",
        authorAvatar = "https://avatars.githubusercontent.com/u/1234567",
        createdAt = "2023-01-01T00:00:00Z",
        updatedAt = "2023-12-01T00:00:00Z"
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        // Use real instances for integration testing
        linkConverter = LinkConverter()
        errorHandler = NetworkErrorHandler()

        // Mock repository behavior
        whenever(mockRepository.getTrendingRepositories()).thenReturn(flowOf(listOf(testRepository)))
        whenever(mockRepository.refreshRepositories()).thenReturn(flowOf(listOf(testRepository)))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): TrendingViewModel {
        return TrendingViewModel(mockRepository, linkConverter, errorHandler)
    }

    @Test
    fun `ViewModel should integrate correctly with LinkConverter`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.onRepositoryClick(testRepository)

        // Then
        val state = viewModel.uiState.value
        assertNotNull(state.openBrowserEvent)
        assertEquals("https://zread.ai/KotlinBy/awesome-kotlin", state.openBrowserEvent?.url)
    }

    @Test
    fun `ViewModel should handle repository data correctly`() = runTest {
        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(1, state.repositories.size)
        
        val repo = state.repositories[0]
        assertEquals("awesome-kotlin", repo.name)
        assertEquals("KotlinBy/awesome-kotlin", repo.fullName)
        assertEquals("Kotlin", repo.language)
        assertEquals(10000, repo.stars)
    }

    @Test
    fun `ViewModel should provide correct utility methods`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        assertFalse(viewModel.isEmptyState())
        assertFalse(viewModel.shouldShowLoading())
        assertFalse(viewModel.shouldShowRefreshing())
        assertFalse(viewModel.hasError())
        
        // Test repository lookup
        val foundRepo = viewModel.getRepositoryById("1")
        assertNotNull(foundRepo)
        assertEquals(testRepository, foundRepo)
    }

    @Test
    fun `ViewModel should handle browser event lifecycle correctly`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When - Click repository
        viewModel.onRepositoryClick(testRepository)
        
        // Then - Event should be set
        assertNotNull(viewModel.uiState.value.openBrowserEvent)
        
        // When - Handle event
        viewModel.onBrowserEventHandled()
        
        // Then - Event should be cleared
        assertEquals(null, viewModel.uiState.value.openBrowserEvent)
    }

    @Test
    fun `ViewModel should handle state management correctly`() = runTest {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // Initial state should be correct
        val initialState = viewModel.uiState.value
        assertFalse(initialState.isLoading)
        assertFalse(initialState.isRefreshing)
        assertEquals(null, initialState.error)
        assertEquals(1, initialState.repositories.size)

        // When clearing error (even when no error exists)
        viewModel.clearError()

        // Then state should remain consistent
        val afterClearState = viewModel.uiState.value
        assertEquals(null, afterClearState.error)
        assertEquals(initialState.repositories, afterClearState.repositories)
    }
}