package com.example.qamqorapp.domain.usecase

import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.repository.AnalyticsTracker
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.example.qamqorapp.domain.repository.PostRepository

class ToggleResolvedUseCase(
    private val localPosts: PostRepository,
    private val cloudPosts: CloudPostsRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(post: Post) {
        val nextResolved = !post.isResolved
        val cloudId = post.cloudId
        if (!cloudId.isNullOrBlank()) {
            cloudPosts.setResolved(cloudId, nextResolved)
            localPosts.setResolvedByCloudId(cloudId, nextResolved)
        } else if (post.id != 0L) {
            localPosts.setResolved(post.id, nextResolved)
        }
        if (nextResolved) {
            analytics.logPostResolved(post.species.name.lowercase())
        }
    }
}
