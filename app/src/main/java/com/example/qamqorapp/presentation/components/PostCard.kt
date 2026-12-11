package com.example.qamqorapp.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import com.example.qamqorapp.util.RelativeTime

@Composable
fun StatusTag(
    status: PostStatus,
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
) {
    val colors = LocalQamqorColors.current
    val background = when {
        elevated -> when (status) {
            PostStatus.LOST -> Color(0xFFD64531)
            PostStatus.FOUND -> Color(0xFF2D7A5E)
            PostStatus.ADOPT -> Color(0xFFC98622)
        }
        status == PostStatus.LOST -> colors.dangerSoft
        status == PostStatus.FOUND -> colors.blueSoft
        else -> colors.amberSoft
    }
    val foreground = when {
        elevated -> Color.White
        status == PostStatus.LOST -> colors.lostInk
        status == PostStatus.FOUND -> colors.foundInk
        else -> colors.adoptInk
    }

    TagChip(
        text = statusLabel(status),
        background = background,
        foreground = foreground,
        showDot = elevated,
        modifier = modifier,
    )
}

@Composable
fun ResolvedTag(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
) {
    val colors = LocalQamqorColors.current
    TagChip(
        text = stringResource(R.string.status_solved),
        background = if (elevated) Color(0xFF5A655C) else colors.amberSoft,
        foreground = if (elevated) Color.White else colors.adoptInk,
        showDot = elevated,
        modifier = modifier,
    )
}

@Composable
private fun TagChip(
    text: String,
    background: Color,
    foreground: Color,
    showDot: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(background, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(foreground.copy(alpha = 0.9f)),
            )
        }
        Text(
            text = text,
            color = foreground,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostCard(
    post: Post,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val context = LocalContext.current
    val districtLabel = stringResource(post.district.labelRes())
    val locationText = if (post.address.isBlank()) districtLabel else "$districtLabel, ${post.address}"
    val timeLabel = RelativeTime.format(context, post.createdAt)
    val subtitleMeta = listOf(post.breed, post.marks)
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    val cardShape = RoundedCornerShape(18.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(cardShape)
            .clickable(onClick = onClick),
        shape = cardShape,
        color = colors.panel,
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Photo header with floating status & bookmark badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(192.dp),
            ) {
                PostPhoto(
                    photoUri = post.photoUri,
                    species = post.species,
                    status = post.status,
                    contentDescription = stringResource(R.string.cd_post_photo),
                    modifier = Modifier.fillMaxSize(),
                )

                // Top subtle scrim for crisp contrast on badges
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.36f), Color.Transparent),
                            ),
                        ),
                )

                // Bottom subtle scrim for species badge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f)),
                            ),
                        ),
                )

                // Status pill at top-start
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                ) {
                    if (post.isResolved) {
                        ResolvedTag(elevated = true)
                    } else {
                        StatusTag(status = post.status, elevated = true)
                    }
                }

                // Favorite button at top-end
                BookmarkButton(
                    isFavorite = post.isFavorite,
                    onClick = onToggleFavorite,
                    elevated = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                )

                // Species chip at bottom-start
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.52f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        painter = painterResource(id = speciesIconRes(post.species)),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = speciesSingularLabel(post.species),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = Color.White,
                    )
                }
            }

            // Full untruncated textual details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = post.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        lineHeight = 23.sp,
                    ),
                    color = colors.ink,
                )

                if (subtitleMeta.isNotBlank()) {
                    Text(
                        text = subtitleMeta,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (colors.isDark) colors.amber else colors.pine,
                    )
                }

                if (post.description.isNotBlank()) {
                    Text(
                        text = post.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                        ),
                        color = colors.inkSoft,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                HorizontalDivider(color = colors.line.copy(alpha = 0.7f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(2.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_location_pin),
                            contentDescription = null,
                            tint = colors.pine,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = locationText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = colors.ink,
                        )
                    }

                    if (timeLabel.isNotEmpty()) {
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSoft,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarkButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
) {
    val colors = LocalQamqorColors.current
    val cd = stringResource(
        if (isFavorite) R.string.cd_remove_bookmark else R.string.cd_bookmark,
    )

    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(Dimens.TouchTarget.dp)
            .semantics { contentDescription = cd },
    ) {
        Box(
            modifier = if (elevated) {
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.42f))
            } else {
                Modifier.size(36.dp)
            },
            contentAlignment = Alignment.Center,
        ) {
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = colors.amber,
                    modifier = Modifier.size(21.dp),
                )
            } else {
                StarOutlineIcon(
                    tint = if (elevated) Color.White else colors.inkSoft,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}
