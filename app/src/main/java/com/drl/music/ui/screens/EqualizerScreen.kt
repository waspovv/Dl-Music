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
