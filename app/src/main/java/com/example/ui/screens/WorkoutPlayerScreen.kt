package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.HydrationUnits
import com.example.model.UnitPreference
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassSurface
import com.example.viewmodel.ActiveWorkoutState

@Composable
fun WorkoutPlayerScreen(
    state: ActiveWorkoutState,
    unit: UnitPreference,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    onRestart: () -> Unit,
    onLogSip: (Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val plan = state.plan
    val exercise = plan.exercises.getOrElse(state.exerciseIndex) { plan.exercises.last() }
    val phaseAccent by animateColorAsState(
        targetValue = when {
            state.isCompleted -> MaterialTheme.colorScheme.tertiary
            state.isRestPhase -> MaterialTheme.colorScheme.secondary
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(420),
        label = "phase_accent"
    )

    LiquidGlassBackdrop(accentOverride = phaseAccent) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassSurface(shape = CircleShape, tintStrength = 0.16f, elevation = 6.dp) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("workout_close_button")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close workout player")
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (state.isCompleted) "Completed"
                            else "Move ${state.exerciseIndex + 1} of ${plan.exercises.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LiquidGlassSurface(shape = CircleShape, tintStrength = 0.16f, elevation = 6.dp) {
                        IconButton(
                            onClick = onRestart,
                            modifier = Modifier.testTag("workout_restart_button")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = "Restart workout")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val overallProgress = if (state.isCompleted) 1f
                else (state.exerciseIndex.toFloat() / plan.exercises.size.coerceAtLeast(1))
                LinearProgressIndicator(
                    progress = { overallProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = phaseAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                )

                Spacer(modifier = Modifier.height(22.dp))

                if (state.isCompleted) {
                    LiquidGlassSurface(
                        shape = CircleShape,
                        tintColor = MaterialTheme.colorScheme.tertiary,
                        tintStrength = 0.25f,
                        elevation = 14.dp,
                        modifier = Modifier.size(124.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Workout complete",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(66.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Workout Complete!",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Finished in ${HydrationUnits.formatDuration(state.totalElapsedSeconds)} • Synced to your cloud history",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    LiquidGlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        tintColor = phaseAccent,
                        tintStrength = 0.20f,
                        elevation = 10.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Post-Workout Hydration Tip",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = plan.postWorkoutTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onLogSip(plan.recommendedFluidMl.coerceAtLeast(250)) },
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("log_post_workout_water_button")
                            ) {
                                Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log +${HydrationUnits.formatDual(plan.recommendedFluidMl, unit)}")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onClose,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("finish_workout_done_button")
                    ) {
                        Text("Done")
                    }
                } else {
                    LiquidGlassSurface(
                        shape = CircleShape,
                        tintColor = phaseAccent,
                        tintStrength = 0.26f,
                        elevation = 6.dp
                    ) {
                        Text(
                            text = if (state.isRestPhase) "REST & SIP" else "ACTIVE EXERCISE",
                            style = MaterialTheme.typography.labelLarge,
                            color = phaseAccent,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (state.isRestPhase) "Up next: ${plan.exercises.getOrNull(state.exerciseIndex + 1)?.name ?: "Finish"}"
                        else exercise.name,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    val phaseTotal = if (state.isRestPhase) exercise.restSeconds.coerceAtLeast(1)
                    else exercise.durationSeconds.coerceAtLeast(1)
                    val targetArc = (state.remainingSeconds.toFloat() / phaseTotal).coerceIn(0f, 1f)
                    val animArc by animateFloatAsState(
                        targetValue = targetArc,
                        animationSpec = tween(durationMillis = 450),
                        label = "timer_arc"
                    )
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)

                    LiquidGlassSurface(
                        shape = CircleShape,
                        tintColor = phaseAccent,
                        tintStrength = 0.16f,
                        elevation = 16.dp,
                        modifier = Modifier.size(236.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeW = 14.dp.toPx()
                                val inset = strokeW / 2f
                                drawCircle(
                                    color = trackColor,
                                    radius = size.minDimension / 2f - inset,
                                    style = Stroke(width = strokeW)
                                )
                                drawArc(
                                    color = phaseAccent,
                                    startAngle = -90f,
                                    sweepAngle = animArc * 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - strokeW, size.height - strokeW),
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = HydrationUnits.formatDuration(state.remainingSeconds),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (state.isRunning) "remaining" else "paused",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    LiquidGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        tintStrength = 0.14f,
                        elevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (state.isRestPhase) "Recovery Guidance" else "Form Cue",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (state.isRestPhase) "Catch your breath, roll your shoulders back, and take a calm sip of water."
                                else exercise.instruction,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LiquidGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        tintColor = phaseAccent,
                        tintStrength = 0.22f,
                        elevation = 9.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Hydration Tip",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = exercise.hydrationTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Session sips: ${HydrationUnits.formatPrimary(state.sipsLoggedMl, unit)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FilledTonalButton(
                                    onClick = { onLogSip(200) },
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("workout_log_sip_button")
                                ) {
                                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("+${HydrationUnits.formatPrimary(200, unit)} Sip")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onTogglePause,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("workout_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (state.isRunning) "Pause" else "Resume")
                        }
                        OutlinedButton(
                            onClick = onSkip,
                            shape = CircleShape,
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("workout_skip_button")
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Skip phase", modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Skip")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
