package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DailyHydrationPoint
import com.example.model.HydrationUnits
import com.example.model.MonthlyHydrationSummary
import com.example.model.UserProfile
import com.example.model.WorkoutSession
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonthlyHeatmapGrid
import com.example.ui.components.WeeklyBarChart

@Composable
fun StatsScreen(
    profile: UserProfile,
    weeklyPoints: List<DailyHydrationPoint>,
    monthlySummary: MonthlyHydrationSummary,
    monthOffset: Int,
    workoutSessions: List<WorkoutSession>,
    onShiftMonth: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val unit = profile.unitEnum
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Weekly, 1 = Monthly
    val todayKey = remember { HydrationUnits.todayDateKey() }
    var selectedWeekIdx by remember(weeklyPoints) {
        mutableIntStateOf(
            weeklyPoints.indexOfFirst { it.dateKey == todayKey }.takeIf { it >= 0 }
                ?: (weeklyPoints.lastIndex.coerceAtLeast(0))
        )
    }
    var selectedMonthDay by remember(monthlySummary.monthLabel) {
        mutableStateOf<Int?>(null)
    }

    val weeklyTotalMl = remember(weeklyPoints) { weeklyPoints.sumOf { it.totalEffectiveMl } }
    val weeklyAvgMl = remember(weeklyPoints) {
        val active = weeklyPoints.count { it.totalEffectiveMl > 0 }
        if (active == 0) 0 else weeklyTotalMl / active
    }
    val weeklyDaysMet = remember(weeklyPoints) {
        weeklyPoints.count { it.totalEffectiveMl >= it.goalMl }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Hydration Progress",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Weekly charts & monthly statistics in ${unit.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    tintStrength = 0.14f,
                    elevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp)
                            .testTag("stats_mode_toggle")
                    ) {
                        listOf("Weekly", "Monthly").forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, 2),
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(28.dp),
                        tintStrength = 0.16f,
                        elevation = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "This Week",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Goal: ${HydrationUnits.formatPrimary(profile.dailyGoalMl, unit)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            WeeklyBarChart(
                                points = weeklyPoints,
                                selectedIndex = selectedWeekIdx.coerceIn(0, (weeklyPoints.size - 1).coerceAtLeast(0)),
                                unit = unit,
                                onSelectDay = { selectedWeekIdx = it }
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassMetricCard(
                            icon = Icons.Rounded.WaterDrop,
                            label = "Weekly Total",
                            value = HydrationUnits.formatPrimary(weeklyTotalMl, unit),
                            sub = HydrationUnits.formatSecondary(weeklyTotalMl, unit),
                            modifier = Modifier.weight(1f)
                        )
                        GlassMetricCard(
                            icon = Icons.Rounded.ShowChart,
                            label = "Daily Avg",
                            value = HydrationUnits.formatPrimary(weeklyAvgMl, unit),
                            sub = HydrationUnits.formatSecondary(weeklyAvgMl, unit),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassMetricCard(
                            icon = Icons.Rounded.EmojiEvents,
                            label = "Goals Hit",
                            value = "$weeklyDaysMet / 7",
                            sub = "days this week",
                            modifier = Modifier.weight(1f)
                        )
                        GlassMetricCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            label = "Current Streak",
                            value = "${monthlySummary.currentStreak} days",
                            sub = "Best: ${monthlySummary.longestStreak} days",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(28.dp),
                        tintStrength = 0.16f,
                        elevation = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onShiftMonth(-1) },
                                    modifier = Modifier.testTag("prev_month_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = "Previous month"
                                    )
                                }
                                Text(
                                    text = monthlySummary.monthLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(
                                    onClick = { onShiftMonth(1) },
                                    enabled = monthOffset < 0,
                                    modifier = Modifier.testTag("next_month_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Next month"
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            MonthlyHeatmapGrid(
                                summary = monthlySummary,
                                goalMl = profile.dailyGoalMl,
                                unit = unit,
                                selectedDay = selectedMonthDay,
                                onSelectDay = { selectedMonthDay = it }
                            )
                            selectedMonthDay?.let { day ->
                                val dayMl = monthlySummary.dailyTotalsMl[day] ?: 0
                                Spacer(modifier = Modifier.height(10.dp))
                                LiquidGlassSurface(
                                    shape = RoundedCornerShape(14.dp),
                                    tintStrength = 0.24f,
                                    elevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${monthlySummary.monthLabel.substringBefore(" ")} $day: ${HydrationUnits.formatDual(dayMl, unit)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassMetricCard(
                            icon = Icons.Rounded.WaterDrop,
                            label = "Month Total",
                            value = HydrationUnits.formatPrimary(monthlySummary.totalVolumeMl, unit),
                            sub = HydrationUnits.formatSecondary(monthlySummary.totalVolumeMl, unit),
                            modifier = Modifier.weight(1f)
                        )
                        GlassMetricCard(
                            icon = Icons.Rounded.ShowChart,
                            label = "Daily Average",
                            value = HydrationUnits.formatPrimary(monthlySummary.dailyAverageMl, unit),
                            sub = HydrationUnits.formatSecondary(monthlySummary.dailyAverageMl, unit),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassMetricCard(
                            icon = Icons.Rounded.CalendarMonth,
                            label = "Goals Met",
                            value = "${monthlySummary.daysGoalMet} days",
                            sub = "of ${monthlySummary.daysInMonth} days",
                            modifier = Modifier.weight(1f)
                        )
                        GlassMetricCard(
                            icon = Icons.Rounded.EmojiEvents,
                            label = "Best Day",
                            value = if (monthlySummary.bestDayMl > 0) HydrationUnits.formatPrimary(monthlySummary.bestDayMl, unit) else "—",
                            sub = monthlySummary.bestDayNumber?.let { "Day $it" } ?: "No data yet",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassMetricCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            label = "Longest Streak",
                            value = "${monthlySummary.longestStreak} days",
                            sub = "Current: ${monthlySummary.currentStreak}d",
                            modifier = Modifier.weight(1f)
                        )
                        GlassMetricCard(
                            icon = Icons.Rounded.FitnessCenter,
                            label = "Workouts Done",
                            value = "${monthlySummary.workoutsCompleted}",
                            sub = "this month",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Recent Completed Workouts",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (workoutSessions.isEmpty()) {
                item {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(22.dp),
                        tintStrength = 0.12f,
                        elevation = 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Finish any guided routine in the Workouts tab to see your fitness & fluid recovery history here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(workoutSessions.take(5), key = { it.id }) { session ->
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(20.dp),
                        tintStrength = 0.14f,
                        elevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.planTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${session.dateKey} • ${HydrationUnits.formatDuration(session.durationSeconds)} • ${session.exercisesCompleted} exercises",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "+${HydrationUnits.formatPrimary(session.recommendedFluidMl, unit)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun GlassMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(22.dp),
        tintStrength = 0.15f,
        elevation = 7.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
