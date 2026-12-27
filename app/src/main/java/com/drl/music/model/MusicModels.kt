package com.drl.music.model

import android.net.Uri

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: Uri,
    val albumArtUri: Uri?
)

enum class RepeatMode {
    OFF, ALL, ONE
}

enum class LibraryTab(val title: String) {
    ALL("Все треки"),
    FAVORITES("Избранное"),
    ARTISTS("Артисты"),
    ALBUMS("Альбомы")
}

data class EqBandState(
    val index: Short,
    val centerFreqHz: Int,
    val minLevelMb: Short,
    val maxLevelMb: Short,
    val currentLevelMb: Short
)

data class EqPreset(
    val name: String,
    val gainsNormalized: List<Float>,
    val bassBoost: Float,
    val virtualizer: Float
)

val CyberEqPresets = listOf(
    EqPreset("Flat", listOf(0f, 0f, 0f, 0f, 0f), 0f, 0f),
    EqPreset("Cyber Bass", listOf(0.85f, 0.45f, -0.1f, 0.25f, 0.6f), 0.85f, 0.45f),
    EqPreset("Gaming FPS", listOf(-0.35f, 0.1f, 0.45f, 0.85f, 0.75f), 0.2f, 0.9f),
    EqPreset("Club / Phonk", listOf(0.95f, 0.6f, 0f, 0.4f, 0.7f), 0.95f, 0.6f),
    EqPreset("Vocal Crystal", listOf(-0.2f, 0.15f, 0.7f, 0.55f, 0.3f), 0.15f, 0.35f),
    EqPreset("Rock / Metal", listOf(0.65f, 0.25f, -0.25f, 0.45f, 0.8f), 0.55f, 0.5f)
)
