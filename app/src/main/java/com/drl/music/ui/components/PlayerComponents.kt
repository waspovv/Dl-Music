package com.drl.music.ui.components

import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.drl.music.model.Track
import com.drl.music.ui.theme.*
import java.util.Locale

fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", min, sec)
}

@Composable
fun NeonAlbumArt(
    albumArtUri: Uri?,
    size: Dp,
    cornerRadius: Dp = 14.dp,
    glowBorder: Boolean = true,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderMod = if (glowBorder) {
        Modifier.border(
            width = 1.dp,
            brush = Brush.linearGradient(listOf(NeonCyan.copy(0.6f), NeonPurple.copy(0.6f))),
            shape = shape
        )
    } else Modifier

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF141833), Color(0xFF230B38))
                )
            )
            .then(borderMod),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = albumArtUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            error = {
                Icon(
                    imageVector = Icons.Rounded.Album,
                    contentDescription = null,
                    tint = NeonCyan.copy(alpha = 0.75f),
                    modifier = Modifier.size(size * 0.52f)
                )
            },
            loading = {
                Icon(
                    imageVector = Icons.Rounded.Album,
                    contentDescription = null,
                    tint = NeonPurple.copy(alpha = 0.5f),
                    modifier = Modifier.size(size * 0.52f)
                )
            }
        )
    }
}

@Composable
fun CyberVisualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eq_bars")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(340, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(290, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b3"
    )

    val heights = if (isPlaying) listOf(bar1, bar2, bar3) else listOf(0.25f, 0.45f, 0.3f)

    Row(
        modifier = modifier.height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        heights.forEachIndexed { idx, ratio ->
            val color = if (idx == 1) NeonPurple else NeonCyan
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .fillMaxHeight(ratio)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun CyberTrackItem(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (isCurrent) {
        Brush.horizontalGradient(
            listOf(NeonCyan.copy(alpha = 0.16f), NeonPurple.copy(alpha = 0.14f))
        )
    } else {
        Brush.horizontalGradient(
            listOf(SpaceCardGlass, SpaceCardGlass)
        )
    }

    val borderColor = if (isCurrent) NeonCyan.copy(alpha = 0.7f) else SpaceBorder

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NeonAlbumArt(
            albumArtUri = track.albumArtUri,
            size = 50.dp,
            cornerRadius = 12.dp,
            glowBorder = isCurrent
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = if (isCurrent) NeonCyan else TextPrimary,
                fontSize = 15.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${track.artist} • ${formatDuration(track.durationMs)}",
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isCurrent) {
            Spacer(modifier = Modifier.width(8.dp))
            CyberVisualizerBars(isPlaying = isPlaying)
        }

        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) NeonPink else TextSecondary
            )
        }
    }
}
