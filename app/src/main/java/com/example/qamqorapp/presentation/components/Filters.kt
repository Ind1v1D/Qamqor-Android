package com.example.qamqorapp.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.District
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.domain.model.Species
import com.example.qamqorapp.presentation.feed.FeedFilters
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors

@Composable
fun FilterButton(
    activeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val hasActive = activeCount > 0
    val cd = stringResource(R.string.cd_open_filters)
    val shape = RoundedCornerShape(Dimens.InputRadius.dp)

    Box(
        modifier = modifier
            .size(Dimens.InputHeight.dp)
            .semantics { contentDescription = cd },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(Dimens.InputHeight.dp)
                .clip(shape)
                .background(if (hasActive) colors.pine else colors.panel)
                .border(
                    width = 1.dp,
                    color = if (hasActive) colors.pine else colors.line,
                    shape = shape,
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_filter_tune),
                contentDescription = null,
                tint = if (hasActive) Color.White else colors.ink,
                modifier = Modifier.size(21.dp),
            )
        }

        if (hasActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(colors.amber)
                    .border(1.5.dp, colors.bg, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = activeCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
fun ActiveFiltersRow(
    filters: FeedFilters,
    onClearStatus: () -> Unit,
    onClearSpecies: () -> Unit,
    onClearDistrict: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    AnimatedVisibility(visible = filters.isActive, modifier = modifier) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            contentPadding = PaddingValues(horizontal = Dimens.ContentPadding.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            filters.status?.let { status ->
                item(key = "active_status") {
                    RemovableFilterPill(
                        label = statusLabel(status),
                        onRemove = onClearStatus,
                    )
                }
            }
            filters.species?.let { species ->
                item(key = "active_species") {
                    RemovableFilterPill(
                        label = speciesLabel(species),
                        onRemove = onClearSpecies,
                    )
                }
            }
            filters.district?.let { district ->
                item(key = "active_district") {
                    RemovableFilterPill(
                        label = stringResource(district.labelRes()),
                        onRemove = onClearDistrict,
                    )
                }
            }
            item(key = "reset_all") {
                TextButton(
                    onClick = onClearAll,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.filters_reset),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (colors.isDark) colors.amber else colors.pine,
                    )
                }
            }
        }
    }
}

@Composable
private fun RemovableFilterPill(
    label: String,
    onRemove: () -> Unit,
) {
    val colors = LocalQamqorColors.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(colors.amberSoft)
            .border(1.dp, colors.amber.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
            .clickable(onClick = onRemove)
            .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.adoptInk,
        )
        Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = stringResource(R.string.filters_reset),
            tint = colors.adoptInk,
            modifier = Modifier.size(14.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FeedFilterSheet(
    initialFilters: FeedFilters,
    onApply: (FeedFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalQamqorColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(initialFilters) { mutableStateOf(initialFilters) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.panel,
        contentColor = colors.ink,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Dimens.ContentPadding.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.filters_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink,
                )
                if (draft.isActive) {
                    TextButton(onClick = { draft = FeedFilters() }) {
                        Text(
                            text = stringResource(R.string.filters_reset),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (colors.isDark) colors.amber else colors.pine,
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = colors.line,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Status section
                FilterSection(title = stringResource(R.string.filters_status)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterOptionChip(
                            label = stringResource(R.string.seg_all),
                            selected = draft.status == null,
                            onClick = { draft = draft.copy(status = null) },
                        )
                        PostStatus.entries.forEach { status ->
                            FilterOptionChip(
                                label = statusLabel(status),
                                selected = draft.status == status,
                                onClick = {
                                    draft = draft.copy(
                                        status = if (draft.status == status) null else status,
                                    )
                                },
                            )
                        }
                    }
                }

                // Species section
                FilterSection(title = stringResource(R.string.filters_species)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterOptionChip(
                            label = stringResource(R.string.seg_all),
                            selected = draft.species == null,
                            onClick = { draft = draft.copy(species = null) },
                        )
                        Species.entries.forEach { species ->
                            FilterOptionChip(
                                label = speciesLabel(species),
                                selected = draft.species == species,
                                iconRes = speciesIconRes(species),
                                onClick = {
                                    draft = draft.copy(
                                        species = if (draft.species == species) null else species,
                                    )
                                },
                            )
                        }
                    }
                }

                // District section
                FilterSection(title = stringResource(R.string.filters_district)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterOptionChip(
                            label = stringResource(R.string.filters_all_districts),
                            selected = draft.district == null,
                            onClick = { draft = draft.copy(district = null) },
                        )
                        District.entries.forEach { district ->
                            FilterOptionChip(
                                label = stringResource(district.labelRes()),
                                selected = draft.district == district,
                                onClick = {
                                    draft = draft.copy(
                                        district = if (draft.district == district) null else district,
                                    )
                                },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onApply(draft)
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.pine,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(Dimens.SubmitButton.dp),
            ) {
                Text(
                    text = stringResource(R.string.filters_apply),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = LocalQamqorColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkSoft,
        )
        content()
    }
}

@Composable
private fun FilterOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    @DrawableRes iconRes: Int? = null,
) {
    val colors = LocalQamqorColors.current
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .background(if (selected) colors.pine else colors.bg)
            .border(
                width = 1.dp,
                color = if (selected) colors.pine else colors.line,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = if (selected) Color.White else colors.inkSoft,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else colors.ink,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}
