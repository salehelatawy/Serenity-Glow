package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SerenityCatalog
import com.example.data.SerenityStrings
import com.example.model.BreathPhase
import com.example.ui.components.GlassCard
import com.example.ui.components.formatTimeSec
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.AccentLavender
import com.example.ui.theme.AccentPeach
import com.example.ui.theme.AccentSage
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.viewmodel.SerenityUiState

@Composable
fun MeditateScreen(
    state: SerenityUiState,
    strings: SerenityStrings,
    onSelectPattern: (String) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onToggleBreathing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orbScale by animateFloatAsState(
        targetValue = state.breathTargetScale,
        animationSpec = tween(
            durationMillis = state.breathAnimDurationMs,
            easing = FastOutSlowInEasing
        ),
        label = "breath_orb_scale"
    )

    val phaseText = when (state.breathPhase) {
        BreathPhase.READY -> strings.breathReady
        BreathPhase.INHALE -> strings.breathInhale
        BreathPhase.HOLD -> strings.breathHold
        BreathPhase.EXHALE -> strings.breathExhale
    }

    GlassCard(modifier = modifier, contentPadding = 20.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.medTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = InkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.medSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3 Breathing Pattern Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                SerenityCatalog.breathPatterns.forEach { pat ->
                    val active = pat.id == state.breathPatternId
                    Surface(
                        onClick = { onSelectPattern(pat.id) },
                        shape = CircleShape,
                        color = if (active) AccentBlueSoft else Color(0xFFF6F2EC),
                        border = BorderStroke(1.dp, if (active) AccentBlue else Color(0xFFE7E0D6)),
                        modifier = Modifier.testTag("breath_pattern_${pat.id}")
                    ) {
                        Text(
                            text = pat.name.resolve(state.lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Animated Dual-Layer Breathing Orb
            Box(
                modifier = Modifier.size(216.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(orbScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    AccentSage.copy(alpha = 0.55f),
                                    AccentBlue.copy(alpha = 0.42f),
                                    AccentLavender.copy(alpha = 0.35f),
                                    AccentPeach.copy(alpha = 0.18f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(124.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.86f))
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = phaseText,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp),
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (state.breathRunning && state.breathCount > 0) {
                                Text(
                                    text = "${state.breathCount}",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                                    color = AccentBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Duration Selector (1 / 3 / 5 min)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(1, 3, 5).forEach { mins ->
                    val active = state.breathDurationMin == mins
                    Surface(
                        onClick = { onSelectDuration(mins) },
                        shape = CircleShape,
                        color = if (active) AccentBlueSoft else Color(0xFFF6F2EC),
                        border = BorderStroke(1.dp, if (active) AccentBlue else Color(0xFFE7E0D6)),
                        modifier = Modifier.testTag("breath_duration_$mins")
                    ) {
                        Text(
                            text = "$mins ${strings.minSuffix}",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Start / Stop Button + Remaining Timer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Button(
                    onClick = onToggleBreathing,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("breath_toggle_button")
                ) {
                    Text(
                        text = if (state.breathRunning) strings.breathStop else strings.breathStart,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                Text(
                    text = formatTimeSec(state.breathRemainingSec),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkSecondary
                )
            }
        }
    }
}
