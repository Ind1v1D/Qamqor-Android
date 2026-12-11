package com.example.qamqorapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.qamqorapp.data.local.entity.PostEntity
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Query(
        """
        SELECT * FROM posts
        WHERE isResolved = 0
          AND (:status IS NULL OR status = :status)
          AND (:species IS NULL OR species = :species)
          AND (:district IS NULL OR district = :district)
        ORDER BY createdAt DESC
        """
    )
    fun observeFeed(
        status: PostStatus?,
        species: Species?,
        district: District?,
    ): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id")
    fun observePost(id: Long): Flow<PostEntity?>

    @Query("SELECT * FROM posts WHERE cloudId = :cloudId LIMIT 1")
    suspend fun findByCloudId(cloudId: String): PostEntity?

    @Query("SELECT COUNT(*) FROM posts WHERE isResolved = 0")
    fun observeActiveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM posts WHERE isFavorite = 1")
    fun observeFavoriteCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: PostEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<PostEntity>)

    @Update
    suspend fun update(post: PostEntity)

    @Query("DELETE FROM posts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM posts WHERE cloudId = :cloudId")
    suspend fun deleteByCloudId(cloudId: String)

    @Query("UPDATE posts SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE posts SET isResolved = :resolved WHERE id = :id")
    suspend fun setResolved(id: Long, resolved: Boolean)

    @Query("UPDATE posts SET isResolved = :resolved WHERE cloudId = :cloudId")
    suspend fun setResolvedByCloudId(cloudId: String, resolved: Boolean)

    @Query("SELECT COUNT(*) FROM posts")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM posts WHERE isSeed = 1 AND photoUri = ''")
    suspend fun countSeededWithoutPhoto(): Int

    @Query("DELETE FROM posts WHERE isSeed = 1")
    suspend fun deleteSeeded()
}
