package com.example.qamqorapp.presentation.facts

import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.PetFact
import com.example.qamqorapp.domain.model.PetFactCategory
import com.example.qamqorapp.presentation.components.EmptyState
import com.example.qamqorapp.presentation.components.ErrorState
import com.example.qamqorapp.presentation.components.LoadingState
import com.example.qamqorapp.presentation.components.QamqorTopBar
import com.example.qamqorapp.presentation.navigation.floatingBottomBarClearance
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import org.koin.androidx.compose.koinViewModel
import kotlin.random.Random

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
    val context = LocalContext.current
    val shareChooserTitle = stringResource(R.string.facts_share_chooser)

    var selectedCategory by rememberSaveable { mutableStateOf<PetFactCategory?>(null) }
    var spotlightIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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

                    is PetFactsUiState.Success -> {
                        val allFacts = uiState.facts
                        val filteredFacts = remember(allFacts, selectedCategory) {
                            if (selectedCategory == null) {
                                allFacts
                            } else {
                                allFacts.filter { it.category == selectedCategory }
                            }
                        }
                        val safeIndex = if (filteredFacts.isEmpty()) 0 else spotlightIndex.coerceIn(0, filteredFacts.lastIndex)
                        val featuredFact = filteredFacts.getOrNull(safeIndex)
                        val catCount = remember(allFacts) { allFacts.count { it.category == PetFactCategory.CAT } }
                        val dogCount = remember(allFacts) { allFacts.count { it.category == PetFactCategory.DOG } }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = 14.dp,
                                bottom = floatingBottomBarClearance() + 24.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            item(key = "category_filters") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = Dimens.ContentPadding.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    item(key = "all") {
                                        CategoryPill(
                                            label = stringResource(R.string.facts_filter_all),
                                            count = allFacts.size,
                                            iconRes = R.drawable.ic_stat_paw,
                                            selected = selectedCategory == null,
                                            onClick = {
                                                selectedCategory = null
                                                spotlightIndex = 0
                                            },
                                        )
                                    }
                                    if (catCount > 0) {
                                        item(key = "cats") {
                                            CategoryPill(
                                                label = stringResource(R.string.facts_cat_label),
                                                count = catCount,
                                                iconRes = R.drawable.ic_pet_cat,
                                                selected = selectedCategory == PetFactCategory.CAT,
                                                onClick = {
                                                    selectedCategory = PetFactCategory.CAT
                                                    spotlightIndex = 0
                                                },
                                            )
                                        }
                                    }
                                    if (dogCount > 0) {
                                        item(key = "dogs") {
                                            CategoryPill(
                                                label = stringResource(R.string.facts_dog_label),
                                                count = dogCount,
                                                iconRes = R.drawable.ic_pet_dog,
                                                selected = selectedCategory == PetFactCategory.DOG,
                                                onClick = {
                                                    selectedCategory = PetFactCategory.DOG
                                                    spotlightIndex = 0
                                                },
                                            )
                                        }
                                    }
                                }
                            }

                            if (featuredFact != null) {
                                item(key = "spotlight_hero") {
                                    FactSpotlightCard(
                                        fact = featuredFact,
                                        index = safeIndex,
                                        total = filteredFacts.size,
                                        onNext = {
                                            if (filteredFacts.size > 1) {
                                                spotlightIndex = (safeIndex + 1) % filteredFacts.size
                                            }
                                        },
                                        onShuffle = {
                                            if (filteredFacts.size > 1) {
                                                var next = Random.nextInt(filteredFacts.size)
                                                if (next == safeIndex) {
                                                    next = (safeIndex + 1) % filteredFacts.size
                                                }
                                                spotlightIndex = next
                                            }
                                        },
                                        onShare = {
                                            shareFact(context, featuredFact.text, shareChooserTitle)
                                        },
                                        modifier = Modifier.padding(horizontal = Dimens.ContentPadding.dp),
                                    )
                                }
                            }

                            item(key = "all_facts_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Dimens.ContentPadding.dp)
                                        .padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(R.string.facts_all_section),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.ink,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(colors.amberSoft)
                                            .padding(horizontal = 10.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = filteredFacts.size.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.adoptInk,
                                        )
                                    }
                                }
                            }

                            itemsIndexed(
                                items = filteredFacts,
                                key = { _, item -> item.id },
                            ) { index, fact ->
                                EditorialFactCard(
                                    fact = fact,
                                    number = index + 1,
                                    isFeatured = index == safeIndex,
                                    onClick = { spotlightIndex = index },
                                    onShare = { shareFact(context, fact.text, shareChooserTitle) },
                                    modifier = Modifier.padding(horizontal = Dimens.ContentPadding.dp),
                                )
                            }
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
private fun CategoryPill(
    label: String,
    count: Int,
    @DrawableRes iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalQamqorColors.current
    val shape = RoundedCornerShape(999.dp)

    Row(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) colors.pine else colors.panel)
            .border(
                width = 1.dp,
                color = if (selected) colors.pine else colors.line,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = if (selected) Color.White else colors.pine,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else colors.ink,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(
                    if (selected) Color.White.copy(alpha = 0.22f) else colors.bg,
                )
                .padding(horizontal = 6.dp, vertical = 1.dp),
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else colors.inkSoft,
            )
        }
    }
}

@Composable
private fun FactSpotlightCard(
    fact: PetFact,
    index: Int,
    total: Int,
    onNext: () -> Unit,
    onShuffle: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val shape = RoundedCornerShape(24.dp)
    val categoryIcon = if (fact.category == PetFactCategory.DOG) {
        R.drawable.ic_pet_dog
    } else {
        R.drawable.ic_pet_cat
    }
    val categoryLabel = stringResource(
        if (fact.category == PetFactCategory.DOG) R.string.facts_dog_singular else R.string.facts_cat_singular,
    )
    val counterText = "%02d / %02d".format(index + 1, total)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        colors.pine,
                        colors.pine2,
                        Color(0xFF5D2614),
                    ),
                ),
            ),
    ) {
        // Subtle editorial geometric background motif
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color(0xFFD99A3B).copy(alpha = 0.20f),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.92f, size.height * 0.14f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.10f, size.height * 0.92f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.minDimension * 0.26f,
                center = Offset(size.width * 0.78f, size.height * 0.78f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top badges row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sparkle),
                        contentDescription = null,
                        tint = Color(0xFFFFD58A),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.facts_spotlight_badge),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp,
                        ),
                        color = Color.White,
                    )
                }

                Text(
                    text = counterText,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }

            // Animated editorial fact text
            AnimatedContent(
                targetState = fact,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 5 }) togetherWith
                        (fadeOut() + slideOutHorizontally { -it / 5 })
                },
                label = "spotlight_fact",
            ) { targetFact ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = categoryIcon),
                            contentDescription = null,
                            tint = Color(0xFFFFD58A),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFFE4B5),
                        )
                    }
                    Text(
                        text = targetFact.text,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 21.sp,
                            lineHeight = 29.sp,
                        ),
                        color = Color.White,
                    )
                }
            }

            // Interactive bottom actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .clickable(onClick = onNext)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.facts_next),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.pine2,
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_forward),
                        contentDescription = null,
                        tint = colors.pine2,
                        modifier = Modifier.size(16.dp),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpotlightIconButton(
                        iconRes = R.drawable.ic_shuffle,
                        contentDescription = stringResource(R.string.facts_shuffle),
                        onClick = onShuffle,
                    )
                    SpotlightIconButton(
                        iconRes = R.drawable.ic_share,
                        contentDescription = stringResource(R.string.facts_share),
                        onClick = onShare,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotlightIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun EditorialFactCard(
    fact: PetFact,
    number: Int,
    isFeatured: Boolean,
    onClick: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val shape = RoundedCornerShape(16.dp)
    val isDog = fact.category == PetFactCategory.DOG
    val accentColor = if (isDog) colors.pine else colors.amber
    val softAccent = if (isDog) colors.dangerSoft else colors.amberSoft
    val iconTint = if (isDog) colors.lostInk else colors.adoptInk
    val iconRes = if (isDog) R.drawable.ic_pet_dog else R.drawable.ic_pet_cat
    val categoryLabel = stringResource(
        if (isDog) R.string.facts_dog_singular else R.string.facts_cat_singular,
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = colors.panel,
        border = BorderStroke(
            width = if (isFeatured) 1.5.dp else 1.dp,
            color = if (isFeatured) accentColor else colors.line,
        ),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // Left vertical accent stripe
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentColor),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(softAccent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(id = iconRes),
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = iconTint,
                        )
                        Text(
                            text = "#%02d".format(number),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSoft,
                        )
                    }

                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_share),
                            contentDescription = stringResource(R.string.facts_share),
                            tint = colors.inkSoft,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Text(
                    text = fact.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 22.sp,
                    ),
                    color = colors.ink,
                )
            }
        }
    }
}

private fun shareFact(context: Context, factText: String, chooserTitle: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "$factText — Qamqor")
    }
    runCatching {
        context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
    }
}
