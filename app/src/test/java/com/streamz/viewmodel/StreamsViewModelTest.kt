package com.streamz.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.streamz.data.Stream
import com.streamz.local.LocalStreamRepository
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
@ExperimentalCoroutinesApi
class StreamsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: StreamsViewModel
    private lateinit var localRepository: LocalStreamRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        localRepository = LocalStreamRepository(ApplicationProvider.getApplicationContext())
        viewModel = StreamsViewModel(ApplicationProvider.getApplicationContext())
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testLoadStreamsFromLocal() = runTest {
        // Given
        val testStreams = listOf(
            createTestStream(id = "1", title = "Test Stream 1"),
            createTestStream(id = "2", title = "Test Stream 2"),
            createTestStream(id = "3", title = "Test Stream 3")
        )
        
        // Insert test streams into database
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        // When
        viewModel.loadStreamsFromLocal()
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState.streams.isNotEmpty())
        assertEquals(3, uiState.streams.size)
        assertTrue(uiState.streams.any { it.title == "Test Stream 1" })
    }

    @Test
    fun testSearchStreams() = runTest {
        // Given
        val testStreams = listOf(
            createTestStream(id = "1", title = "CNN News"),
            createTestStream(id = "2", title = "BBC News"),
            createTestStream(id = "3", title = "ESPN Sports")
        )
        
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        // When
        viewModel.searchStreams("News")
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertEquals(2, uiState.streams.size)
        assertTrue(uiState.streams.all { it.title.contains("News") })
    }

    @Test
    fun testFilterByCategory() = runTest {
        // Given
        val testStreams = listOf(
            createTestStream(id = "1", title = "CNN", category = "News"),
            createTestStream(id = "2", title = "BBC", category = "News"),
            createTestStream(id = "3", title = "ESPN", category = "Sports")
        )
        
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        // When
        viewModel.filterByCategory("News")
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertEquals(2, uiState.streams.size)
        assertTrue(uiState.streams.all { it.category == "News" })
    }

    @Test
    fun testFilterByLanguage() = runTest {
        // Given
        val testStreams = listOf(
            createTestStream(id = "1", title = "CNN", language = "English"),
            createTestStream(id = "2", title = "BBC", language = "English"),
            createTestStream(id = "3", title = "TVE", language = "Spanish")
        )
        
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        // When
        viewModel.filterByLanguage("English")
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertEquals(2, uiState.streams.size)
        assertTrue(uiState.streams.all { it.language == "English" })
    }

    @Test
    fun testFilterByCountry() = runTest {
        // Given
        val testStreams = listOf(
            createTestStream(id = "1", title = "CNN", country = "US"),
            createTestStream(id = "2", title = "BBC", country = "UK"),
            createTestStream(id = "3", title = "TVE", country = "ES")
        )
        
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        // When
        viewModel.filterByCountry("US")
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertEquals(1, uiState.streams.size)
        assertTrue(uiState.streams.all { it.country == "US" })
    }

    @Test
    fun testApplyFilters() = runTest {
        // Given
        val testStreams = listOf(
            createTestStream(id = "1", title = "CNN", category = "News", language = "English", country = "US"),
            createTestStream(id = "2", title = "BBC", category = "News", language = "English", country = "UK"),
            createTestStream(id = "3", title = "ESPN", category = "Sports", language = "English", country = "US")
        )
        
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        val filterOptions = FilterOptions(
            category = "News",
            language = "English",
            country = "US",
            status = "All",
            sortBy = "Title"
        )

        // When
        viewModel.applyFilters(filterOptions)
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertEquals(1, uiState.streams.size)
        assertEquals("CNN", uiState.streams[0].title)
    }

    @Test
    fun testClearFilters() = runTest {
        // Given
        val testStreams = listOf(
            createTestStream(id = "1", title = "CNN", category = "News"),
            createTestStream(id = "2", title = "BBC", category = "News"),
            createTestStream(id = "3", title = "ESPN", category = "Sports")
        )
        
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        // Apply some filters first
        viewModel.filterByCategory("News")
        advanceUntilIdle()

        // When
        viewModel.clearFilters()
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertEquals(3, uiState.streams.size)
    }

    @Test
    fun testLoadAvailableFilterOptions() = runTest {
        // Given
        val testStreams = listOf(
            createTestStream(id = "1", title = "CNN", category = "News", language = "English", country = "US"),
            createTestStream(id = "2", title = "BBC", category = "News", language = "English", country = "UK"),
            createTestStream(id = "3", title = "ESPN", category = "Sports", language = "English", country = "US")
        )
        
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        // When
        viewModel.loadAvailableFilterOptions()
        advanceUntilIdle()

        // Then
        val filterOptions = viewModel.availableFilterOptions.value
        assertTrue(filterOptions.categories.contains("News"))
        assertTrue(filterOptions.categories.contains("Sports"))
        assertTrue(filterOptions.languages.contains("English"))
        assertTrue(filterOptions.countries.contains("US"))
        assertTrue(filterOptions.countries.contains("UK"))
    }

    @Test
    fun testToggleFavorite() = runTest {
        // Given
        val testStream = createTestStream(id = "1", title = "Test Stream")
        localRepository.insertStream(testStream)
        advanceUntilIdle()

        // When
        viewModel.toggleFavorite(testStream)
        advanceUntilIdle()

        // Then
        val isFavorite = localRepository.isFavorite(testStream.id)
        assertTrue(isFavorite)
    }

    @Test
    fun testLoadMoreStreams() = runTest {
        // Given
        val testStreams = (1..25).map { 
            createTestStream(id = it.toString(), title = "Stream $it")
        }
        
        localRepository.insertStreams(testStreams)
        advanceUntilIdle()

        // Load initial streams
        viewModel.loadStreamsFromLocal()
        advanceUntilIdle()

        // When
        viewModel.loadMoreStreams()
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState.streams.size > 20) // Should have more than initial 20
    }

    @Test
    fun testErrorHandling() = runTest {
        // Given - empty database
        localRepository.clearAllData()
        advanceUntilIdle()

        // When
        viewModel.loadStreamsFromLocal()
        advanceUntilIdle()

        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState.streams.isEmpty())
        assertTrue(!uiState.isLoading)
    }

    private fun createTestStream(
        id: String = "test-stream",
        title: String = "Test Stream",
        url: String = "http://example.com/test.m3u8",
        category: String = "General",
        language: String = "English",
        country: String = "US",
        isWorking: Boolean = true
    ): Stream {
        return Stream(
            id = id,
            title = title,
            url = url,
            logoUrl = "http://example.com/logo.png",
            category = category,
            language = language,
            country = country,
            isWorking = isWorking,
            viewCount = 0,
            likeCount = 0,
            favoriteCount = 0,
            createdAt = System.currentTimeMillis().toString(),
            userLiked = false,
            userFavorited = false
        )
    }
}
