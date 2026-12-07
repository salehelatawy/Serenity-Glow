package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SerenityCatalog
import com.example.data.SerenityStrings
import com.example.ui.components.GlassCard
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.viewmodel.SerenityUiState
import kotlin.math.roundToInt

@Composable
fun SoundScreen(
    state: SerenityUiState,
    strings: SerenityStrings,
    onSelectTrack: (Int) -> Unit,
    onToggleAudioPlay: () -> Unit,
    onStopAllAudio: () -> Unit,
    onSetMixerChannel: (String, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sound Library Card
        GlassCard(contentPadding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.soundLibTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = strings.soundLibSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }

                Surface(
                    onClick = onStopAllAudio,
                    shape = CircleShape,
                    color = Color(0xFFF6F2EC),
                    border = BorderStroke(1.dp, Color(0xFFE7E0D6)),
                    modifier = Modifier.testTag("sound_stop_all_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeOff,
                            contentDescription = strings.soundStopAll,
                            tint = InkSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.soundStopAll,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SerenityCatalog.soundTracks.forEachIndexed { idx, track ->
                    val isSelected = idx == state.activeTrackIndex
                    val isTrackPlaying = isSelected && state.isPlayingAudio

                    Surface(
                        onClick = {
                            if (isSelected) onToggleAudioPlay() else onSelectTrack(idx)
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) AccentBlueSoft else Color.White.copy(alpha = 0.78f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) AccentBlue else Color(0xFFEAE3D8)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sound_track_${track.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isTrackPlaying) AccentBlue else Color.White,
                                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isTrackPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = track.title.resolve(state.lang),
                                        tint = if (isTrackPlaying) Color.White else InkPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title.resolve(state.lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = track.durationLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5-Channel Custom Soundscape Mixer Card
        GlassCard(contentPadding = 16.dp) {
            Text(
                text = strings.mixerHeading,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )
            Text(
                text = strings.mixerSub,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SerenityCatalog.mixerChannels.forEach { ch ->
                    val value = state.mixerLevels.get(ch.key)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = ch.label.resolve(state.lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary
                            )
                            Text(
                                text = "${(value * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                        Slider(
                            value = value,
                            onValueChange = { onSetMixerChannel(ch.key, it) },
                            valueRange = 0f..1f,
                            modifier = Modifier.testTag("mixer_slider_${ch.key}"),
                            colors = SliderDefaults.colors(
                                thumbColor = AccentBlue,
                                activeTrackColor = AccentBlue,
                                inactiveTrackColor = Color(0xFFE7E2DA)
                            )
                        )
                    }
                }
            }
        }
    }
}
