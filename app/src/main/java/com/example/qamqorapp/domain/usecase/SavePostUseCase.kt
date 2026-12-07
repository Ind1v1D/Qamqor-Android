package com.example.qamqorapp.domain.usecase

import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.repository.AnalyticsTracker
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.example.qamqorapp.domain.repository.PostRepository

class SavePostUseCase(
    private val localPosts: PostRepository,
    private val cloudPosts: CloudPostsRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(post: Post): String {
        val author = post.author.ifBlank { localPosts.currentProfile()?.name.orEmpty() }
        val cleaned = post.copy(
            name = post.name.trim(),
            breed = post.breed.trim(),
            address = post.address.trim(),
            marks = post.marks.trim(),
            description = post.description.trim(),
            phone = post.phone.trim(),
            author = author,
            isMine = true,
        )

        val existingCloudId = cleaned.cloudId
        return if (existingCloudId.isNullOrBlank()) {
            val now = System.currentTimeMillis()
            val newPost = cleaned.copy(createdAt = now, lastSeenAt = now)
            val cloudId = cloudPosts.add(newPost)
            localPosts.saveLocalPost(newPost.copy(cloudId = cloudId))
            analytics.logPostCreated(newPost.status.name.lowercase())
            cloudId
        } else {
            cloudPosts.update(cleaned)
            localPosts.updateByCloudId(cleaned)
            existingCloudId
        }
    }
}
