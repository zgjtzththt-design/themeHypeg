package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TrackEntity
import com.example.playback.PlaybackUiState
import com.example.ui.theme.PixelCreamSurface
import com.example.ui.theme.PixelCyanLight
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelMutedText
import com.example.ui.theme.PixelSkyBg

data class DockNavItem(
    val id: String,
    val label: String,
    val selected: Boolean,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun PixelBottomDock(
    navItems: List<DockNavItem>,
    currentTrack: TrackEntity?,
    playback: PlaybackUiState,
    onExpandPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(14.dp)
    val shadowOffset = 3.dp
    val selectedIndex = navItems.indexOfFirst { it.selected }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        PixelSkyBg.copy(alpha = 0.86f),
                        PixelSkyBg
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = shadowOffset, bottom = shadowOffset)
        ) {
            // Hard cartoon pixel drop shadow matching PixelCard
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .clip(dockShape)
                    .background(PixelInk)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(dockShape)
                    .background(PixelCreamSurface)
                    .border(2.dp, PixelInk, dockShape)
            ) {
                AnimatedVisibility(
                    visible = currentTrack != null,
                    enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
                ) {
                    if (currentTrack != null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            MiniPlayerContent(
                                track = currentTrack,
                                playback = playback,
                                onExpand = onExpandPlayer,
                                onTogglePlayPause = onTogglePlayPause,
                                onSkipNext = onSkipNext
                            )
                            HorizontalDivider(thickness = 2.dp, color = PixelInk)
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    val count = navItems.size.coerceAtLeast(1)
                    val gap = 4.dp
                    val tabWidth = (maxWidth - gap * (count - 1)) / count
                    val tabShape = RoundedCornerShape(10.dp)

                    if (selectedIndex >= 0) {
                        val indicatorX by animateDpAsState(
                            targetValue = (tabWidth + gap) * selectedIndex,
                            animationSpec = spring(
                                dampingRatio = 0.75f,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "dock_indicator_x"
                        )
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorX)
                                .width(tabWidth)
                                .height(54.dp)
                                .clip(tabShape)
                                .background(PixelCyanLight)
                                .border(1.5.dp, PixelInk, tabShape)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        navItems.forEach { item ->
                            PixelDockTabItem(
                                item = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PixelDockTabItem(
    item: DockNavItem,
    modifier: Modifier = Modifier
) {
    val tabShape = RoundedCornerShape(10.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val iconScale by animateFloatAsState(
        targetValue = if (item.selected) 1.14f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_icon_scale"
    )
    val tintColor by animateColorAsState(
        targetValue = if (item.selected) PixelInk else PixelMutedText,
        animationSpec = tween(durationMillis = 180),
        label = "dock_item_tint"
    )

    Column(
        modifier = modifier
            .testTag(item.testTag)
            .minimumInteractiveComponentSize()
            .height(54.dp)
            .clip(tabShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = item.onClick
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (item.selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint = tintColor,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Normal,
            color = tintColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
