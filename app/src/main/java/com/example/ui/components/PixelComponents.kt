package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.TrackEntity
import com.example.data.model.TrackSourceType
import com.example.ui.theme.NeutralCoverBg
import com.example.ui.theme.NeutralCoverCenter
import com.example.ui.theme.NeutralCoverRing
import com.example.ui.theme.PixelBadgeTextStyle
import com.example.ui.theme.PixelCoral
import com.example.ui.theme.PixelCyan
import com.example.ui.theme.PixelCyanLight
import com.example.ui.theme.PixelInk
import com.example.ui.theme.PixelMint
import com.example.ui.theme.PixelMintLight
import com.example.ui.theme.PixelMutedText
import com.example.ui.theme.PixelSurfaceCard
import com.example.ui.theme.PixelTimerTextStyle
import com.example.ui.theme.PixelYellow
import com.example.ui.theme.PixelYellowLight
import java.io.File
import kotlin.math.sin

@Composable
fun PixelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PixelSurfaceCard,
    shadowColor: Color = PixelInk,
    borderColor: Color = PixelInk,
    shadowOffset: Dp = 4.dp,
    borderWidth: Dp = 2.dp,
    shape: Shape = RoundedCornerShape(10.dp),
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedOffset by animateDpAsState(
        targetValue = if (isPressed && onClick != null) 1.dp else shadowOffset,
        animationSpec = spring(),
        label = "pixel_card_press"
    )
    val translation = shadowOffset - animatedOffset

    Box(modifier = modifier.padding(end = shadowOffset, bottom = shadowOffset)) {
        // Hard pixel drop shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(shadowColor)
        )
        // Main card face
        val clickMod = if (onClick != null) {
            Modifier.clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = translation, y = translation)
                .clip(shape)
                .background(containerColor)
                .border(borderWidth, borderColor, shape)
                .then(clickMod)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = PixelCyan,
    contentColor: Color = PixelSurfaceCard,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shadowOffset = 3.dp
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) 2.dp else 0.dp,
        animationSpec = spring(),
        label = "pixel_btn_press"
    )
    val shape = RoundedCornerShape(8.dp)
    val effectiveBg = if (enabled) containerColor else containerColor.copy(alpha = 0.45f)

    Box(modifier = modifier.padding(end = shadowOffset, bottom = shadowOffset)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(PixelInk)
        )
        Row(
            modifier = Modifier
                .offset(x = pressOffset, y = pressOffset)
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(shape)
                .background(effectiveBg)
                .border(2.dp, PixelInk, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PixelIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PixelSurfaceCard,
    iconTint: Color = PixelInk,
    size: Dp = 48.dp
) {
    val shape = RoundedCornerShape(8.dp)
    val shadowOffset = 3.dp
    Box(modifier = modifier.padding(end = shadowOffset, bottom = shadowOffset)) {
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(PixelInk)
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(containerColor)
                .border(2.dp, PixelInk, shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

@Composable
fun PixelBadge(
    text: String,
    containerColor: Color,
    contentColor: Color = PixelInk,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(1.5.dp, PixelInk, shape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = PixelBadgeTextStyle,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun PixelArtwork(
    track: TrackEntity?,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    isPlaying: Boolean = false
) {
    val shape = RoundedCornerShape(8.dp)
    val bundledId = resolveBundledCoverDrawable(track?.bundledCoverResName)
    val coverFile = track?.coverArtPath?.let { File(it) }?.takeIf { it.exists() }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(NeutralCoverBg)
            .border(2.dp, PixelInk, shape),
        contentAlignment = Alignment.Center
    ) {
        when {
            coverFile != null -> {
                AsyncImage(
                    model = coverFile,
                    contentDescription = stringResource(R.string.cd_album_art),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            bundledId != null -> {
                Image(
                    painter = painterResource(id = bundledId),
                    contentDescription = stringResource(R.string.cd_album_art),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                // Standard minimal vinyl/music cover without bright or childish colors
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = this.size.minDimension / 2f
                    drawCircle(
                        color = NeutralCoverRing,
                        radius = radius * 0.72f
                    )
                    drawCircle(
                        color = NeutralCoverBg,
                        radius = radius * 0.50f
                    )
                    drawCircle(
                        color = NeutralCoverRing,
                        radius = radius * 0.34f
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = stringResource(R.string.cd_album_art),
                    tint = NeutralCoverCenter,
                    modifier = Modifier.size(size * 0.42f)
                )
            }
        }

        if (isPlaying) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PixelInk.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                PixelEqualizerBars(
                    isPlaying = true,
                    barCount = 4,
                    modifier = Modifier
                        .size(size * 0.55f)
                )
            }
        }
    }
}

@Composable
fun PixelEqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 5
) {
    val transition = rememberInfiniteTransition(label = "pixel_eq")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_phase"
    )
    val barColors = listOf(PixelCyan, PixelCoral, PixelYellow, PixelMint, PixelCyan)

    Canvas(modifier = modifier) {
        val totalBars = barCount.coerceAtLeast(3)
        val gap = size.width * 0.08f
        val barWidth = (size.width - gap * (totalBars - 1)) / totalBars
        val blockCount = 6
        val blockGap = size.height * 0.06f
        val blockHeight = (size.height - blockGap * (blockCount - 1)) / blockCount

        for (i in 0 until totalBars) {
            val activeBlocks = if (isPlaying) {
                val wave = (sin(phase + i * 1.15f) + 1f) * 0.5f
                (2 + (wave * (blockCount - 1)).toInt()).coerceIn(1, blockCount)
            } else {
                1 + (i % 2)
            }
            val color = barColors[i % barColors.size]
            val x = i * (barWidth + gap)
            for (b in 0 until activeBlocks) {
                val y = size.height - (b + 1) * blockHeight - b * blockGap
                drawRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, blockHeight)
                )
            }
        }
    }
}

@Composable
fun OfflineModeTogglePill(
    offlineModeOnly: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val bgColor = if (offlineModeOnly) PixelMintLight else PixelSurfaceCard
    val dotColor = if (offlineModeOnly) PixelMint else PixelMutedText

    Row(
        modifier = modifier
            .testTag("offline_mode_toggle")
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(bgColor)
            .border(2.dp, PixelInk, shape)
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (offlineModeOnly) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
            contentDescription = stringResource(R.string.offline_mode_label),
            tint = dotColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.offline_mode_label),
            style = MaterialTheme.typography.labelMedium,
            color = PixelInk,
            maxLines = 1
        )
    }
}

@Composable
fun TrackRowCard(
    track: TrackEntity,
    isCurrentTrack: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOffline: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDeleteTrack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    PixelCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_card_${track.id}"),
        containerColor = if (isCurrentTrack) PixelCyanLight else PixelSurfaceCard,
        onClick = onPlayClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelArtwork(
                track = track,
                size = 54.dp,
                isPlaying = isCurrentTrack && isPlaying
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PixelInk,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = PixelMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatDurationMs(track.durationMs),
                        style = PixelTimerTextStyle,
                        color = PixelInk
                    )
                    if (track.sourceType == TrackSourceType.BUNDLED) {
                        PixelBadge(
                            text = stringResource(R.string.badge_bundled),
                            containerColor = PixelYellowLight
                        )
                    }
                    if (track.isOfflineAvailable) {
                        PixelBadge(
                            text = stringResource(R.string.badge_offline_ready),
                            containerColor = PixelMintLight
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("favorite_btn_${track.id}")
            ) {
                Icon(
                    imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorite),
                    tint = if (track.isFavorite) PixelCoral else PixelMutedText
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("track_menu_${track.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.add_to_playlist),
                        tint = PixelInk
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = PixelSurfaceCard
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.add_to_playlist), color = PixelInk) },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null, tint = PixelCyan)
                        },
                        onClick = {
                            menuExpanded = false
                            onAddToPlaylist()
                        }
                    )
                    if (track.sourceType == TrackSourceType.IMPORTED) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (track.isOfflineAvailable) {
                                        stringResource(R.string.remove_offline)
                                    } else {
                                        stringResource(R.string.save_offline)
                                    },
                                    color = PixelInk
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (track.isOfflineAvailable) Icons.Rounded.CloudDone else Icons.Outlined.CloudDownload,
                                    contentDescription = null,
                                    tint = PixelMint
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleOffline()
                            }
                        )
                        if (onDeleteTrack != null) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.delete_track), color = PixelCoral) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = PixelCoral)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteTrack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
