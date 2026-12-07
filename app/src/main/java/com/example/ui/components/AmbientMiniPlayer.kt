package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SerenityStrings
import com.example.model.AppLang
import com.example.model.SoundTrack
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun AmbientMiniPlayer(
    strings: SerenityStrings,
    track: SoundTrack,
    lang: AppLang,
    isPlaying: Boolean,
    isMuted: Boolean,
    volume: Float,
    elapsedSec: Int,
    onTogglePlay: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.ambientHeading,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = AccentBlueSoft
            ) {
                Text(
                    text = strings.calmFlow,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onPrevTrack,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("audio_prev_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous track",
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                onClick = onTogglePlay,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("audio_play_pause_button"),
                shape = CircleShape,
                color = AccentBlueSoft,
                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                shadowElevation = 2.dp
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = InkPrimary,
                    modifier = Modifier.padding(10.dp)
                )
            }

            IconButton(
                onClick = onNextTrack,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("audio_next_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next track",
                    tint = InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title.resolve(lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                AmbientWaveformBar(
                    isPlaying = isPlaying && !isMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
            }

            Text(
                text = formatTimeSec(elapsedSec),
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("audio_mute_button")
            ) {
                Icon(
                    imageVector = if (isMuted || volume <= 0.01f) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = "Mute toggle",
                    tint = InkSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Slider(
                value = if (isMuted) 0f else volume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                modifier = Modifier
                    .weight(1f)
                    .testTag("audio_volume_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = AccentBlue,
                    activeTrackColor = AccentBlue,
                    inactiveTrackColor = Color(0xFFE7E2DA)
                )
            )
        }
    }
}

@Composable
private fun AmbientWaveformBar(
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(modifier = modifier) {
        val barCount = 28
        val step = size.width / barCount
        val barWidth = (step * 0.56f).coerceAtLeast(2f)
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val base = 0.25f + 0.55f * abs(sin(i * 0.45f))
            val dynamic = if (isPlaying) {
                (0.55f + 0.45f * sin(phase + i * 0.55f)) * base
            } else {
                base * 0.42f
            }
            val barHeight = (size.height * dynamic).coerceIn(3f, size.height)
            val color = if (isPlaying && i % 2 == 0) AccentBlue else Color(0xFFB7C9DC)
            drawRoundRect(
                color = color,
                topLeft = Offset(x = i * step + (step - barWidth) / 2f, y = centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

fun formatTimeSec(totalSec: Int): String {
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}
