package com.drl.music.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.drl.music.audio.DrlEqualizerManager
import com.drl.music.data.LocalMusicScanner
import com.drl.music.model.LibraryTab
import com.drl.music.model.RepeatMode
import com.drl.music.model.Track
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DrlPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("drl_player_prefs", Context.MODE_PRIVATE)
    val eqManager = DrlEqualizerManager(application)

    private val exoPlayer = ExoPlayer.Builder(application).build()

    private val _allTracks = MutableStateFlow<List<Track>>(emptyList())
    val allTracks: StateFlow<List<Track>> = _allTracks.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Long>>(
        prefs.getStringSet("fav_ids", emptySet())
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet() ?: emptySet()
    )
    val favoriteIds: StateFlow<Set<Long>> = _favoriteIds.asStateFlow()

    private val _selectedTab = MutableStateFlow(LibraryTab.ALL)
    val selectedTab: StateFlow<LibraryTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Track>> = combine(_allTracks, _searchQuery) { tracks, query ->
        if (query.isBlank()) {
            tracks
        } else {
            val q = query.trim().lowercase()
            tracks.filter {
                it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                it.album.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentQueue = MutableStateFlow<List<Track>>(emptyList())
    val currentQueue: StateFlow<List<Track>> = _currentQueue.asStateFlow()

    private val _currentTrack = MutableStateFlow<Track?>(null)
    val currentTrack: StateFlow<Track?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.ALL)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _sleepTimerRemainingSec = MutableStateFlow<Int?>(null)
    val sleepTimerRemainingSec: StateFlow<Int?> = _sleepTimerRemainingSec.asStateFlow()

    private var sleepTimerJob: Job? = null
    init {
        exoPlayer.repeatMode = Player.REPEAT_MODE_ALL
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
                if (isPlaying && exoPlayer.audioSessionId != 0) {
                    eqManager.attachToSession(exoPlayer.audioSessionId)
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val idx = exoPlayer.currentMediaItemIndex
                val queue = _currentQueue.value
                if (idx in queue.indices) {
                    val track = queue[idx]
                    _currentTrack.value = track
                    _durationMs.value = track.durationMs
                    _positionMs.value = 0L
                }
                if (exoPlayer.audioSessionId != 0) {
                    eqManager.attachToSession(exoPlayer.audioSessionId)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val dur = exoPlayer.duration
                    if (dur > 0) _durationMs.value = dur
                    if (exoPlayer.audioSessionId != 0) {
                        eqManager.attachToSession(exoPlayer.audioSessionId)
                    }
                }
            }
        })

        viewModelScope.launch {
            while (true) {
                if (exoPlayer.isPlaying) {
                    _positionMs.value = exoPlayer.currentPosition.coerceAtLeast(0L)
                }
                delay(250L)
            }
        }
    }

    fun loadLocalMusic() {
        viewModelScope.launch {
            val scanned = LocalMusicScanner.scanTracks(getApplication())
            _allTracks.value = scanned
            if (_currentQueue.value.isEmpty() && scanned.isNotEmpty()) {
                _currentQueue.value = scanned
            }
        }
    }

    fun selectTab(tab: LibraryTab) {
        _selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun playTrack(track: Track, queue: List<Track> = _allTracks.value) {
        val targetQueue = if (queue.isNotEmpty()) queue else listOf(track)
        val startIndex = targetQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)

        _currentQueue.value = targetQueue
        _currentTrack.value = targetQueue[startIndex]
        _durationMs.value = targetQueue[startIndex].durationMs
        _positionMs.value = 0L

        val mediaItems = targetQueue.map { MediaItem.fromUri(it.uri) }
        exoPlayer.setMediaItems(mediaItems, startIndex, 0L)
        exoPlayer.prepare()
        exoPlayer.play()
    }

    fun togglePlayPause() {
        if (_currentTrack.value == null && _allTracks.value.isNotEmpty()) {
            playTrack(_allTracks.value.first(), _allTracks.value)
            return
        }
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            exoPlayer.play()
        }
    }

    fun skipNext() {
        if (_currentQueue.value.isEmpty()) return
        if (exoPlayer.hasNextMediaItem()) {
            exoPlayer.seekToNextMediaItem()
            exoPlayer.play()
        } else {
            exoPlayer.seekTo(0, 0L)
            exoPlayer.play()
        }
    }

    fun skipPrevious() {
        if (_currentQueue.value.isEmpty()) return
        if (exoPlayer.currentPosition > 3500L) {
            exoPlayer.seekTo(0L)
        } else if (exoPlayer.hasPreviousMediaItem()) {
            exoPlayer.seekToPreviousMediaItem()
            exoPlayer.play()
        } else {
            exoPlayer.seekTo(0L)
        }
    }

    fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs.coerceAtLeast(0L))
        _positionMs.value = positionMs.coerceAtLeast(0L)
    }

    fun toggleShuffle() {
        val next = !_isShuffle.value
        _isShuffle.value = next
        exoPlayer.shuffleModeEnabled = next
    }

    fun cycleRepeatMode() {
        val next = when (_repeatMode.value) {
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
            RepeatMode.OFF -> RepeatMode.ALL
        }
        _repeatMode.value = next
        exoPlayer.repeatMode = when (next) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    fun cyclePlaybackSpeed() {
        val speeds = listOf(0.8f, 1.0f, 1.25f, 1.5f)
        val curIdx = speeds.indexOfFirst { it == _playbackSpeed.value }
        val nextSpeed = speeds[(curIdx + 1) % speeds.size]
        _playbackSpeed.value = nextSpeed
        exoPlayer.playbackParameters = PlaybackParameters(nextSpeed)
    }

    fun toggleFavorite(trackId: Long) {
        val updated = _favoriteIds.value.toMutableSet()
        if (updated.contains(trackId)) {
            updated.remove(trackId)
        } else {
            updated.add(trackId)
        }
        _favoriteIds.value = updated
        prefs.edit()
            .putStringSet("fav_ids", updated.map { it.toString() }.toSet())
            .apply()
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        exoPlayer.volume = 1.0f
        if (minutes == null || minutes <= 0) {
            _sleepTimerRemainingSec.value = null
            return
        }
        sleepTimerJob = viewModelScope.launch {
            var remaining = minutes * 60
            while (remaining > 0) {
                _sleepTimerRemainingSec.value = remaining
                if (remaining <= 10) {
                    exoPlayer.volume = (remaining / 10f).coerceIn(0.05f, 1.0f)
                }
                delay(1000L)
                remaining--
            }
            exoPlayer.pause()
            exoPlayer.volume = 1.0f
            _sleepTimerRemainingSec.value = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        sleepTimerJob?.cancel()
        eqManager.release()
        exoPlayer.release()
    }
}
