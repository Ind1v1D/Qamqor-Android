package com.example.qamqorapp.data.repository

import android.content.Context
import com.example.qamqorapp.data.local.QamqorDatabase
import com.example.qamqorapp.data.local.Seed
import com.example.qamqorapp.data.local.entity.ProfileEntity
import com.example.qamqorapp.data.mapper.toDomain
import com.example.qamqorapp.data.mapper.toEntity
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.domain.model.UserProfile
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.presentation.localizedFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomPostRepository(
    private val db: QamqorDatabase,
    private val appContext: Context,
) : PostRepository {
    private val posts get() = db.postDao()
    private val profiles get() = db.profileDao()

    override fun feed(
        status: PostStatus?,
        species: Species?,
        district: District?,
        query: String,
    ): Flow<List<Post>> {
        val needle = query.trim()
        return posts.observeFeed(status, species, district)
            .map { entities ->
                val domain = entities.map { it.toDomain() }
                if (needle.isEmpty()) {
                    domain
                } else {
                    domain.filter { post ->
                        post.name.contains(needle, ignoreCase = true) ||
                            post.breed.contains(needle, ignoreCase = true) ||
                            post.marks.contains(needle, ignoreCase = true) ||
                            post.address.contains(needle, ignoreCase = true) ||
                            post.description.contains(needle, ignoreCase = true) ||
                            post.author.contains(needle, ignoreCase = true)
                    }
                }
            }
            .flowOn(Dispatchers.IO)
    }

    override fun favorites(): Flow<List<Post>> =
        posts.observeFavorites()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun post(id: Long): Flow<Post?> =
        posts.observePost(id)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)

    override fun activeCount(): Flow<Int> = posts.observeActiveCount()

    override fun favoriteCount(): Flow<Int> = posts.observeFavoriteCount()

    override fun profile(): Flow<UserProfile?> =
        profiles.observe(ProfileEntity.SINGLETON_ID).map { it?.toDomain() }

    override suspend fun currentProfile(): UserProfile? = withContext(Dispatchers.IO) {
        profiles.get(ProfileEntity.SINGLETON_ID)?.toDomain()
    }

    override suspend fun saveProfile(name: String, phone: String) = withContext(Dispatchers.IO) {
        profiles.upsert(ProfileEntity(id = ProfileEntity.SINGLETON_ID, name = name, phone = phone))
    }

    override suspend fun clearProfile() = withContext(Dispatchers.IO) {
        profiles.clear()
    }

    override suspend fun toggleFavorite(post: Post) = withContext(Dispatchers.IO) {
        posts.setFavorite(post.id, !post.isFavorite)
    }

    override suspend fun setFavorite(id: Long, favorite: Boolean) = withContext(Dispatchers.IO) {
        posts.setFavorite(id, favorite)
    }

    override suspend fun setResolved(id: Long, resolved: Boolean) = withContext(Dispatchers.IO) {
        posts.setResolved(id, resolved)
    }

    override suspend fun setResolvedByCloudId(cloudId: String, resolved: Boolean) = withContext(Dispatchers.IO) {
        posts.setResolvedByCloudId(cloudId, resolved)
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        posts.deleteById(id)
    }

    override suspend fun deleteByCloudId(cloudId: String) = withContext(Dispatchers.IO) {
        posts.deleteByCloudId(cloudId)
    }

    override suspend fun saveLocalPost(post: Post): Long = withContext(Dispatchers.IO) {
        posts.insert(post.toEntity())
    }

    override suspend fun updateByCloudId(post: Post) = withContext(Dispatchers.IO) {
        val cloudId = post.cloudId ?: return@withContext
        val existing = posts.findByCloudId(cloudId)
        if (existing != null) {
            posts.update(
                existing.copy(
                    status = post.status,
                    species = post.species,
                    name = post.name,
                    breed = post.breed,
                    district = post.district,
                    address = post.address,
                    marks = post.marks,
                    description = post.description,
                    emoji = post.emoji,
                    photoUri = post.photoUri,
                    phone = post.phone,
                    author = post.author,
                    isResolved = post.isResolved,
                    isFavorite = post.isFavorite,
                ),
            )
        } else {
            posts.insert(post.toEntity())
        }
    }

    override suspend fun findByCloudId(cloudId: String): Post? = withContext(Dispatchers.IO) {
        posts.findByCloudId(cloudId)?.toDomain()
    }

    override suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        when {
            posts.count() == 0 -> posts.insertAll(Seed.posts(appContext))
            posts.countSeededWithoutPhoto() > 0 -> {
                posts.deleteSeeded()
                posts.insertAll(Seed.posts(appContext))
            }
        }
    }

    override suspend fun reseedDemo(language: String) = withContext(Dispatchers.IO) {
        posts.deleteSeeded()
        posts.insertAll(Seed.posts(appContext.localizedFor(language)))
    }
}
