package com.drl.music

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.drl.music.ui.components.FullPlayerSheet
import com.drl.music.ui.components.MiniPlayerBar
import com.drl.music.ui.components.NeonSpaceBackground
import com.drl.music.ui.screens.EqualizerScreen
import com.drl.music.ui.screens.LibraryScreen
import com.drl.music.ui.screens.SearchScreen
import com.drl.music.ui.theme.*
import com.drl.music.viewmodel.DrlPlayerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            DrlMusicTheme {
                DrlMusicApp()
            }
        }
    }
}

private enum class NavDestination(val label: String) {
    LIBRARY("Медиатека"),
    SEARCH("Поиск"),
    EQUALIZER("Эквалайзер")
}

@Composable
fun DrlMusicApp(viewModel: DrlPlayerViewModel = viewModel()) {
    val context = LocalContext.current
    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) viewModel.loadLocalMusic()
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.loadLocalMusic()
        } else {
            permissionLauncher.launch(audioPermission)
        }
    }

    var currentNav by remember { mutableStateOf(NavDestination.LIBRARY) }
    var isFullPlayerOpen by remember { mutableStateOf(false) }

    val allTracks by viewModel.allTracks.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val currentTrack by viewModel.currentTrack.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val isShuffle by viewModel.isShuffle.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val sleepTimerSec by viewModel.sleepTimerRemainingSec.collectAsState()

    val eqEnabled by viewModel.eqManager.isEnabled.collectAsState()
    val eqBands by viewModel.eqManager.bands.collectAsState()
    val bassStrength by viewModel.eqManager.bassStrength.collectAsState()
    val virtStrength by viewModel.eqManager.virtualizerStrength.collectAsState()
    val activePreset by viewModel.eqManager.activePresetName.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
    ) {
        NeonSpaceBackground(isPlaying = isPlaying)

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    currentTrack?.let { track ->
                        MiniPlayerBar(
                            track = track,
                            isPlaying = isPlaying,
                            positionMs = positionMs,
                            durationMs = durationMs,
                            onExpand = { isFullPlayerOpen = true },
                            onPlayPause = { viewModel.togglePlayPause() },
                            onNext = { viewModel.skipNext() }
                        )
                    }

                    NavigationBar(
                        containerColor = SpaceSurface.copy(alpha = 0.92f),
                        tonalElevation = 0.dp,
                        modifier = Modifier.border(
                            width = 0.5.dp,
                            color = SpaceBorder
                        )
                    ) {
                        NavDestination.entries.forEach { dest ->
                            val selected = currentNav == dest
                            val icon = when (dest) {
                                NavDestination.LIBRARY -> Icons.Rounded.LibraryMusic
                                NavDestination.SEARCH -> Icons.Rounded.Search
                                NavDestination.EQUALIZER -> Icons.Rounded.GraphicEq
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentNav = dest },
                                icon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = dest.label,
                                        tint = if (selected) NeonCyan else TextSecondary
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        color = if (selected) NeonCyan else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = NeonCyan.copy(alpha = 0.14f)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                when (currentNav) {
                    NavDestination.LIBRARY -> LibraryScreen(
                        tracks = allTracks,
                        favoriteIds = favoriteIds,
                        selectedTab = selectedTab,
                        currentTrack = currentTrack,
                        isPlaying = isPlaying,
                        hasPermission = hasPermission,
                        onRequestPermission = { permissionLauncher.launch(audioPermission) },
                        onSelectTab = { viewModel.selectTab(it) },
                        onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                        onShuffleAll = { list ->
                            if (list.isNotEmpty()) {
                                if (!isShuffle) viewModel.toggleShuffle()
                                viewModel.playTrack(list.random(), list)
                            }
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(it) }
                    )

                    NavDestination.SEARCH -> SearchScreen(
                        query = searchQuery,
                        results = searchResults,
                        currentTrack = currentTrack,
                        isPlaying = isPlaying,
                        favoriteIds = favoriteIds,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) }
                    )

                    NavDestination.EQUALIZER -> EqualizerScreen(
                        isEnabled = eqEnabled,
                        bands = eqBands,
                        bassStrength = bassStrength,
                        virtualizerStrength = virtStrength,
                        activePresetName = activePreset,
                        onToggleEnabled = { viewModel.eqManager.setEnabled(it) },
                        onSelectPreset = { viewModel.eqManager.applyPreset(it) },
                        onBandChange = { idx, lvl -> viewModel.eqManager.setBandLevel(idx, lvl) },
                        onBassChange = { viewModel.eqManager.setBassStrength(it) },
                        onVirtualizerChange = { viewModel.eqManager.setVirtualizerStrength(it) }
                    )
                }
            }
        }

        val activeTrack = currentTrack
        if (isFullPlayerOpen && activeTrack != null) {
            FullPlayerSheet(
                track = activeTrack,
                isPlaying = isPlaying,
                isFavorite = favoriteIds.contains(activeTrack.id),
                positionMs = positionMs,
                durationMs = durationMs,
                isShuffle = isShuffle,
                repeatMode = repeatMode,
                playbackSpeed = playbackSpeed,
                sleepTimerRemainingSec = sleepTimerSec,
                onDismiss = { isFullPlayerOpen = false },
                onPlayPause = { viewModel.togglePlayPause() },
                onNext = { viewModel.skipNext() },
                onPrevious = { viewModel.skipPrevious() },
                onSeekTo = { viewModel.seekTo(it) },
                onToggleFavorite = { viewModel.toggleFavorite(activeTrack.id) },
                onToggleShuffle = { viewModel.toggleShuffle() },
                onCycleRepeat = { viewModel.cycleRepeatMode() },
                onCycleSpeed = { viewModel.cyclePlaybackSpeed() },
                onSetSleepTimer = { viewModel.setSleepTimer(it) },
                onOpenEqualizer = {
                    isFullPlayerOpen = false
                    currentNav = NavDestination.EQUALIZER
                }
            )
        }
    }
}
