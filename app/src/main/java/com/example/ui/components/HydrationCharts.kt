package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.DailyHydrationPoint
import com.example.model.HydrationUnits
import com.example.model.MonthlyHydrationSummary
import com.example.model.UnitPreference
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HydrationLiquidGauge(
    currentMl: Int,
    goalMl: Int,
    unit: UnitPreference,
    modifier: Modifier = Modifier
) {
    val targetFraction = if (goalMl <= 0) 0f else (currentMl.toFloat() / goalMl).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 90f),
        label = "liquid_fill"
    )
    val percent = if (goalMl <= 0) 0 else ((currentMl * 100f) / goalMl).roundToInt()

    val infiniteTransition = rememberInfiniteTransition(label = "wave_motion")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val container = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val track = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val onSurface = MaterialTheme.colorScheme.onSurface

    val summaryDesc = "Daily hydration progress: $percent percent, ${HydrationUnits.formatDual(currentMl, unit)} of ${HydrationUnits.formatDual(goalMl, unit)}"

    Box(
        modifier = modifier
            .size(228.dp)
            .semantics { contentDescription = summaryDesc }
            .testTag("hydration_gauge"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val diameter = minOf(size.width, size.height)
            if (diameter <= 0f) return@Canvas
            val strokeW = 10.dp.toPx()
            val inset = strokeW / 2f + 4.dp.toPx()
            val innerDiameter = (diameter - inset * 2f - 10.dp.toPx()).coerceAtLeast(1f)
            val center = Offset(size.width / 2f, size.height / 2f)
            val innerRadius = innerDiameter / 2f

            // Outer progress ring track
            drawCircle(
                color = track,
                radius = diameter / 2f - inset,
                center = center,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            // Outer progress arc
            drawArc(
                brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                startAngle = -90f,
                sweepAngle = animatedFill * 360f,
                useCenter = false,
                topLeft = Offset(center.x - (diameter / 2f - inset), center.y - (diameter / 2f - inset)),
                size = Size(diameter - inset * 2f, diameter - inset * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            // Inner circle vessel background
            val vesselPath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = center.x - innerRadius,
                        top = center.y - innerRadius,
                        right = center.x + innerRadius,
                        bottom = center.y + innerRadius
                    )
                )
            }
            drawPath(vesselPath, color = container)

            // Liquid wave fill clipped inside vessel
            clipPath(vesselPath) {
                val waterTop = center.y + innerRadius - (innerDiameter * animatedFill)
                val waveAmp = if (animatedFill in 0.02f..0.98f) 7.dp.toPx() else 2.dp.toPx()

                // Back wave layer
                val backWave = Path().apply {
                    moveTo(center.x - innerRadius, size.height)
                    var x = center.x - innerRadius
                    while (x <= center.x + innerRadius + 6f) {
                        val rel = (x - (center.x - innerRadius)) / innerDiameter
                        val y = waterTop + sin(rel * 2f * PI + wavePhase + 1.4f).toFloat() * (waveAmp * 0.85f)
                        lineTo(x, y)
                        x += 6f
                    }
                    lineTo(center.x + innerRadius, size.height)
                    close()
                }
                drawPath(
                    path = backWave,
                    color = secondary.copy(alpha = 0.35f)
                )

                // Front wave layer
                val frontWave = Path().apply {
                    moveTo(center.x - innerRadius, size.height)
                    var x = center.x - innerRadius
                    while (x <= center.x + innerRadius + 6f) {
                        val rel = (x - (center.x - innerRadius)) / innerDiameter
                        val y = waterTop + sin(rel * 2f * PI + wavePhase).toFloat() * waveAmp
                        lineTo(x, y)
                        x += 6f
                    }
                    lineTo(center.x + innerRadius, size.height)
                    close()
                }
                drawPath(
                    path = frontWave,
                    brush = Brush.verticalGradient(
                        colors = listOf(secondary.copy(alpha = 0.85f), primary.copy(alpha = 0.92f)),
                        startY = waterTop - waveAmp,
                        endY = center.y + innerRadius
                    )
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            val highContrast = animatedFill > 0.56f
            val headlineColor = if (highContrast) onPrimary else onSurface
            val subColor = if (highContrast) onPrimary.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant

            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelLarge,
                color = subColor
            )
            Text(
                text = HydrationUnits.formatPrimary(currentMl, unit),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = headlineColor
            )
            Text(
                text = HydrationUnits.formatSecondary(currentMl, unit),
                style = MaterialTheme.typography.bodyMedium,
                color = subColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "of ${HydrationUnits.formatPrimary(goalMl, unit)}",
                style = MaterialTheme.typography.labelSmall,
                color = subColor
            )
        }
    }
}

@Composable
fun WeeklyBarChart(
    points: List<DailyHydrationPoint>,
    selectedIndex: Int,
    unit: UnitPreference,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val track = MaterialTheme.colorScheme.surfaceVariant
    val goalLineColor = MaterialTheme.colorScheme.outline

    val maxMl = maxOf(
        points.maxOfOrNull { it.goalMl } ?: 2500,
        points.maxOfOrNull { it.totalEffectiveMl } ?: 0
    ).coerceAtLeast(500)

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "bar_anim"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        val selected = points.getOrNull(selectedIndex)
        if (selected != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${selected.dayLabel} • ${selected.dateKey}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = HydrationUnits.formatDual(selected.totalEffectiveMl, unit),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Surface(
                        color = if (selected.percent >= 100) primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "${selected.percent}% goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected.percent >= 100) MaterialTheme.colorScheme.onPrimary else primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val chartHeight = size.height - 8.dp.toPx()
                val goalRatio = ((points.firstOrNull()?.goalMl ?: 2500).toFloat() / maxMl).coerceIn(0f, 1f)
                val goalY = chartHeight * (1f - goalRatio)

                // Dashed goal target line
                drawLine(
                    color = goalLineColor.copy(alpha = 0.65f),
                    start = Offset(0f, goalY),
                    end = Offset(size.width, goalY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )

                if (points.isNotEmpty()) {
                    val slotW = size.width / points.size
                    val barW = minOf(slotW * 0.56f, 34.dp.toPx())
                    val radius = CornerRadius(10.dp.toPx(), 10.dp.toPx())

                    points.forEachIndexed { idx, pt ->
                        val left = slotW * idx + (slotW - barW) / 2f
                        // Background track bar
                        drawRoundRect(
                            color = track,
                            topLeft = Offset(left, 0f),
                            size = Size(barW, chartHeight),
                            cornerRadius = radius
                        )

                        val barRatio = ((pt.totalEffectiveMl.toFloat() / maxMl) * animProgress).coerceIn(0f, 1f)
                        val barH = chartHeight * barRatio
                        if (barH > 2f) {
                            val isSelected = idx == selectedIndex
                            val isGoalMet = pt.totalEffectiveMl >= pt.goalMl
                            val brush = when {
                                isSelected -> Brush.verticalGradient(listOf(secondary, primary))
                                isGoalMet -> Brush.verticalGradient(
                                    listOf(secondary.copy(alpha = 0.85f), primary.copy(alpha = 0.85f))
                                )
                                else -> Brush.verticalGradient(
                                    listOf(primary.copy(alpha = 0.55f), primary.copy(alpha = 0.42f))
                                )
                            }
                            drawRoundRect(
                                brush = brush,
                                topLeft = Offset(left, chartHeight - barH),
                                size = Size(barW, barH),
                                cornerRadius = radius
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            points.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            else androidx.compose.ui.graphics.Color.Transparent
                        )
                        .clickable { onSelectDay(idx) }
                        .testTag("weekly_bar_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = pt.dayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${pt.percent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (pt.percent >= 100) primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyHeatmapGrid(
    summary: MonthlyHydrationSummary,
    goalMl: Int,
    unit: UnitPreference,
    selectedDay: Int?,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val dayHeaders = listOf("M", "T", "W", "T", "F", "S", "S")

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            dayHeaders.forEach { d ->
                Text(
                    text = d,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        val totalCells = summary.firstDayOfWeekOffset + summary.daysInMonth
        val rows = (totalCells + 6) / 7

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNum = cellIndex - summary.firstDayOfWeekOffset + 1
                        if (dayNum in 1..summary.daysInMonth) {
                            val totalMl = summary.dailyTotalsMl[dayNum] ?: 0
                            val ratio = if (goalMl <= 0) 0f else (totalMl.toFloat() / goalMl)
                            val cellColor = when {
                                totalMl == 0 -> surfaceVariant.copy(alpha = 0.65f)
                                ratio < 0.35f -> primary.copy(alpha = 0.25f)
                                ratio < 0.70f -> primary.copy(alpha = 0.50f)
                                ratio < 1.0f -> primary.copy(alpha = 0.75f)
                                else -> primary
                            }
                            val textColor = if (ratio >= 0.70f) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                            val isSelected = selectedDay == dayNum

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cellColor)
                                    .clickable { onSelectDay(dayNum) }
                                    .semantics {
                                        contentDescription = "Day $dayNum: ${HydrationUnits.formatDual(totalMl, unit)}"
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$dayNum",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = textColor
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Less",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            listOf(0.15f, 0.3f, 0.55f, 0.8f, 1f).forEachIndexed { idx, alpha ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (idx == 0) surfaceVariant else primary.copy(alpha = alpha))
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = "Goal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
