package com.example.qamqorapp.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
) {
    val hasError: Boolean get() = errorMessage != null
    val isEmpty: Boolean get() = !isLoading && errorMessage == null && posts.isEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModel(
    private val repository: PostRepository,
    private val toggleFavorite: ToggleFavoriteUseCase = ToggleFavoriteUseCase(repository),
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<FavoritesUiState> =
        retryTrigger.flatMapLatest {
            repository.favorites()
                .map { FavoritesUiState(posts = it, isLoading = false) }
                .onStart { emit(FavoritesUiState(isLoading = true)) }
                .catch { emit(FavoritesUiState(isLoading = false, errorMessage = it.message.orEmpty())) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritesUiState(),
        )

    fun remove(post: Post) = viewModelScope.launch {
        toggleFavorite(post)
    }

    fun onRetry() {
        retryTrigger.update { it + 1 }
    }
}
