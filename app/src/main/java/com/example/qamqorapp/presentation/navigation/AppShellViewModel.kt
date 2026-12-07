package com.example.qamqorapp.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qamqorapp.data.local.ProfilePhotoStore
import com.example.qamqorapp.domain.model.ThemeMode
import com.example.qamqorapp.domain.repository.AnalyticsTracker
import com.example.qamqorapp.domain.repository.AuthRepository
import com.example.qamqorapp.domain.repository.PostRepository
import com.example.qamqorapp.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppShellUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: String = "en",
    val isLoggedIn: Boolean? = null,
)

class AppShellViewModel(
    private val repository: PostRepository,
    private val auth: AuthRepository,
    settings: SettingsRepository,
    private val photoStore: ProfilePhotoStore,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val isLoggedIn = MutableStateFlow<Boolean?>(null)

    val uiState: StateFlow<AppShellUiState> = combine(
        settings.themeMode,
        settings.language,
        isLoggedIn,
    ) { theme, lang, loggedIn ->
        AppShellUiState(
            themeMode = theme,
            language = lang,
            isLoggedIn = loggedIn,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppShellUiState(),
    )

    init {
        viewModelScope.launch {
            if (!auth.isLoggedIn && repository.currentProfile() != null) {
                repository.clearProfile()
            }
            isLoggedIn.value = auth.isLoggedIn
        }
    }

    fun onScreenChanged(route: String?) {
        val screenName = when {
            route == null -> return
            route == Routes.SETUP -> "login"
            route == Routes.FEED -> "feed"
            route == Routes.FAVORITES -> "favorites"
            route == Routes.FACTS -> "facts"
            route == Routes.PROFILE -> "profile"
            route == Routes.CREATE -> "create"
            route.startsWith("edit/") -> "edit_post"
            route.startsWith("detail/") -> "detail"
            route.startsWith("mypost/") -> "my_post_detail"
            else -> route
        }
        analytics.logScreen(screenName)
    }

    fun signOut(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            auth.logout()
            withContext(Dispatchers.IO) { photoStore.delete() }
            isLoggedIn.value = false
            onDone()
        }
    }
}
