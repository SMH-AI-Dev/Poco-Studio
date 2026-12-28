package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.SoundPreset
import com.example.model.SoundWaveType
import com.example.ui.LocalStudioStrings
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

@Composable
fun SoundStudioCard(
    activeSound: SoundPreset,
    volumePct: Int,
    pitchPct: Int,
    onVolumeChange: (Int) -> Unit,
    onPitchChange: (Int) -> Unit,
    onTestPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStudioStrings.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    val infiniteTransition = rememberInfiniteTransition(label = "wave_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = primary)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            if (s.isEn) "Sound Studio" else "استودیو صدا",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (s.isEn) "${activeSound.nameEn} • ${activeSound.waveType.name}"
                            else "${activeSound.nameFa} • ${activeSound.waveType.labelFa}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                Button(
                    onClick = onTestPlay,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sound_studio_play_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (s.isEn) "Play" else "پخش تست")
                }
            }

            // Live Procedural Waveform Preview Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                val w = size.width
                val h = size.height
                val midY = h / 2f
                val amp = (h * 0.36f) * (volumePct / 100f).coerceIn(0.08f, 1f)
                val cycles = (2.5f + (activeSound.frequencyHz / 650f)) * (pitchPct / 100f)

                // Center reference hairline
                drawLine(
                    color = primary.copy(alpha = 0.22f),
                    start = Offset(0f, midY),
                    end = Offset(w, midY),
                    strokeWidth = 1.5f
                )

                val path = Path()
                val steps = 90
                for (i in 0..steps) {
                    val progress = i.toFloat() / steps
                    val x = progress * w
                    val envelope = when (activeSound.waveType) {
                        SoundWaveType.CLICK -> exp(-progress * 3.8f)
                        SoundWaveType.THOCK -> exp(-progress * 2.4f)
                        SoundWaveType.CRYSTAL -> (0.35f + 0.65f * exp(-progress * 1.4f))
                        SoundWaveType.SOFT -> sin(progress * PI).toFloat()
                        SoundWaveType.SINE -> 0.85f * sin(progress * PI).toFloat().coerceAtLeast(0.15f)
                    }
                    val base = sin(progress * cycles * 2f * PI + phase).toFloat()
                    val harmonic = sin(progress * cycles * 3.5f * PI + phase).toFloat() * activeSound.harmonicMix
                    val y = midY - (base + harmonic * 0.45f) * amp * envelope
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }

                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(primary, secondary, primary)),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
            }

            // Volume Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = primary, modifier = Modifier.size(18.dp))
                Text(if (s.isEn) "Volume" else "صدا", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(52.dp))
                Slider(
                    value = volumePct.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${s.num(volumePct)}%",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.width(42.dp)
                )
            }

            // Pitch Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = secondary, modifier = Modifier.size(18.dp))
                Text(if (s.isEn) "Pitch" else "زیر/بم", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(52.dp))
                Slider(
                    value = pitchPct.toFloat(),
                    onValueChange = { onPitchChange(it.toInt()) },
                    valueRange = 50f..200f,
                    modifier = Modifier.weight(1f)
                )
                val pitchLabel = String.format(java.util.Locale.US, "%.1fx", pitchPct / 100f)
                Text(
                    pitchLabel,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.width(42.dp)
                )
            }
        }
    }
}

@Composable
fun JumpToNumberDialog(
    maxNumber: Int,
    onDismiss: () -> Unit,
    onJump: (Int) -> Unit
) {
    val s = LocalStudioStrings.current
    var text by remember { mutableStateOf("") }
    val parsed = text.trim().toIntOrNull()
    val valid = parsed != null && parsed in 1..maxNumber

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (s.isEn) "Jump to Item (1–$maxNumber)" else "پرش سریع به شماره (۱ تا ${s.num(maxNumber)})")
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { raw -> text = raw.filter { it.isDigit() }.take(3) },
                label = { Text(if (s.isEn) "Item number" else "شماره آیتم") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = text.isNotEmpty() && !valid,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("jump_number_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null && valid) onJump(parsed) },
                enabled = valid,
                modifier = Modifier.testTag("jump_number_confirm")
            ) {
                Text(if (s.isEn) "Jump" else "برو")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (s.isEn) "Cancel" else "انصراف")
            }
        }
    )
}
