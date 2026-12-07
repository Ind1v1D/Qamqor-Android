package com.example.qamqorapp.domain.usecase

import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.repository.AnalyticsTracker
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.example.qamqorapp.domain.repository.PostRepository

class DeletePostUseCase(
    private val localPosts: PostRepository,
    private val cloudPosts: CloudPostsRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(post: Post) {
        val cloudId = post.cloudId
        if (!cloudId.isNullOrBlank()) {
            cloudPosts.delete(cloudId)
            localPosts.deleteByCloudId(cloudId)
        } else if (post.id != 0L) {
            localPosts.delete(post.id)
        }
        analytics.logPostDeleted(post.status.name.lowercase())
    }
}
