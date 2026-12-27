package com.drl.music.audio

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import com.drl.music.model.CyberEqPresets
import com.drl.music.model.EqBandState
import com.drl.music.model.EqPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DrlEqualizerManager(context: Context) {

    private val prefs = context.getSharedPreferences("drl_eq_prefs", Context.MODE_PRIVATE)

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var currentSessionId: Int = 0

    private val _isEnabled = MutableStateFlow(prefs.getBoolean("eq_enabled", true))
    val isEnabled: StateFlow<Boolean> = _isEnabled.asStateFlow()

    private val _bands = MutableStateFlow<List<EqBandState>>(emptyList())
    val bands: StateFlow<List<EqBandState>> = _bands.asStateFlow()

    private val _bassStrength = MutableStateFlow(prefs.getFloat("bass_strength", 0.35f))
    val bassStrength: StateFlow<Float> = _bassStrength.asStateFlow()

    private val _virtualizerStrength = MutableStateFlow(prefs.getFloat("virt_strength", 0.25f))
    val virtualizerStrength: StateFlow<Float> = _virtualizerStrength.asStateFlow()

    private val _activePresetName = MutableStateFlow(prefs.getString("preset_name", "Cyber Bass") ?: "Custom")
    val activePresetName: StateFlow<String> = _activePresetName.asStateFlow()

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId == 0 || audioSessionId == currentSessionId) return
        release()
        currentSessionId = audioSessionId

        try {
            val eq = Equalizer(0, audioSessionId).apply {
                enabled = _isEnabled.value
            }
            equalizer = eq

            val bandCount = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val minLvl = range[0]
            val maxLvl = range[1]

            val loadedBands = (0 until bandCount).map { i ->
                val bandIdx = i.toShort()
                val centerFreq = eq.getCenterFreq(bandIdx) / 1000
                val savedLevel = prefs.getInt("band_$i", 0).toShort().coerceIn(minLvl, maxLvl)
                eq.setBandLevel(bandIdx, savedLevel)
                EqBandState(
                    index = bandIdx,
                    centerFreqHz = centerFreq,
                    minLevelMb = minLvl,
                    maxLevelMb = maxLvl,
                    currentLevelMb = savedLevel
                )
            }
            _bands.value = loadedBands

            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = _isEnabled.value
                if (strengthSupported) {
                    setStrength((_bassStrength.value * 1000f).toInt().toShort())
                }
            }

            virtualizer = Virtualizer(0, audioSessionId).apply {
                enabled = _isEnabled.value
                if (strengthSupported) {
                    setStrength((_virtualizerStrength.value * 1000f).toInt().toShort())
                }
            }

            if (!prefs.contains("band_0")) {
                val defaultPreset = CyberEqPresets.find { it.name == "Cyber Bass" } ?: CyberEqPresets.first()
                applyPreset(defaultPreset)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setEnabled(enabled: Boolean) {
        _isEnabled.value = enabled
        prefs.edit().putBoolean("eq_enabled", enabled).apply()
        try {
            equalizer?.enabled = enabled
            bassBoost?.enabled = enabled
            virtualizer?.enabled = enabled
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setBandLevel(bandIndex: Short, levelMb: Short) {
        val currentList = _bands.value.toMutableList()
        val pos = currentList.indexOfFirst { it.index == bandIndex }
        if (pos == -1) return

        val band = currentList[pos]
        val clamped = levelMb.coerceIn(band.minLevelMb, band.maxLevelMb)

        try {
            equalizer?.setBandLevel(bandIndex, clamped)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        currentList[pos] = band.copy(currentLevelMb = clamped)
        _bands.value = currentList
        _activePresetName.value = "Custom"

        prefs.edit()
            .putInt("band_${bandIndex.toInt()}", clamped.toInt())
            .putString("preset_name", "Custom")
            .apply()
    }

    fun setBassStrength(strength: Float) {
        val clamped = strength.coerceIn(0f, 1f)
        _bassStrength.value = clamped
        prefs.edit().putFloat("bass_strength", clamped).apply()
        try {
            bassBoost?.let {
                if (it.strengthSupported) {
                    it.setStrength((clamped * 1000f).toInt().toShort())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setVirtualizerStrength(strength: Float) {
        val clamped = strength.coerceIn(0f, 1f)
        _virtualizerStrength.value = clamped
        prefs.edit().putFloat("virt_strength", clamped).apply()
        try {
            virtualizer?.let {
                if (it.strengthSupported) {
                    it.setStrength((clamped * 1000f).toInt().toShort())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun applyPreset(preset: EqPreset) {
        val currentList = _bands.value.toMutableList()
        val editor = prefs.edit()

        currentList.forEachIndexed { i, band ->
            val norm = preset.gainsNormalized.getOrElse(i) { 0f }.coerceIn(-1f, 1f)
            val targetMb = if (norm >= 0f) {
                (norm * band.maxLevelMb).toInt().toShort()
            } else {
                (-norm * band.minLevelMb).toInt().toShort()
            }
            try {
                equalizer?.setBandLevel(band.index, targetMb)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            currentList[i] = band.copy(currentLevelMb = targetMb)
            editor.putInt("band_$i", targetMb.toInt())
        }

        _bands.value = currentList
        setBassStrength(preset.bassBoost)
        setVirtualizerStrength(preset.virtualizer)
        _activePresetName.value = preset.name
        editor.putString("preset_name", preset.name).apply()
    }

    fun release() {
        try {
            equalizer?.release()
            bassBoost?.release()
            virtualizer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            equalizer = null
            bassBoost = null
            virtualizer = null
            currentSessionId = 0
        }
    }
}
