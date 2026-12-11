package com.example.qamqorapp.presentation.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qamqorapp.data.local.PhotoDecoder
import com.example.qamqorapp.data.local.ProfilePhotoStore
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.ThemeMode
import com.example.qamqorapp.domain.model.UserProfile
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.repository.SettingsRepository
import com.example.qamqorapp.domain.usecase.DeletePostUseCase
import com.example.qamqorapp.domain.usecase.ToggleResolvedUseCase
import com.example.qamqorapp.presentation.CloudError
import com.example.qamqorapp.presentation.toCloudError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface MyPostsUiState {
    data object Loading : MyPostsUiState
    data class Success(val posts: List<Post>) : MyPostsUiState
    data class Error(val error: CloudError) : MyPostsUiState
}

data class ProfileUiState(
    val profile: UserProfile? = null,
    val favorites: Int = 0,
    val isLoading: Boolean = true,
    val photo: ImageBitmap? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: String = "en",
    val myPosts: MyPostsUiState = MyPostsUiState.Loading,
    val actionError: CloudError? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    private val localPosts: PostRepository,
    private val cloudPosts: CloudPostsRepository,
    private val settings: SettingsRepository,
    private val photoStore: ProfilePhotoStore,
    private val photoDecoder: PhotoDecoder,
    private val toggleResolvedUseCase: ToggleResolvedUseCase,
    private val deletePostUseCase: DeletePostUseCase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val photo = MutableStateFlow<ImageBitmap?>(null)
    private val actionError = MutableStateFlow<CloudError?>(null)
    private val postsRetryTrigger = MutableStateFlow(0)

    private val myPostsFlow = postsRetryTrigger.flatMapLatest {
        cloudPosts.myPosts()
            .map<List<Post>, MyPostsUiState> { posts ->
                val enriched = posts.map { post ->
                    if (post.photoUri.isNotBlank() || post.cloudId.isNullOrBlank()) {
                        post
                    } else {
                        val localPhoto = localPosts.findByCloudId(post.cloudId)?.photoUri.orEmpty()
                        if (localPhoto.isNotBlank()) post.copy(photoUri = localPhoto) else post
                    }
                }
                MyPostsUiState.Success(enriched)
            }
            .onStart { emit(MyPostsUiState.Loading) }
            .catch { emit(MyPostsUiState.Error(it.toCloudError())) }
    }

    private val settingsFlow = combine(
        settings.themeMode,
        settings.language,
    ) { theme, lang -> theme to lang }

    private val profileSummaryFlow = combine(
        localPosts.profile(),
        localPosts.favoriteCount(),
        photo,
    ) { profile, favorites, avatar -> Triple(profile, favorites, avatar) }

    val uiState: StateFlow<ProfileUiState> =
        combine(
            profileSummaryFlow,
            settingsFlow,
            myPostsFlow,
            actionError,
        ) { summary, prefs, myPosts, err ->
            ProfileUiState(
                profile = summary.first,
                favorites = summary.second,
                isLoading = false,
                photo = summary.third,
                themeMode = prefs.first,
                language = prefs.second,
                myPosts = myPosts,
                actionError = err,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState(),
        )

    init {
        Log.d(TAG, "init")
        viewModelScope.launch {
            photoStore.version.collectLatest { photo.value = loadPhoto() }
        }
    }

    fun saveProfile(name: String, phone: String) = viewModelScope.launch {
        localPosts.saveProfile(name.trim(), phone.trim())
    }

    fun setTheme(mode: ThemeMode) = viewModelScope.launch {
        settings.setTheme(mode)
    }

    fun setLanguage(tag: String) = viewModelScope.launch {
        settings.setLanguage(tag)
        localPosts.reseedDemo(tag)
    }

    fun retryMyPosts() {
        postsRetryTrigger.update { it + 1 }
    }

    fun toggleResolved(post: Post) = runAction {
        toggleResolvedUseCase(post)
    }

    fun deletePost(post: Post) = runAction {
        deletePostUseCase(post)
    }

    fun consumeActionError() {
        actionError.value = null
    }

    suspend fun newCaptureUri(context: Context) = withContext(ioDispatcher) {
        photoStore.newCaptureUri(context)
    }

    suspend fun askedCameraBefore(): Boolean = settings.askedCameraBefore()

    fun markCameraAsked() = viewModelScope.launch {
        settings.setAskedCameraBefore(true)
    }

    fun onPhotoCaptured(success: Boolean, onFailed: () -> Unit = {}) {
        viewModelScope.launch {
            val ok = withContext(ioDispatcher) {
                if (success) photoStore.commitCapture() else {
                    photoStore.discardCapture()
                    true
                }
            }
            if (!ok) onFailed()
        }
    }

    fun onPhotoPicked(context: Context, uri: Uri?, onFailed: () -> Unit = {}) {
        if (uri == null) return
        viewModelScope.launch {
            val saved = withContext(ioDispatcher) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        photoStore.saveFromStream(stream)
                    } ?: false
                }.getOrDefault(false)
            }
            if (!saved) onFailed()
        }
    }

    fun removePhoto() {
        viewModelScope.launch(ioDispatcher) { photoStore.delete() }
    }

    private suspend fun loadPhoto(): ImageBitmap? = try {
        withContext(ioDispatcher) { photoStore.photoFile()?.let(photoDecoder::decode) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Log.w(TAG, "Could not decode profile photo", e)
        null
    }

    private fun runAction(block: suspend () -> Unit) = viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            actionError.value = e.toCloudError()
        }
    }

    override fun onCleared() {
        Log.d(TAG, "onCleared")
    }

    private companion object {
        const val TAG = "ProfileViewModel"
    }
}
