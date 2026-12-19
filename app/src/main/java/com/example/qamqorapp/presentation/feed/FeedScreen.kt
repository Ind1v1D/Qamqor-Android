package com.example.qamqorapp.presentation.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.presentation.components.ActiveFiltersRow
import com.example.qamqorapp.presentation.components.EmptyState
import com.example.qamqorapp.presentation.components.ErrorState
import com.example.qamqorapp.presentation.components.FeedFilterSheet
import com.example.qamqorapp.presentation.components.FilterButton
import com.example.qamqorapp.presentation.components.LoadingState
import com.example.qamqorapp.presentation.components.PostCard
import com.example.qamqorapp.presentation.components.QamqorField
import com.example.qamqorapp.presentation.components.QamqorTopBar
import com.example.qamqorapp.presentation.navigation.floatingBottomBarClearance
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import org.koin.androidx.compose.koinViewModel

@Composable
fun FeedRoute(
    onOpenPost: (Long) -> Unit,
    onCreatePost: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<FeedViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val addedFavMsg = stringResource(R.string.snackbar_favorite_added)
    val removedFavMsg = stringResource(R.string.snackbar_favorite_removed)

    FeedScreen(
        uiState = state,
        onQueryChange = viewModel::onQueryChange,
        onApplyFilters = viewModel::applyFilters,
        onClearFilters = viewModel::clearFilters,
        onFavouriteClick = { post ->
            viewModel.onFavouriteClick(post)
            onShowMessage(if (post.isFavorite) removedFavMsg else addedFavMsg)
        },
        onRetry = viewModel::onRetry,
        onOpenPost = onOpenPost,
        onCreatePost = onCreatePost,
        modifier = modifier,
    )
}

@Composable
fun FeedScreen(
    uiState: FeedUiState,
    onQueryChange: (String) -> Unit,
    onApplyFilters: (FeedFilters) -> Unit,
    onClearFilters: () -> Unit,
    onFavouriteClick: (Post) -> Unit,
    onRetry: () -> Unit,
    onOpenPost: (Long) -> Unit,
    onCreatePost: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val bottomBarClearance = floatingBottomBarClearance()
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            QamqorTopBar(
                title = stringResource(R.string.feed_brand),
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreatePost,
                shape = CircleShape,
                containerColor = colors.amber,
                contentColor = Color.White,
                modifier = Modifier
                    .padding(bottom = bottomBarClearance)
                    .size(Dimens.FabSize.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_create_post),
                    modifier = Modifier.size(28.dp),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = Dimens.ContentPadding.dp,
                        vertical = 10.dp,
                    ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SearchField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                )
                FilterButton(
                    activeCount = uiState.filters.activeCount,
                    onClick = { showFilterSheet = true },
                )
            }

            ActiveFiltersRow(
                filters = uiState.filters,
                onClearStatus = { onApplyFilters(uiState.filters.copy(status = null)) },
                onClearSpecies = { onApplyFilters(uiState.filters.copy(species = null)) },
                onClearDistrict = { onApplyFilters(uiState.filters.copy(district = null)) },
                onClearAll = { onApplyFilters(FeedFilters()) },
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when {
                    uiState.isLoading -> LoadingState()

                    uiState.hasError -> ErrorState(
                        message = uiState.errorMessage?.ifBlank { null }
                            ?: stringResource(R.string.error_generic),
                        onRetry = onRetry,
                    )

                    uiState.isEmpty -> EmptyState(
                        icon = Icons.Filled.Search,
                        title = stringResource(R.string.feed_empty_title),
                        body = stringResource(R.string.feed_empty_body),
                        actionLabel = if (uiState.isFiltered) {
                            stringResource(R.string.feed_retry)
                        } else {
                            null
                        },
                        onAction = if (uiState.isFiltered) onClearFilters else null,
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = Dimens.ContentPadding.dp,
                            end = Dimens.ContentPadding.dp,
                            top = 6.dp,
                            bottom = bottomBarClearance + Dimens.FabSize.dp + Dimens.ContentPadding.dp * 2,
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(uiState.posts, key = { it.id }) { post ->
                            PostCard(
                                post = post,
                                onClick = { onOpenPost(post.id) },
                                onToggleFavorite = { onFavouriteClick(post) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FeedFilterSheet(
            initialFilters = uiState.filters,
            onApply = onApplyFilters,
            onDismiss = { showFilterSheet = false },
        )
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val focusManager = LocalFocusManager.current
    QamqorField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = stringResource(R.string.feed_search_hint),
        containerColor = colors.panel,
        imeAction = ImeAction.Search,
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        leading = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = colors.inkSoft,
                modifier = Modifier.size(18.dp),
            )
        },
        trailing = {
            AnimatedVisibility(visible = value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = colors.inkSoft,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
    )
}
