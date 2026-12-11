package com.example.qamqorapp.presentation.detail

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.presentation.components.BackButton
import com.example.qamqorapp.presentation.components.EmptyState
import com.example.qamqorapp.presentation.components.ErrorState
import com.example.qamqorapp.presentation.components.LoadingState
import com.example.qamqorapp.presentation.components.PostPhoto
import com.example.qamqorapp.presentation.components.QamqorTopBar
import com.example.qamqorapp.presentation.components.ResolvedTag
import com.example.qamqorapp.presentation.components.StarOutlineIcon
import com.example.qamqorapp.presentation.components.StatusTag
import com.example.qamqorapp.presentation.components.labelRes
import com.example.qamqorapp.presentation.components.statusLabel
import com.example.qamqorapp.presentation.dialogs.ConfirmDialog
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import com.example.qamqorapp.util.RelativeTime
import org.koin.androidx.compose.koinViewModel

@Composable
fun DetailRoute(
    onBack: () -> Unit,
    onEditPost: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<DetailViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deletedMsg = stringResource(R.string.snackbar_post_deleted)

    DetailScreen(
        uiState = state,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onToggleFavorite = viewModel::toggleFavorite,
        onEdit = { state.post?.cloudId?.let(onEditPost) },
        onDelete = {
            viewModel.delete {
                onShowMessage(deletedMsg)
                onBack()
            }
        },
        modifier = modifier,
    )
}

@Composable
fun CloudDetailRoute(
    onBack: () -> Unit,
    onEditPost: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<CloudDetailViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deletedMsg = stringResource(R.string.snackbar_post_deleted)

    DetailScreen(
        uiState = state,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onToggleFavorite = viewModel::toggleFavorite,
        onEdit = { state.post?.cloudId?.let(onEditPost) },
        onDelete = {
            viewModel.delete {
                onShowMessage(deletedMsg)
                onBack()
            }
        },
        modifier = modifier,
    )
}

@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val colors = LocalQamqorColors.current
    val context = LocalContext.current
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    val post = uiState.post
    val canManage = post != null && !post.cloudId.isNullOrBlank()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.panel,
        topBar = {
            QamqorTopBar(
                title = post?.name ?: stringResource(R.string.app_name),
                navigationIcon = {
                    BackButton(
                        onClick = onBack,
                        contentDescription = stringResource(R.string.detail_back),
                    )
                },
                actions = {
                    if (canManage && onEdit != null) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.size(Dimens.TouchTarget.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = stringResource(R.string.edit_post),
                                tint = Color.White,
                            )
                        }
                    }
                    if (canManage && onDelete != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.size(Dimens.TouchTarget.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.profile_delete),
                                tint = Color.White,
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (post != null && !uiState.isLoading && uiState.error == null && !uiState.missing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.panel)
                        .navigationBarsPadding()
                        .padding(horizontal = Dimens.ContentPadding.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.ActionButtonGap.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onToggleFavorite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.line),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.ink),
                        modifier = Modifier
                            .weight(1f)
                            .height(Dimens.ActionButton.dp),
                    ) {
                        if (post.isFavorite) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = colors.amber,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            StarOutlineIcon(
                                tint = colors.amber,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (post.isFavorite) R.string.detail_unfavorite else R.string.detail_favorite,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, "tel:${post.phone}".toUri())
                            runCatching { context.startActivity(intent) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.pine,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(Dimens.ActionButton.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Phone,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.detail_call),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                uiState.isLoading -> LoadingState()

                uiState.error != null -> ErrorState(
                    message = stringResource(uiState.error.messageRes),
                    onRetry = onRetry,
                )

                uiState.missing || post == null -> EmptyState(
                    icon = Icons.Filled.Info,
                    title = stringResource(R.string.detail_not_found),
                    body = stringResource(R.string.detail_not_found_body),
                    actionLabel = stringResource(R.string.detail_back),
                    onAction = onBack,
                )

                else -> DetailContent(
                    post = post,
                    author = uiState.author,
                )
            }
        }
    }

    if (showDeleteConfirm && onDelete != null) {
        ConfirmDialog(
            title = stringResource(R.string.profile_delete),
            body = stringResource(R.string.profile_delete_confirm),
            confirmLabel = stringResource(R.string.delete),
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
        )
    }
}

@Composable
private fun DetailContent(
    post: Post,
    author: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
        ) {
            PostPhoto(
                photoUri = post.photoUri,
                species = post.species,
                status = post.status,
                contentDescription = stringResource(R.string.cd_post_photo),
                placeholderIconSize = 64.dp,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.48f)),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
            ) {
                if (post.isResolved) {
                    ResolvedTag(elevated = true)
                } else {
                    StatusTag(status = post.status, elevated = true)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ContentPadding.dp),
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = post.name,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.ink,
            )
            Text(
                text = seenLine(post),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSoft,
                modifier = Modifier.padding(top = 4.dp),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.InfoGridGap.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                InfoCell(
                    label = stringResource(R.string.detail_field_breed),
                    value = post.breed.ifBlank { "—" },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                InfoCell(
                    label = stringResource(R.string.detail_field_status),
                    value = statusLabel(post.status),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
            Spacer(modifier = Modifier.height(Dimens.InfoGridGap.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.InfoGridGap.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                InfoCell(
                    label = stringResource(R.string.detail_field_marks),
                    value = post.marks.ifBlank { "—" },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                InfoCell(
                    label = stringResource(R.string.detail_field_author),
                    value = author.ifBlank { "—" },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = post.description.ifBlank {
                    stringResource(R.string.detail_no_description)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.ink,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun seenLine(post: Post): String {
    val context = LocalContext.current
    val district = stringResource(post.district.labelRes())
    val location = if (post.address.isBlank()) district else "$district, ${post.address}"
    val seenAt = post.lastSeenAt ?: post.createdAt
    val seen = RelativeTime.formatWithClock(context, seenAt)
    val seenPart = stringResource(R.string.detail_seen, seen)
    return "$location · $seenPart"
}

@Composable
private fun InfoCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = Dimens.InfoCellHeight.dp)
            .clip(RoundedCornerShape(Dimens.InfoCellRadius.dp))
            .background(colors.bg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSoft,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = colors.ink,
        )
    }
}
