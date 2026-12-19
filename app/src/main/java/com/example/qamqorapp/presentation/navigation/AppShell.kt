package com.example.qamqorapp.presentation.navigation

import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Resources
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.ThemeMode
import com.example.qamqorapp.presentation.create.CreateRoute
import com.example.qamqorapp.presentation.detail.CloudDetailRoute
import com.example.qamqorapp.presentation.detail.DetailRoute
import com.example.qamqorapp.presentation.facts.PetFactsRoute
import com.example.qamqorapp.presentation.favorites.FavoritesRoute
import com.example.qamqorapp.presentation.feed.FeedRoute
import com.example.qamqorapp.presentation.localizedFor
import com.example.qamqorapp.presentation.profile.ProfileRoute
import com.example.qamqorapp.presentation.setup.SetupRoute
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import com.example.qamqorapp.presentation.theme.QamqorTheme
import com.example.qamqorapp.presentation.theme.SetStatusBarIconStyle
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppShell() {
    val viewModel = koinViewModel<AppShellViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val darkTheme = when (state.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val baseContext = LocalContext.current
    val localizedContext = remember(state.language, baseContext) {
        val localized = baseContext.localizedFor(state.language)
        object : ContextWrapper(baseContext) {
            override fun getResources(): Resources = localized.resources
            override fun getAssets(): AssetManager = localized.assets
        }
    }

    CompositionLocalProvider(LocalContext provides localizedContext) {
        QamqorTheme(darkTheme = darkTheme) {
            val isLoggedIn = state.isLoggedIn
            var splashFinished by rememberSaveable { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LocalQamqorColors.current.bg),
            ) {
                if (isLoggedIn != null) {
                    AppNavHost(
                        startDestination = if (isLoggedIn) Routes.FEED else Routes.SETUP,
                        onSignOut = viewModel::signOut,
                        onScreenChanged = viewModel::onScreenChanged,
                    )
                }

                if (!splashFinished) {
                    QamqorSplashOverlay(
                        isReady = isLoggedIn != null,
                        onFinished = { splashFinished = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(
    startDestination: String,
    onSignOut: (onDone: () -> Unit) -> Unit,
    onScreenChanged: (String?) -> Unit,
) {
    val navController = rememberNavController()
    val colors = LocalQamqorColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val bottomBarVisible = shouldShowBottomBar(currentRoute)

    LaunchedEffect(currentRoute) {
        onScreenChanged(currentRoute)
    }

    val darkHeader = currentRoute != Routes.SETUP
    SetStatusBarIconStyle(light = darkHeader)

    val postPublishedMsg = stringResource(R.string.create_saved)
    val postUpdatedMsg = stringResource(R.string.edit_saved)

    val barClearance = floatingBottomBarClearance()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colors.bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = if (bottomBarVisible) {
                    Modifier.padding(bottom = barClearance + 4.dp)
                } else {
                    Modifier
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { fadeIn(animationSpec = tween(220)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) },
                popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                popExitTransition = { fadeOut(animationSpec = tween(180)) },
                modifier = Modifier.fillMaxSize(),
            ) {
            composable(Routes.SETUP) {
                SetupRoute(
                    onDone = {
                        navController.navigate(Routes.FEED) {
                            popUpTo(Routes.SETUP) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.FEED) {
                FeedRoute(
                    onOpenPost = { navController.navigate(Routes.detail(it)) },
                    onCreatePost = { navController.navigate(Routes.CREATE) },
                    onShowMessage = showMessage,
                )
            }

            composable(Routes.FAVORITES) {
                FavoritesRoute(
                    onOpenPost = { navController.navigate(Routes.detail(it)) },
                    onShowMessage = showMessage,
                )
            }

            composable(Routes.FACTS) {
                PetFactsRoute()
            }

            composable(Routes.PROFILE) {
                ProfileRoute(
                    onOpenPost = { navController.navigate(Routes.myPost(it)) },
                    onEditPost = { navController.navigate(Routes.edit(it)) },
                    onShowMessage = showMessage,
                    onSignOut = {
                        onSignOut {
                            navController.navigate(Routes.SETUP) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                )
            }

            composable(Routes.CREATE) {
                CreateRoute(
                    onBack = { navController.popBackStack() },
                    onPublished = { isEdit ->
                        showMessage(if (isEdit) postUpdatedMsg else postPublishedMsg)
                        navController.popBackStack()
                    },
                    onShowMessage = showMessage,
                )
            }

            composable(
                route = Routes.EDIT,
                arguments = listOf(navArgument("postId") { type = NavType.StringType }),
            ) {
                CreateRoute(
                    onBack = { navController.popBackStack() },
                    onPublished = { isEdit ->
                        showMessage(if (isEdit) postUpdatedMsg else postPublishedMsg)
                        navController.popBackStack()
                    },
                    onShowMessage = showMessage,
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("postId") { type = NavType.LongType }),
            ) {
                DetailRoute(
                    onBack = { navController.popBackStack() },
                    onEditPost = { navController.navigate(Routes.edit(it)) },
                    onShowMessage = showMessage,
                )
            }

            composable(
                route = Routes.MY_POST,
                arguments = listOf(navArgument("postId") { type = NavType.StringType }),
            ) {
                CloudDetailRoute(
                    onBack = { navController.popBackStack() },
                    onEditPost = { navController.navigate(Routes.edit(it)) },
                    onShowMessage = showMessage,
                )
            }
            }

            AnimatedVisibility(
                visible = bottomBarVisible,
                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                QamqorBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        when (route) {
                            currentRoute -> navController.popBackStack(route, inclusive = false)
                            else -> navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                )
            }
        }
    }
}
