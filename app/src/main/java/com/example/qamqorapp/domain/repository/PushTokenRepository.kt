package com.example.qamqorapp.domain.repository

interface PushTokenRepository {
    fun syncToken()
    fun saveToken(token: String)
    suspend fun clearToken()
}
