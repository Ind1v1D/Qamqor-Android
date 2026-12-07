package com.example.qamqorapp.presentation.facts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.PetFact
import com.example.qamqorapp.presentation.components.EmptyState
import com.example.qamqorapp.presentation.components.ErrorState
import com.example.qamqorapp.presentation.components.LoadingState
import com.example.qamqorapp.presentation.components.QamqorTopBar
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import org.koin.androidx.compose.koinViewModel

@Composable
fun PetFactsRoute(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<PetFactsViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PetFactsScreen(
        uiState = uiState,
        onRetry = viewModel::loadFacts,
        modifier = modifier,
    )
}

@Composable
fun PetFactsScreen(
    uiState: PetFactsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        topBar = {
            QamqorTopBar(
                title = stringResource(R.string.facts_title),
                subtitle = stringResource(R.string.facts_subtitle),
                actions = {
                    IconButton(
                        onClick = onRetry,
                        modifier = Modifier.size(Dimens.TouchTarget.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.retry),
                            tint = Color.White,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            AnimatedVisibility(visible = uiState is PetFactsUiState.Success && uiState.isFromCache) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.amberSoft)
                        .padding(horizontal = Dimens.ContentPadding.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.facts_cached_banner),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.adoptInk,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onRetry) {
                        Text(
                            text = stringResource(R.string.retry),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (colors.isDark) colors.amber else colors.pine,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when (uiState) {
                    PetFactsUiState.Loading -> LoadingState()

                    PetFactsUiState.Empty -> EmptyState(
                        icon = Icons.Filled.Info,
                        title = stringResource(R.string.facts_empty_title),
                        body = stringResource(R.string.facts_empty_body),
                        actionLabel = stringResource(R.string.retry),
                        onAction = onRetry,
                    )

                    is PetFactsUiState.Success -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(Dimens.ContentPadding.dp),
                        verticalArrangement = Arrangement.spacedBy(Dimens.CardSpacing.dp),
                    ) {
                        items(uiState.facts, key = { it.id }) { fact ->
                            PetFactCard(fact)
                        }
                    }

                    is PetFactsUiState.Error -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        ErrorState(
                            message = uiState.message.ifBlank {
                                stringResource(R.string.facts_offline_error)
                            },
                            onRetry = onRetry,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PetFactCard(fact: PetFact) {
    val colors = LocalQamqorColors.current
    val shape = RoundedCornerShape(Dimens.CardRadius.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.panel)
            .border(1.dp, colors.line, shape)
            .animateContentSize()
            .padding(Dimens.ContentPadding.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = fact.emoji,
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = fact.text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
    }
}
