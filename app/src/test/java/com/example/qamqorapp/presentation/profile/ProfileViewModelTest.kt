package com.example.qamqorapp.presentation.profile

import androidx.compose.ui.graphics.ImageBitmap
import com.example.qamqorapp.data.local.PhotoDecoder
import com.example.qamqorapp.data.local.ProfilePhotoStore
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.domain.model.ThemeMode
import com.example.qamqorapp.domain.model.UserProfile
import com.example.qamqorapp.domain.repository.AnalyticsTracker
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.repository.SettingsRepository
import com.example.qamqorapp.domain.usecase.DeletePostUseCase
import com.example.qamqorapp.domain.usecase.ToggleResolvedUseCase
import com.example.qamqorapp.presentation.CloudError
import com.example.qamqorapp.presentation.feed.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private fun createViewModel(
        cloud: FakeCloudPosts = FakeCloudPosts(),
        analytics: FakeAnalytics = FakeAnalytics(),
    ): ProfileViewModel {
        val local = StubLocalPosts()
        val settings = FakeSettings()
        val tempDir = File(System.getProperty("java.io.tmpdir"), "qamqor_profile_test")
        return ProfileViewModel(
            localPosts = local,
            cloudPosts = cloud,
            settings = settings,
            photoStore = ProfilePhotoStore(tempDir, "com.example.test.fileprovider"),
            photoDecoder = object : PhotoDecoder {
                override fun decode(file: File): ImageBitmap? = null
            },
            toggleResolvedUseCase = ToggleResolvedUseCase(local, cloud, analytics),
            deletePostUseCase = DeletePostUseCase(local, cloud, analytics),
            ioDispatcher = main.testDispatcher,
        )
    }

    @Test
    fun `initial myPosts state is loading`() {
        val viewModel = createViewModel()
        assertEquals(MyPostsUiState.Loading, viewModel.uiState.value.myPosts)
    }

    @Test
    fun `live updates reach the ui state`() = runTest {
        val cloud = FakeCloudPosts()
        val viewModel = createViewModel(cloud = cloud)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        cloud.posts.value = listOf(Post(cloudId = "a", name = "Rex"))

        val state = viewModel.uiState.value.myPosts
        assertTrue(state is MyPostsUiState.Success)
        assertEquals(listOf("a"), (state as MyPostsUiState.Success).posts.map { it.cloudId })
    }

    @Test
    fun `stream failure becomes error state`() = runTest {
        val cloud = FakeCloudPosts(failure = RuntimeException("denied"))
        val viewModel = createViewModel(cloud = cloud)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(MyPostsUiState.Error(CloudError.GENERIC), viewModel.uiState.value.myPosts)
    }

    @Test
    fun `resolving a post updates repository and logs event`() = runTest {
        val cloud = FakeCloudPosts()
        val analytics = FakeAnalytics()
        val viewModel = createViewModel(cloud = cloud, analytics = analytics)
        val post = Post(cloudId = "a", species = Species.CAT, isResolved = false)
        cloud.posts.value = listOf(post)

        viewModel.toggleResolved(post)

        assertTrue(cloud.posts.value.single().isResolved)
        assertEquals(listOf("post_resolved:cat"), analytics.events)
    }

    @Test
    fun `deleting a post removes it and logs event`() = runTest {
        val cloud = FakeCloudPosts()
        val analytics = FakeAnalytics()
        val viewModel = createViewModel(cloud = cloud, analytics = analytics)
        val post = Post(cloudId = "a", status = PostStatus.FOUND)
        cloud.posts.value = listOf(post)

        viewModel.deletePost(post)

        assertTrue(cloud.posts.value.isEmpty())
        assertEquals(listOf("post_deleted:found"), analytics.events)
    }
}

private class FakeCloudPosts(
    private val failure: Exception? = null,
) : CloudPostsRepository {
    val posts = MutableStateFlow<List<Post>>(emptyList())

    override fun myPosts(): Flow<List<Post>> =
        if (failure != null) flow { throw failure } else posts

    override fun post(id: String): Flow<Post?> = posts.map { list -> list.firstOrNull { it.cloudId == id } }
    override suspend fun getPost(id: String): Post? = posts.value.firstOrNull { it.cloudId == id }

    override suspend fun add(post: Post): String {
        val id = "id${posts.value.size}"
        posts.value = posts.value + post.copy(cloudId = id)
        return id
    }

    override suspend fun update(post: Post) {
        posts.value = posts.value.map { if (it.cloudId == post.cloudId) post else it }
    }

    override suspend fun setResolved(id: String, resolved: Boolean) {
        posts.value = posts.value.map { if (it.cloudId == id) it.copy(isResolved = resolved) else it }
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        posts.value = posts.value.map { if (it.cloudId == id) it.copy(isFavorite = favorite) else it }
    }

    override suspend fun delete(id: String) {
        posts.value = posts.value.filterNot { it.cloudId == id }
    }
}

private class StubLocalPosts : PostRepository {
    override val shouldFail: StateFlow<Boolean> = MutableStateFlow(false)
    override fun setSimulateError(value: Boolean) = Unit
    override fun feed(status: PostStatus?, species: Species?, district: District?, query: String): Flow<List<Post>> = flow { emit(emptyList()) }
    override fun favorites(): Flow<List<Post>> = flow { emit(emptyList()) }
    override fun post(id: Long): Flow<Post?> = flow { emit(null) }
    override fun activeCount(): Flow<Int> = flow { emit(0) }
    override fun favoriteCount(): Flow<Int> = flow { emit(0) }
    override fun profile(): Flow<UserProfile?> = flow { emit(UserProfile("Aigerim", "+7 707 000 00 00")) }
    override suspend fun currentProfile(): UserProfile? = UserProfile("Aigerim", "+7 707 000 00 00")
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

private class FakeSettings : SettingsRepository {
    override val themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    override val language = MutableStateFlow("en")
    override suspend fun setTheme(mode: ThemeMode) {
        themeMode.value = mode
    }
    override suspend fun setLanguage(tag: String) {
        language.value = tag
    }
    override suspend fun askedCameraBefore(): Boolean = false
    override suspend fun setAskedCameraBefore(value: Boolean) = Unit
}

private class FakeAnalytics : AnalyticsTracker {
    val events = mutableListOf<String>()
    override fun logScreen(name: String) { events += "screen:$name" }
    override fun logPostCreated(status: String) { events += "post_created:$status" }
    override fun logPostResolved(species: String) { events += "post_resolved:$species" }
    override fun logPostDeleted(status: String) { events += "post_deleted:$status" }
}
