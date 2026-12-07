package com.example.qamqorapp.domain.repository

import com.example.qamqorapp.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface CloudPostsRepository {
    fun myPosts(): Flow<List<Post>>
    fun post(id: String): Flow<Post?>
    suspend fun getPost(id: String): Post?
    suspend fun add(post: Post): String
    suspend fun update(post: Post)
    suspend fun setResolved(id: String, resolved: Boolean)
    suspend fun setFavorite(id: String, favorite: Boolean)
    suspend fun delete(id: String)
}
