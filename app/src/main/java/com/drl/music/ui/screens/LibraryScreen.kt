package com.drl.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drl.music.model.LibraryTab
import com.drl.music.model.Track
import com.drl.music.ui.components.CyberTrackItem
import com.drl.music.ui.theme.*

@Composable
fun LibraryScreen(
    tracks: List<Track>,
    favoriteIds: Set<Long>,
    selectedTab: LibraryTab,
    currentTrack: Track?,
    isPlaying: Boolean,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onSelectTab: (LibraryTab) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onShuffleAll: (List<Track>) -> Unit,
    onToggleFavorite: (Long) -> Unit
) {
    var selectedGroupFilter by remember(selectedTab) { mutableStateOf<String?>(null) }

    val displayedTracks = remember(tracks, favoriteIds, selectedTab, selectedGroupFilter) {
        when (selectedTab) {
            LibraryTab.ALL -> tracks
            LibraryTab.FAVORITES -> tracks.filter { favoriteIds.contains(it.id) }
            LibraryTab.ARTISTS -> if (selectedGroupFilter != null) tracks.filter { it.artist == selectedGroupFilter } else emptyList()
            LibraryTab.ALBUMS -> if (selectedGroupFilter != null) tracks.filter { it.album == selectedGroupFilter } else emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "DRL MUSIC",
                    color = NeonCyan,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "${tracks.size} треков в космосе",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }

            if (tracks.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { onPlayTrack(tracks.first(), tracks) },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonCyan.copy(alpha = 0.18f))
                            .border(1.dp, NeonCyan.copy(0.6f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play All", tint = NeonCyan)
                    }
                    IconButton(
                        onClick = { onShuffleAll(tracks) },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonPurple.copy(alpha = 0.22f))
                            .border(1.dp, NeonPurple.copy(0.6f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = NeonPurple)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LibraryTab.entries) { tab ->
                val isSelected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) Brush.horizontalGradient(listOf(NeonCyan, NeonPurple))
                            else Brush.horizontalGradient(listOf(SpaceCardGlass, SpaceCardGlass))
                        )
                        .border(
                            1.dp,
                            if (isSelected) Color.Transparent else SpaceBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tab.title,
                        color = if (isSelected) SpaceBlack else TextPrimary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!hasPermission) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Нужен доступ к аудиофайлам", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = SpaceBlack)
                    ) {
                        Text("Разрешить доступ", fontWeight = FontWeight.Bold)
                    }
                }
            }
            return@Column
        }

        if ((selectedTab == LibraryTab.ARTISTS || selectedTab == LibraryTab.ALBUMS) && selectedGroupFilter == null) {
            val groups = remember(tracks, selectedTab) {
                if (selectedTab == LibraryTab.ARTISTS) {
                    tracks.groupBy { it.artist }.map { it.key to it.value.size }.sortedBy { it.first }
                } else {
                    tracks.groupBy { it.album }.map { it.key to it.value.size }.sortedBy { it.first }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 160.dp)
            ) {
                items(groups) { (name, count) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SpaceCardGlass)
                            .border(1.dp, SpaceBorder, RoundedCornerShape(16.dp))
                            .clickable { selectedGroupFilter = name }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selectedTab == LibraryTab.ARTISTS) Icons.Rounded.Person else Icons.Rounded.Album,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text("$count треков", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            if (selectedGroupFilter != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedGroupFilter ?: "",
                        color = NeonPurple,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    TextButton(onClick = { selectedGroupFilter = null }) {
                        Text("← Назад", color = NeonCyan)
                    }
                }
            }

            if (displayedTracks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (selectedTab == LibraryTab.FAVORITES) "В избранном пока пусто" else "Музыка не найдена",
                        color = TextSecondary,
                        fontSize = 15.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 160.dp)
                ) {
                    items(displayedTracks, key = { it.id }) { track ->
                        CyberTrackItem(
                            track = track,
                            isCurrent = currentTrack?.id == track.id,
                            isPlaying = isPlaying,
                            isFavorite = favoriteIds.contains(track.id),
                            onClick = { onPlayTrack(track, displayedTracks) },
                            onToggleFavorite = { onToggleFavorite(track.id) }
                        )
                    }
                }
            }
        }
    }
}
