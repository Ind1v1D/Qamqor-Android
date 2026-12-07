package com.example.qamqorapp.domain.usecase

import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.repository.PostRepository

class ToggleFavoriteUseCase(
    private val repository: PostRepository,
) {
    suspend operator fun invoke(post: Post) {
        repository.toggleFavorite(post)
    }
}
