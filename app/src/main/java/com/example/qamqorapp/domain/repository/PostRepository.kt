package com.example.qamqorapp.domain.repository

import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface PostRepository {
    fun feed(
        status: PostStatus?,
        species: Species?,
        district: District?,
        query: String,
    ): Flow<List<Post>>

    fun favorites(): Flow<List<Post>>
    fun post(id: Long): Flow<Post?>
    fun activeCount(): Flow<Int>
    fun favoriteCount(): Flow<Int>
    fun profile(): Flow<UserProfile?>

    suspend fun currentProfile(): UserProfile?
    suspend fun saveProfile(name: String, phone: String)
    suspend fun clearProfile()

    suspend fun toggleFavorite(post: Post)
    suspend fun setFavorite(id: Long, favorite: Boolean)
    suspend fun setResolved(id: Long, resolved: Boolean)
    suspend fun setResolvedByCloudId(cloudId: String, resolved: Boolean)
    suspend fun delete(id: Long)
    suspend fun deleteByCloudId(cloudId: String)
    suspend fun saveLocalPost(post: Post): Long
    suspend fun updateByCloudId(post: Post)
    suspend fun findByCloudId(cloudId: String): Post?

    suspend fun seedIfEmpty()
    suspend fun reseedDemo(language: String)

    val shouldFail: StateFlow<Boolean>
    fun setSimulateError(value: Boolean)
}
