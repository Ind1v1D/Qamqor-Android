package com.example.qamqorapp.presentation.detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.usecase.DeletePostUseCase
import com.example.qamqorapp.presentation.toCloudError
import com.example.qamqorapp.util.shortName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CloudDetailViewModel(
    private val repository: CloudPostsRepository,
    private val localPosts: PostRepository,
    private val deletePostUseCase: DeletePostUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val postId: String = savedStateHandle.get<String>(ARG_POST_ID).orEmpty()
    private val retryTrigger = MutableStateFlow(0)
    private var current: Post? = null

    val uiState: StateFlow<DetailUiState> =
        retryTrigger.flatMapLatest {
            (if (postId.isBlank()) flowOf(null) else repository.post(postId))
                .onEach { current = it }
                .map { post ->
                    if (post == null) {
                        DetailUiState(isLoading = false, missing = true)
                    } else {
                        val localPhoto = if (post.photoUri.isBlank() && !post.cloudId.isNullOrBlank()) {
                            localPosts.findByCloudId(post.cloudId)?.photoUri.orEmpty()
                        } else {
                            post.photoUri
                        }
                        val enriched = if (localPhoto.isNotBlank()) post.copy(photoUri = localPhoto) else post
                        current = enriched
                        DetailUiState(
                            post = enriched,
                            author = shortName(enriched.author),
                            isLoading = false,
                        )
                    }
                }
                .catch { emit(DetailUiState(isLoading = false, error = it.toCloudError())) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState(),
        )

    fun onRetry() {
        retryTrigger.update { it + 1 }
    }

    fun toggleFavorite() {
        val post = current ?: return
        val id = post.cloudId ?: return
        viewModelScope.launch {
            try {
                repository.setFavorite(id, !post.isFavorite)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Could not update favorite", e)
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val post = current ?: return
        viewModelScope.launch {
            try {
                deletePostUseCase(post)
                onDeleted()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Could not delete post", e)
            }
        }
    }

    companion object {
        const val ARG_POST_ID = "postId"
        private const val TAG = "CloudDetailViewModel"
    }
}
