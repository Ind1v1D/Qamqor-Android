package com.example.qamqorapp.domain.usecase

import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow

class GetFeedUseCase(
    private val repository: PostRepository,
) {
    operator fun invoke(
        status: PostStatus?,
        species: Species?,
        district: District?,
        query: String,
    ): Flow<List<Post>> = repository.feed(status, species, district, query.trim())
}
