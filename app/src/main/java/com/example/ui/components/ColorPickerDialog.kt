package com.example.ui.components

import android.graphics.Color as AndroidColor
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.SerenityStrings
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary

@Composable
fun CustomColorPickerDialog(
    initialColor: Long,
    strings: SerenityStrings,
    onDismiss: () -> Unit,
    onApplyColor: (Long) -> Unit
) {
    val initialHsv = remember(initialColor) {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(initialColor.toInt(), hsv)
        hsv
    }

    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1].coerceAtLeast(0.15f)) }
    var value by remember { mutableFloatStateOf(initialHsv[2].coerceAtLeast(0.25f)) }

    val selectedInt = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
    val selectedLong = selectedInt.toLong() and 0xFFFFFFFFL
    val hexText = "#%06X".format(0xFFFFFF and selectedInt)

    val rainbowBrush = remember {
        Brush.horizontalGradient(
            listOf(
                Color(0xFFFF6B6B),
                Color(0xFFFFD93D),
                Color(0xFF6BCB77),
                Color(0xFF4D96FF),
                Color(0xFF9B72CF),
                Color(0xFFFF6B9D),
                Color(0xFFFF6B6B)
            )
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFEBE4DA)),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.colorPickerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = hexText,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(selectedLong))
                                .border(2.dp, Color(0xFFE4DDD4), CircleShape)
                        )
                    }
                }

                // Hue spectrum preview bar + slider
                Column {
                    Text(
                        text = strings.hueLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(rainbowBrush)
                    )
                    Slider(
                        value = hue,
                        onValueChange = { hue = it },
                        valueRange = 0f..360f,
                        modifier = Modifier.testTag("color_picker_hue_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 0.85f, 0.95f))),
                            activeTrackColor = Color.Transparent,
                            inactiveTrackColor = Color.Transparent
                        )
                    )
                }

                // Saturation slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.satLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                        Text(
                            text = "${(sat * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary
                        )
                    }
                    Slider(
                        value = sat,
                        onValueChange = { sat = it },
                        valueRange = 0f..1f,
                        modifier = Modifier.testTag("color_picker_sat_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(selectedLong),
                            activeTrackColor = AccentBlue,
                            inactiveTrackColor = Color(0xFFEAE5DD)
                        )
                    )
                }

                // Brightness slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.valLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                        Text(
                            text = "${(value * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary
                        )
                    }
                    Slider(
                        value = value,
                        onValueChange = { value = it },
                        valueRange = 0.15f..1f,
                        modifier = Modifier.testTag("color_picker_val_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(selectedLong),
                            activeTrackColor = AccentBlue,
                            inactiveTrackColor = Color(0xFFEAE5DD)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("color_picker_cancel")
                    ) {
                        Text(strings.colorPickerCancel, color = InkSecondary)
                    }
                    Button(
                        onClick = { onApplyColor(selectedLong) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        modifier = Modifier.testTag("color_picker_apply")
                    ) {
                        Text(
                            text = strings.colorPickerApply,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
