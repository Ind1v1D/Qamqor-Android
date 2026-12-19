package com.example.qamqorapp.presentation.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.qamqorapp.R
import com.example.qamqorapp.presentation.components.StarOutlineIcon
import com.example.qamqorapp.presentation.theme.Dimens
import com.example.qamqorapp.presentation.theme.LocalQamqorColors

object Routes {
    const val SETUP = "setup"
    const val FEED = "feed"
    const val FAVORITES = "favorites"
    const val FACTS = "facts"
    const val PROFILE = "profile"
    const val CREATE = "create"
    const val EDIT = "edit/{postId}"
    const val DETAIL = "detail/{postId}"
    const val MY_POST = "mypost/{postId}"

    fun detail(postId: Long) = "detail/$postId"
    fun myPost(postId: String) = "mypost/$postId"
    fun edit(postId: String) = "edit/$postId"
}

private val FloatingBarBottomMargin = 10.dp
private val FloatingBarHorizontalMargin = 16.dp

/**
 * Total vertical space occupied by the floating pill nav bar (excluding the system
 * navigation bar inset, which inner Scaffolds handle or which callers can add).
 */
fun floatingBottomBarHeight(): Dp = Dimens.BottomBar.dp + FloatingBarBottomMargin + 12.dp

/**
 * Full bottom clearance including the system navigation bar inset.
 */
@Composable
fun floatingBottomBarClearance(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
        Dimens.BottomBar.dp + FloatingBarBottomMargin

private class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: @Composable (tint: Color, modifier: Modifier) -> Unit,
)

private val tabs = listOf(
    TopLevelTab(Routes.FEED, R.string.tab_feed, Icons.Filled.Home) { tint, m ->
        Icon(Icons.Filled.Home, contentDescription = null, tint = tint, modifier = m)
    },
    TopLevelTab(Routes.FAVORITES, R.string.tab_favorites, Icons.Filled.Star) { tint, m ->
        StarOutlineIcon(tint = tint, modifier = m)
    },
    TopLevelTab(Routes.FACTS, R.string.tab_facts, Icons.Filled.Info) { tint, m ->
        Icon(Icons.Filled.Info, contentDescription = null, tint = tint, modifier = m)
    },
    TopLevelTab(Routes.PROFILE, R.string.tab_profile, Icons.Filled.Person) { tint, m ->
        Icon(Icons.Filled.Person, contentDescription = null, tint = tint, modifier = m)
    },
)

fun shouldShowBottomBar(route: String?): Boolean =
    route == Routes.FEED ||
        route == Routes.FAVORITES ||
        route == Routes.FACTS ||
        route == Routes.PROFILE

@Composable
fun QamqorBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalQamqorColors.current
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val containerColor = colors.panel.copy(alpha = if (colors.isDark) 0.92f else 0.94f)
    val borderColor = colors.line.copy(alpha = if (colors.isDark) 0.9f else 0.85f)
    val shadowColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.16f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = FloatingBarHorizontalMargin,
                end = FloatingBarHorizontalMargin,
                bottom = bottomInset + FloatingBarBottomMargin,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.BottomBar.dp)
                .shadow(
                    elevation = if (colors.isDark) 14.dp else 10.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = shadowColor,
                    spotColor = shadowColor,
                )
                .clip(CircleShape)
                .background(containerColor)
                .border(1.dp, borderColor, CircleShape)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val tint by animateColorAsState(
                    targetValue = if (selected) colors.pine else colors.inkSoft,
                    animationSpec = tween(durationMillis = 180),
                    label = "tabTint",
                )
                val pillColor by animateColorAsState(
                    targetValue = if (selected) {
                        colors.pine.copy(alpha = if (colors.isDark) 0.22f else 0.13f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(durationMillis = 200),
                    label = "tabPill",
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.06f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "tabIconScale",
                )
                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(pillColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(
                                bounded = true,
                                color = colors.pine.copy(alpha = 0.24f),
                            ),
                            onClick = { onNavigate(tab.route) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val iconModifier = Modifier
                        .size(21.dp)
                        .scale(iconScale)
                    if (selected) {
                        Icon(
                            imageVector = tab.selectedIcon,
                            contentDescription = null,
                            tint = tint,
                            modifier = iconModifier,
                        )
                    } else {
                        tab.unselectedIcon(tint, iconModifier)
                    }
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}
