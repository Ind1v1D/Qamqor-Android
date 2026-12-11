package com.example.qamqorapp.presentation.feed

import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.domain.model.UserProfile
import com.example.qamqorapp.domain.repository.PostRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(testDispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

private class FakePostRepository(
    var posts: List<Post> = emptyList(),
    var fail: Boolean = false,
) : PostRepository {
    override fun feed(
        status: PostStatus?,
        species: Species?,
        district: District?,
        query: String,
    ): Flow<List<Post>> = flow {
        if (fail) throw IOException("Simulated network error")
        val q = query.trim()
        val filtered = posts.filter { post ->
            (status == null || post.status == status) &&
                (species == null || post.species == species) &&
                (district == null || post.district == district) &&
                (q.isEmpty() || post.name.contains(q, ignoreCase = true) || post.breed.contains(q, ignoreCase = true))
        }
        emit(filtered)
    }

    override fun activeCount(): Flow<Int> = flow { emit(posts.size) }
    override fun favorites(): Flow<List<Post>> = flow { emit(posts.filter { it.isFavorite }) }
    override fun post(id: Long): Flow<Post?> = flow { emit(posts.firstOrNull { it.id == id }) }
    override fun favoriteCount(): Flow<Int> = flow { emit(posts.count { it.isFavorite }) }
    override fun profile(): Flow<UserProfile?> = flow { emit(null) }
    override suspend fun currentProfile(): UserProfile? = null
    override suspend fun saveProfile(name: String, phone: String) = Unit
    override suspend fun clearProfile() = Unit
    override suspend fun toggleFavorite(post: Post) = Unit
    override suspend fun setFavorite(id: Long, favorite: Boolean) = Unit
    override suspend fun setResolved(id: Long, resolved: Boolean) = Unit
    override suspend fun setResolvedByCloudId(cloudId: String, resolved: Boolean) = Unit
    override suspend fun delete(id: Long) = Unit
    override suspend fun deleteByCloudId(cloudId: String) = Unit
    override suspend fun saveLocalPost(post: Post): Long = 1L
    override suspend fun updateByCloudId(post: Post) = Unit
    override suspend fun findByCloudId(cloudId: String): Post? = null
    override suspend fun seedIfEmpty() = Unit
    override suspend fun reseedDemo(language: String) = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val samplePost = Post(
        id = 1,
        name = "Рекс, метис овчарки",
        breed = "Метис овчарки",
        status = PostStatus.LOST,
        species = Species.DOG,
        district = District.ALMALINSKY,
    )
    private val catPost = Post(
        id = 2,
        name = "Мурка",
        breed = "Беспородная",
        status = PostStatus.ADOPT,
        species = Species.CAT,
        district = District.BOSTANDYK,
    )

    @Test
    fun `starts in loading and then shows content`() = runTest {
        val viewModel = FeedViewModel(FakePostRepository(posts = listOf(samplePost)))

        assertTrue("initial state must be loading", viewModel.uiState.value.isLoading)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.hasError)
        assertEquals(1, state.posts.size)
        assertTrue(state.isContent)
    }

    @Test
    fun `a repository failure produces the error state`() = runTest {
        val viewModel = FeedViewModel(FakePostRepository(fail = true))

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.hasError)
        assertFalse(state.isLoading)
        assertFalse(state.isContent)
        assertEquals("Simulated network error", state.errorMessage)
    }

    @Test
    fun `retry after an error reloads the feed`() = runTest {
        val repository = FakePostRepository(posts = listOf(samplePost), fail = true)
        val viewModel = FeedViewModel(repository)

        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.hasError)

        repository.fail = false
        viewModel.onRetry()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.hasError)
        assertEquals(1, state.posts.size)
    }

    @Test
    fun `onQueryChange filters case-insensitively including Cyrillic`() = runTest {
        val viewModel = FeedViewModel(FakePostRepository(posts = listOf(samplePost, catPost)))
        advanceUntilIdle()

        viewModel.onQueryChange("рекс")
        advanceUntilIdle()

        assertEquals("рекс", viewModel.uiState.value.query)
        assertTrue(viewModel.uiState.value.isFiltered)
        assertEquals(listOf(1L), viewModel.uiState.value.posts.map { it.id })
    }

    @Test
    fun `applyFilters updates active count and narrows feed`() = runTest {
        val viewModel = FeedViewModel(FakePostRepository(posts = listOf(samplePost, catPost)))
        advanceUntilIdle()

        val filters = FeedFilters(status = PostStatus.ADOPT, species = Species.CAT)
        viewModel.applyFilters(filters)
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.filters.activeCount)
        assertEquals(listOf(2L), viewModel.uiState.value.posts.map { it.id })
    }

    @Test
    fun `an empty result is reported as the empty state`() = runTest {
        val viewModel = FeedViewModel(FakePostRepository(posts = emptyList()))

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isEmpty)
        assertNull(state.errorMessage)
    }
}
