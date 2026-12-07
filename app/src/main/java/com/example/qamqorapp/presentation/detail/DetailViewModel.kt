package com.example.qamqorapp.presentation.detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.usecase.DeletePostUseCase
import com.example.qamqorapp.domain.usecase.ToggleFavoriteUseCase
import com.example.qamqorapp.presentation.CloudError
import com.example.qamqorapp.presentation.toCloudError
import com.example.qamqorapp.util.shortName
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val post: Post? = null,
    val author: String = "",
    val isLoading: Boolean = true,
    val missing: Boolean = false,
    val error: CloudError? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModel(
    private val repository: PostRepository,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val deletePostUseCase: DeletePostUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val postId = MutableStateFlow(savedStateHandle.get<Long>(ARG_POST_ID) ?: NO_ID)
    private val authorCache = MutableStateFlow<String?>(null)
    private val retryTrigger = MutableStateFlow(0)

    init {
        Log.d(TAG, "init (postId=${postId.value})")
        viewModelScope.launch {
            authorCache.value = repository.currentProfile()?.name
        }
    }

    val uiState: StateFlow<DetailUiState> =
        combine(
            combine(postId, retryTrigger) { id, _ -> id }.flatMapLatest { id ->
                if (id == NO_ID) flowOf(null) else repository.post(id)
            },
            authorCache,
        ) { post, cachedAuthor ->
            when {
                postId.value == NO_ID -> DetailUiState(isLoading = false, missing = true)
                post == null -> DetailUiState(isLoading = false, missing = true)
                else -> DetailUiState(
                    post = post,
                    author = if (post.isMine) {
                        shortName(cachedAuthor ?: post.author)
                    } else {
                        post.author
                    },
                    isLoading = false,
                )
            }
        }
            .catch { emit(DetailUiState(isLoading = false, error = it.toCloudError())) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DetailUiState(),
            )

    fun onRetry() {
        retryTrigger.update { it + 1 }
    }

    fun toggleFavorite() {
        val current = uiState.value.post ?: return
        viewModelScope.launch { toggleFavoriteUseCase(current) }
    }

    fun delete(onDeleted: () -> Unit) {
        val current = uiState.value.post ?: return
        viewModelScope.launch {
            deletePostUseCase(current)
            onDeleted()
        }
    }

    override fun onCleared() {
        Log.d(TAG, "onCleared")
    }

    companion object {
        const val NO_ID = -1L
        const val ARG_POST_ID = "postId"
        private const val TAG = "DetailViewModel"
    }
}
