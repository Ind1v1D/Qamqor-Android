package com.example.qamqorapp.data.repository

import com.example.qamqorapp.domain.repository.AuthRepository
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.repository.PushTokenRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
    private val posts: PostRepository,
    private val pushTokens: PushTokenRepository,
) : AuthRepository {

    override val isLoggedIn: Boolean
        get() = auth.currentUser != null

    override suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        saveProfileOrSignOut(email)
    }

    override suspend fun register(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
        saveProfileOrSignOut(email)
    }

    override suspend fun logout() {
        pushTokens.clearToken()
        auth.signOut()
        posts.clearProfile()
    }

    private suspend fun saveProfileOrSignOut(email: String) {
        try {
            if (posts.currentProfile() == null) {
                posts.saveProfile(name = email.trim().substringBefore('@'), phone = "")
            }
        } catch (e: Exception) {
            auth.signOut()
            throw e
        }
    }
}
