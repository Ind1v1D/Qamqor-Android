package com.example.qamqorapp.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qamqorapp.R
import com.example.qamqorapp.domain.model.Post
import com.example.qamqorapp.domain.model.PostStatus
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors
import com.example.qamqorapp.util.RelativeTime

@Composable
fun StatusTag(status: PostStatus, modifier: Modifier = Modifier) {
    val colors = LocalQamqorColors.current
    val background = when (status) {
        PostStatus.LOST -> colors.dangerSoft
        PostStatus.FOUND -> colors.blueSoft
        PostStatus.ADOPT -> colors.amberSoft
    }
    val foreground = when (status) {
        PostStatus.LOST -> colors.lostInk
        PostStatus.FOUND -> colors.foundInk
        PostStatus.ADOPT -> colors.adoptInk
    }

    TagChip(
        text = statusLabel(status),
        background = background,
        foreground = foreground,
        modifier = modifier,
    )
}

@Composable
fun ResolvedTag(modifier: Modifier = Modifier) {
    val colors = LocalQamqorColors.current
    TagChip(
        text = stringResource(R.string.status_solved),
        background = colors.amberSoft,
        foreground = colors.adoptInk,
        modifier = modifier,
    )
}

@Composable
private fun TagChip(
    text: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(background, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(text = text, color = foreground, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun EmojiThumb(post: Post, size: Int, modifier: Modifier = Modifier) {
    val colors = LocalQamqorColors.current
    val emojiDescription = stringResource(R.string.cd_post_emoji)
    val background = when (post.status) {
        PostStatus.LOST -> colors.dangerSoft
        PostStatus.FOUND -> colors.blueSoft
        PostStatus.ADOPT -> colors.amberSoft
    }
    val emoji = post.emoji.ifBlank { "🐾" }

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .semantics { contentDescription = emojiDescription },
        contentAlignment = Alignment.Center,
    ) {
        Text(text = emoji, fontSize = (size / 2.6f).sp)
    }
}

@Composable
fun PostCard(
    post: Post,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.CardHeight.dp)
            .clip(RoundedCornerShape(Dimens.CardRadius.dp))
            .background(colors.panel)
            .border(1.dp, colors.line, RoundedCornerShape(Dimens.CardRadius.dp))
            .clickable(onClick = onClick)
            .animateContentSize()
            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        EmojiThumb(post, size = Dimens.CardThumb)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
        ) {
            if (post.isResolved) ResolvedTag() else StatusTag(post.status)
            Text(
                text = post.name,
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
            Text(
                text = districtAndTime(post),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        BookmarkButton(
            isFavorite = post.isFavorite,
            onClick = onToggleFavorite,
        )
    }
}

@Composable
fun BookmarkButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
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
        if (isFavorite) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = colors.amber,
                modifier = Modifier.size(22.dp),
            )
        } else {
            StarOutlineIcon(tint = colors.inkSoft, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun districtAndTime(post: Post): String {
    val context = LocalContext.current
    val district = stringResource(post.district.labelRes())
    val time = RelativeTime.format(context, post.createdAt)
    return if (time.isEmpty()) district else "$district · $time"
}
