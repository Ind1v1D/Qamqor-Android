package com.example.qamqorapp.domain.repository

interface AuthRepository {
    val isLoggedIn: Boolean
    suspend fun login(email: String, password: String)
    suspend fun register(email: String, password: String)
    suspend fun logout()
}
