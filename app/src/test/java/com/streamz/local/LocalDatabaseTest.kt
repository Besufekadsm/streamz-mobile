package com.streamz.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import com.streamz.data.Stream
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class LocalDatabaseTest {

    private lateinit var database: StreamzDatabase
    private lateinit var streamDao: StreamDao
    private lateinit var favoriteDao: FavoriteDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            StreamzDatabase::class.java
        ).allowMainThreadQueries().build()
        
        streamDao = database.streamDao()
        favoriteDao = database.favoriteDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun testInsertAndGetStream() = runBlocking {
        // Given
        val stream = createTestStream()

        // When
        streamDao.insertStream(stream)

        // Then
        val retrievedStream = streamDao.getStreamById(stream.id)
        assertNotNull(retrievedStream)
        assertEquals(stream.title, retrievedStream.title)
        assertEquals(stream.url, retrievedStream.url)
        assertEquals(stream.category, retrievedStream.category)
    }

    @Test
    fun testInsertMultipleStreams() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1", title = "Stream 1"),
            createTestStream(id = "2", title = "Stream 2"),
            createTestStream(id = "3", title = "Stream 3")
        )

        // When
        streamDao.insertStreams(streams)

        // Then
        val allStreams = streamDao.getAllStreamsSync()
        assertEquals(3, allStreams.size)
    }

    @Test
    fun testSearchStreams() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1", title = "CNN News"),
            createTestStream(id = "2", title = "BBC News"),
            createTestStream(id = "3", title = "ESPN Sports")
        )
        streamDao.insertStreams(streams)

        // When
        val searchResults = streamDao.searchStreams("News")

        // Then
        assertEquals(2, searchResults.size)
        assertTrue(searchResults.any { it.title.contains("CNN") })
        assertTrue(searchResults.any { it.title.contains("BBC") })
    }

    @Test
    fun testGetStreamsByCategory() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1", title = "CNN", category = "News"),
            createTestStream(id = "2", title = "BBC", category = "News"),
            createTestStream(id = "3", title = "ESPN", category = "Sports")
        )
        streamDao.insertStreams(streams)

        // When
        val newsStreams = streamDao.getStreamsByCategory("News")
        val sportsStreams = streamDao.getStreamsByCategory("Sports")

        // Then
        assertEquals(2, newsStreams.size)
        assertEquals(1, sportsStreams.size)
    }

    @Test
    fun testGetStreamsByLanguage() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1", title = "CNN", language = "English"),
            createTestStream(id = "2", title = "BBC", language = "English"),
            createTestStream(id = "3", title = "TVE", language = "Spanish")
        )
        streamDao.insertStreams(streams)

        // When
        val englishStreams = streamDao.getStreamsByLanguage("English")
        val spanishStreams = streamDao.getStreamsByLanguage("Spanish")

        // Then
        assertEquals(2, englishStreams.size)
        assertEquals(1, spanishStreams.size)
    }

    @Test
    fun testGetStreamsByCountry() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1", title = "CNN", country = "US"),
            createTestStream(id = "2", title = "BBC", country = "UK"),
            createTestStream(id = "3", title = "TVE", country = "ES")
        )
        streamDao.insertStreams(streams)

        // When
        val usStreams = streamDao.getStreamsByCountry("US")
        val ukStreams = streamDao.getStreamsByCountry("UK")

        // Then
        assertEquals(1, usStreams.size)
        assertEquals(1, ukStreams.size)
    }

    @Test
    fun testGetWorkingStreams() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1", title = "Working Stream", isWorking = true),
            createTestStream(id = "2", title = "Broken Stream", isWorking = false),
            createTestStream(id = "3", title = "Another Working Stream", isWorking = true)
        )
        streamDao.insertStreams(streams)

        // When
        val workingStreams = streamDao.getWorkingStreams()
        val brokenStreams = streamDao.getBrokenStreams()

        // Then
        assertEquals(2, workingStreams.size)
        assertEquals(1, brokenStreams.size)
    }

    @Test
    fun testGetStreamCount() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1"),
            createTestStream(id = "2"),
            createTestStream(id = "3")
        )
        streamDao.insertStreams(streams)

        // When
        val count = streamDao.getStreamCount()

        // Then
        assertEquals(3, count)
    }

    @Test
    fun testGetWorkingStreamsCount() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1", isWorking = true),
            createTestStream(id = "2", isWorking = false),
            createTestStream(id = "3", isWorking = true)
        )
        streamDao.insertStreams(streams)

        // When
        val workingCount = streamDao.getWorkingStreamsCount()

        // Then
        assertEquals(2, workingCount)
    }

    @Test
    fun testInsertAndGetFavorite() = runBlocking {
        // Given
        val stream = createTestStream()
        streamDao.insertStream(stream)
        val favorite = Favorite(streamId = stream.id)

        // When
        favoriteDao.insertFavorite(favorite)

        // Then
        val retrievedFavorite = favoriteDao.getFavoriteById(stream.id)
        assertNotNull(retrievedFavorite)
        assertEquals(stream.id, retrievedFavorite.streamId)
    }

    @Test
    fun testGetFavoriteStreams() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1", title = "Favorite 1"),
            createTestStream(id = "2", title = "Favorite 2"),
            createTestStream(id = "3", title = "Not Favorite")
        )
        streamDao.insertStreams(streams)
        
        val favorites = listOf(
            Favorite(streamId = "1"),
            Favorite(streamId = "2")
        )
        favoriteDao.insertFavorite(favorites[0])
        favoriteDao.insertFavorite(favorites[1])

        // When
        val favoriteStreams = favoriteDao.getFavoriteStreams()

        // Then
        assertEquals(2, favoriteStreams.size)
    }

    @Test
    fun testDeleteFavorite() = runBlocking {
        // Given
        val stream = createTestStream()
        streamDao.insertStream(stream)
        val favorite = Favorite(streamId = stream.id)
        favoriteDao.insertFavorite(favorite)

        // When
        favoriteDao.deleteFavoriteById(stream.id)

        // Then
        val retrievedFavorite = favoriteDao.getFavoriteById(stream.id)
        assertTrue(retrievedFavorite == null)
    }

    @Test
    fun testGetFavoriteCount() = runBlocking {
        // Given
        val favorites = listOf(
            Favorite(streamId = "1"),
            Favorite(streamId = "2"),
            Favorite(streamId = "3")
        )
        favoriteDao.insertFavorite(favorites[0])
        favoriteDao.insertFavorite(favorites[1])
        favoriteDao.insertFavorite(favorites[2])

        // When
        val count = favoriteDao.getFavoriteCount()

        // Then
        assertEquals(3, count)
    }

    @Test
    fun testDeleteAllStreams() = runBlocking {
        // Given
        val streams = listOf(
            createTestStream(id = "1"),
            createTestStream(id = "2"),
            createTestStream(id = "3")
        )
        streamDao.insertStreams(streams)

        // When
        streamDao.deleteAllStreams()

        // Then
        val count = streamDao.getStreamCount()
        assertEquals(0, count)
    }

    @Test
    fun testDeleteAllFavorites() = runBlocking {
        // Given
        val favorites = listOf(
            Favorite(streamId = "1"),
            Favorite(streamId = "2"),
            Favorite(streamId = "3")
        )
        favoriteDao.insertFavorite(favorites[0])
        favoriteDao.insertFavorite(favorites[1])
        favoriteDao.insertFavorite(favorites[2])

        // When
        favoriteDao.deleteAllFavorites()

        // Then
        val count = favoriteDao.getFavoriteCount()
        assertEquals(0, count)
    }

    private fun createTestStream(
        id: String = "test-stream",
        title: String = "Test Stream",
        url: String = "http://example.com/test.m3u8",
        category: String = "General",
        language: String = "English",
        country: String = "US",
        isWorking: Boolean = true
    ): LocalStream {
        return LocalStream(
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
