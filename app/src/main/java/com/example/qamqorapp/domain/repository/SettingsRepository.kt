package com.example.qamqorapp.domain.repository

import com.example.qamqorapp.domain.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    val language: StateFlow<String>

    suspend fun setTheme(mode: ThemeMode)
    suspend fun setLanguage(tag: String)
    suspend fun askedCameraBefore(): Boolean
    suspend fun setAskedCameraBefore(value: Boolean)
}
