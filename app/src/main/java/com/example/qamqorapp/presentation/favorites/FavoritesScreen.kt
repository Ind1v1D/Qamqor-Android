package com.example.qamqorapp.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.presentation.components.EmptyState
import com.example.qamqorapp.presentation.components.ErrorState
import com.example.qamqorapp.presentation.components.LoadingState
import com.example.qamqorapp.presentation.components.PostCard
import com.example.qamqorapp.presentation.components.QamqorTopBar
import com.example.qamqorapp.presentation.navigation.floatingBottomBarClearance
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import org.koin.androidx.compose.koinViewModel

@Composable
fun FavoritesRoute(
    onOpenPost: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<FavoritesViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val removedMsg = stringResource(R.string.snackbar_favorite_removed)

    FavoritesScreen(
        uiState = state,
        onOpenPost = onOpenPost,
        onRemove = { post ->
            viewModel.remove(post)
            onShowMessage(removedMsg)
        },
        onRetry = viewModel::onRetry,
        modifier = modifier,
    )
}

@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    onOpenPost: (Long) -> Unit,
    onRemove: (Post) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            QamqorTopBar(
                title = stringResource(R.string.favorites_title),
                subtitle = pluralStringResource(
                    R.plurals.favorites_count,
                    uiState.posts.size,
                    uiState.posts.size,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                uiState.isLoading -> LoadingState()

                uiState.hasError -> ErrorState(
                    message = uiState.errorMessage?.ifBlank { null }
                        ?: stringResource(R.string.error_generic),
                    onRetry = onRetry,
                )

                uiState.isEmpty -> EmptyState(
                    icon = Icons.Filled.Star,
                    title = stringResource(R.string.favorites_empty_title),
                    body = stringResource(R.string.favorites_empty_body),
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = Dimens.ContentPadding.dp,
                        end = Dimens.ContentPadding.dp,
                        top = Dimens.CardSpacing.dp,
                        bottom = floatingBottomBarClearance() + Dimens.CardSpacing.dp * 2,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing.dp),
                ) {
                    items(uiState.posts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            onClick = { onOpenPost(post.id) },
                            onToggleFavorite = { onRemove(post) },
                        )
                    }
                }
            }
        }
    }
}
