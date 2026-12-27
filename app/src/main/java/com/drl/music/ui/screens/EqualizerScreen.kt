package com.drl.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drl.music.model.CyberEqPresets
import com.drl.music.model.EqBandState
import com.drl.music.model.EqPreset
import com.drl.music.ui.theme.*
import java.util.Locale

private fun formatFreq(hz: Int): String {
    return if (hz >= 1000) "${hz / 1000}kHz" else "${hz}Hz"
}

@Composable
fun EqualizerScreen(
    isEnabled: Boolean,
    bands: List<EqBandState>,
    bassStrength: Float,
    virtualizerStrength: Float,
    activePresetName: String,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onBandChange: (Short, Short) -> Unit,
    onBassChange: (Float) -> Unit,
    onVirtualizerChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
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
                    text = "CYBER DSP EQ",
                    color = NeonCyan,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Пресет: $activePresetName",
                    color = NeonPurple,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Switch(
                checked = isEnabled,
                onCheckedChange = onToggleEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = SpaceBlack,
                    checkedTrackColor = NeonCyan,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SpaceCardGlass
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CyberEqPresets) { preset ->
                val isSelected = preset.name == activePresetName
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) Brush.horizontalGradient(listOf(NeonCyan, NeonPurple))
                            else Brush.horizontalGradient(listOf(SpaceCardGlass, SpaceCardGlass))
                        )
                        .border(1.dp, if (isSelected) Color.Transparent else SpaceBorder, RoundedCornerShape(12.dp))
                        .clickable { onSelectPreset(preset) }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = preset.name,
                        color = if (isSelected) SpaceBlack else TextPrimary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        // --- СТЫК ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SpaceCardGlass)
                .border(1.dp, if (isEnabled) NeonCyan.copy(0.45f) else SpaceBorder, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            if (bands.isEmpty()) {
                Text(
                    text = "Запусти любой трек, чтобы активировать DSP-полосы эквалайзера",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 32.dp)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bands.forEach { band ->
                        val db = band.currentLevelMb / 100f
                        val dbText = String.format(Locale.US, "%+.0f dB", db)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = dbText,
                                color = if (isEnabled) NeonCyan else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Box(
                                modifier = Modifier
                                    .height(175.dp)
                                    .width(46.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Slider(
                                    value = band.currentLevelMb.toFloat(),
                                    onValueChange = { newVal ->
                                        onBandChange(band.index, newVal.toInt().toShort())
                                    },
                                    valueRange = band.minLevelMb.toFloat()..band.maxLevelMb.toFloat(),
                                    enabled = isEnabled,
                                    modifier = Modifier
                                        .width(160.dp)
                                        .rotate(-90f),
                                    colors = SliderDefaults.colors(
                                        thumbColor = NeonCyan,
                                        activeTrackColor = NeonPurple,
                                        inactiveTrackColor = SpaceSurface
                                    )
                                )
                            }

                            Text(
                                text = formatFreq(band.centerFreqHz),
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SpaceCardGlass)
                .border(1.dp, SpaceBorder, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("CYBER BASS BOOST", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${(bassStrength * 100).toInt()}%", color = NeonPink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Slider(
                    value = bassStrength,
                    onValueChange = onBassChange,
                    enabled = isEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonPink,
                        activeTrackColor = NeonPink,
                        inactiveTrackColor = SpaceSurface
                    )
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("3D SPACE VIRTUALIZER", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${(virtualizerStrength * 100).toInt()}%", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Slider(
                    value = virtualizerStrength,
                    onValueChange = onVirtualizerChange,
                    enabled = isEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = SpaceSurface
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(170.dp))
    }
}
