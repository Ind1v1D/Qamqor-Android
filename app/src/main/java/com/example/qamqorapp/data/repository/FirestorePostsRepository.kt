package com.example.qamqorapp.data.repository

import com.example.qamqorapp.data.mapper.toCloudDto
import com.example.qamqorapp.data.mapper.toDomain
import com.example.qamqorapp.data.remote.dto.CloudPostDto
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.repository.CloudPostsRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestorePostsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : CloudPostsRepository {

    private fun userPosts(): CollectionReference {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Not signed in")
        return db.collection(USERS).document(uid).collection(POSTS)
    }

    override fun myPosts(): Flow<List<Post>> = flow {
        emitAll(userPosts().snapshots())
    }.map { snapshot ->
        snapshot.toObjects(CloudPostDto::class.java)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
            .map { it.toDomain() }
    }

    override fun post(id: String): Flow<Post?> = flow {
        emitAll(userPosts().document(id).snapshots())
    }.map { snapshot ->
        if (snapshot.exists()) snapshot.toObject(CloudPostDto::class.java)?.toDomain() else null
    }

    override suspend fun getPost(id: String): Post? {
        val snapshot = userPosts().document(id).get().await()
        return if (snapshot.exists()) snapshot.toObject(CloudPostDto::class.java)?.toDomain() else null
    }

    override suspend fun add(post: Post): String {
        val ref = userPosts().document()
        ref.set(post.toCloudDto())
        return ref.id
    }

    override suspend fun update(post: Post) {
        val id = post.cloudId ?: throw IllegalArgumentException("Missing cloud post id")
        val updates = mapOf(
            "status" to post.status.name,
            "species" to post.species.name,
            "name" to post.name,
            "breed" to post.breed,
            "district" to post.district.name,
            "address" to post.address,
            "marks" to post.marks,
            "description" to post.description,
            "emoji" to post.emoji.ifBlank { post.species.name.lowercase() },
            "phone" to post.phone,
            "author" to post.author,
        )
        userPosts().document(id).update(updates)
    }

    override suspend fun setResolved(id: String, resolved: Boolean) {
        userPosts().document(id).update(FIELD_RESOLVED, resolved)
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        userPosts().document(id).update(FIELD_FAVORITE, favorite)
    }

    override suspend fun delete(id: String) {
        userPosts().document(id).delete()
    }

    private companion object {
        const val USERS = "users"
        const val POSTS = "posts"
        const val FIELD_RESOLVED = "resolved"
        const val FIELD_FAVORITE = "favorite"
    }
}
