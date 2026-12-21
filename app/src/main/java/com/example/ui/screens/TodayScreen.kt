package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.BeverageType
import com.example.model.HydrationUnits
import com.example.model.UnitPreference
import com.example.model.UserProfile
import com.example.model.WaterLog
import com.example.ui.components.HydrationLiquidGauge
import com.example.ui.components.LiquidGlassSurface
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TodayScreen(
    profile: UserProfile,
    todayLogs: List<WaterLog>,
    selectedBeverage: BeverageType,
    currentStreak: Int,
    onSelectBeverage: (BeverageType) -> Unit,
    onLogWater: (Int, BeverageType, String?) -> Unit,
    onDeleteLog: (String) -> Unit,
    onToggleUnit: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unit = profile.unitEnum
    val todayEffectiveMl = remember(todayLogs) { todayLogs.sumOf { it.effectiveMl } }
    val todayRawMl = remember(todayLogs) { todayLogs.sumOf { it.amountMl } }
    val remainingMl = (profile.dailyGoalMl - todayEffectiveMl).coerceAtLeast(0)
    var showCustomDialog by remember { mutableStateOf(false) }

    val quickPresets = remember { listOf(150, 250, 500, 750) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with floating glass Streak & Unit badges
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hi, ${profile.displayName.substringBefore(" ")}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (remainingMl == 0) "Daily goal reached!" else "${HydrationUnits.formatDual(remainingMl, unit)} left today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            shape = CircleShape,
                            tintStrength = 0.22f,
                            elevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Hydration streak",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${currentStreak}d",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        LiquidGlassSurface(
                            shape = CircleShape,
                            tintStrength = 0.22f,
                            elevation = 6.dp,
                            onClick = onToggleUnit,
                            pressedScale = 0.88f,
                            modifier = Modifier.testTag("today_unit_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = "Switch water unit",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (unit == UnitPreference.ML) "ml" else "oz",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Frosted Tinted Glass Gauge Card
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(32.dp),
                    tintStrength = 0.17f,
                    elevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HydrationLiquidGauge(
                            currentMl = todayEffectiveMl,
                            goalMl = profile.dailyGoalMl,
                            unit = unit
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            GaugeStat(
                                label = "Total Drinks",
                                value = "${todayLogs.size}",
                                sub = "logged today"
                            )
                            GaugeStat(
                                label = "Raw Volume",
                                value = HydrationUnits.formatPrimary(todayRawMl, unit),
                                sub = HydrationUnits.formatSecondary(todayRawMl, unit)
                            )
                            GaugeStat(
                                label = "Goal",
                                value = HydrationUnits.formatPrimary(profile.dailyGoalMl, unit),
                                sub = HydrationUnits.formatSecondary(profile.dailyGoalMl, unit)
                            )
                        }
                        if (remainingMl == 0) {
                            Spacer(modifier = Modifier.height(14.dp))
                            LiquidGlassSurface(
                                shape = CircleShape,
                                tintColor = MaterialTheme.colorScheme.tertiary,
                                tintStrength = 0.28f,
                                elevation = 4.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Awesome job! Hydration target completed.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bouncy Glass Beverage Pills
            item {
                Column {
                    Text(
                        text = "Beverage Type",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BeverageType.entries.forEach { bev ->
                            val selected = selectedBeverage == bev
                            val mult = when (bev) {
                                BeverageType.ELECTROLYTES -> "115%"
                                BeverageType.TEA -> "95%"
                                else -> "100%"
                            }
                            LiquidGlassSurface(
                                shape = CircleShape,
                                tintColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                tintStrength = if (selected) 0.34f else 0.10f,
                                elevation = if (selected) 8.dp else 3.dp,
                                onClick = { onSelectBeverage(bev) },
                                pressedScale = 0.90f,
                                modifier = Modifier.testTag("bev_chip_${bev.code.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = beverageIcon(bev),
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${bev.label} ($mult)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bouncy Glass Quick-Add Cards (dual units)
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick Log",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(
                            onClick = { showCustomDialog = true },
                            modifier = Modifier.testTag("custom_water_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Custom")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        quickPresets.take(2).forEach { ml ->
                            QuickAddGlassCard(
                                amountMl = ml,
                                unit = unit,
                                onClick = { onLogWater(ml, selectedBeverage, null) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        quickPresets.drop(2).forEach { ml ->
                            QuickAddGlassCard(
                                amountMl = ml,
                                unit = unit,
                                onClick = { onLogWater(ml, selectedBeverage, null) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Tinted Glass Reminder Card
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    tintColor = MaterialTheme.colorScheme.secondary,
                    tintStrength = 0.20f,
                    elevation = 8.dp,
                    onClick = onOpenSettings,
                    pressedScale = 0.96f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("today_reminder_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (profile.remindersEnabled) Icons.Rounded.NotificationsActive
                                else Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (profile.remindersEnabled)
                                    "Reminders every ${profile.reminderIntervalMinutes} min"
                                else "Reminders paused",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (profile.remindersEnabled)
                                    "Active ${HydrationUnits.formatHour(profile.reminderStartHour)} – ${HydrationUnits.formatHour(profile.reminderEndHour)}"
                                else "Tap to configure hydration nudges",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Today's Timeline Header
            item {
                Text(
                    text = "Today's Log",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (todayLogs.isEmpty()) {
                item {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        tintStrength = 0.12f,
                        elevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No drinks logged yet today",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap any quick-log bubble above to start your streak.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(todayLogs, key = { it.id }) { log ->
                    WaterLogGlassRow(
                        log = log,
                        unit = unit,
                        onDelete = { onDeleteLog(log.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCustomDialog) {
        CustomWaterDialog(
            defaultUnit = unit,
            beverage = selectedBeverage,
            onDismiss = { showCustomDialog = false },
            onConfirm = { amountMl, note ->
                showCustomDialog = false
                onLogWater(amountMl, selectedBeverage, note)
            }
        )
    }
}

@Composable
private fun GaugeStat(label: String, value: String, sub: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickAddGlassCard(
    amountMl: Int,
    unit: UnitPreference,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(24.dp),
        tintStrength = 0.18f,
        elevation = 8.dp,
        onClick = onClick,
        pressedScale = 0.91f,
        modifier = modifier.testTag("quick_add_${amountMl}ml")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "+${HydrationUnits.formatPrimary(amountMl, unit)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = HydrationUnits.formatSecondary(amountMl, unit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.90f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add ${HydrationUnits.formatDual(amountMl, unit)}",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun WaterLogGlassRow(
    log: WaterLog,
    unit: UnitPreference,
    onDelete: () -> Unit
) {
    val timeText = remember(log.createdAt) {
        val date = log.createdAt?.toDate()
        if (date != null) SimpleDateFormat("h:mm a", Locale.US).format(date) else "Just now"
    }

    LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        tintStrength = 0.12f,
        elevation = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("water_log_row")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = beverageIcon(log.beverageEnum),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = HydrationUnits.formatDual(log.amountMl, unit),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val meta = buildString {
                    append(log.beverageEnum.label)
                    append(" • ")
                    append(timeText)
                    if (!log.note.isNullOrBlank()) {
                        append(" • ")
                        append(log.note)
                    }
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_log_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CustomWaterDialog(
    defaultUnit: UnitPreference,
    beverage: BeverageType,
    onDismiss: () -> Unit,
    onConfirm: (Int, String?) -> Unit
) {
    var inputUnit by remember { mutableStateOf(defaultUnit) }
    var amountText by remember { mutableStateOf(if (defaultUnit == UnitPreference.ML) "350" else "12") }
    var noteText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add ${beverage.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    UnitPreference.entries.forEachIndexed { index, unit ->
                        SegmentedButton(
                            selected = inputUnit == unit,
                            onClick = { inputUnit = unit },
                            shape = SegmentedButtonDefaults.itemShape(index, UnitPreference.entries.size),
                            label = { Text(unit.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorText = null
                    },
                    label = { Text("Volume (${if (inputUnit == UnitPreference.ML) "ml" else "fl oz"})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_water_amount_input")
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(100) },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = amountText.trim().toDoubleOrNull()
                    if (value == null || value <= 0.0) {
                        errorText = "Enter a valid positive number"
                        return@Button
                    }
                    val ml = if (inputUnit == UnitPreference.ML) value.toInt() else HydrationUnits.ozToMl(value)
                    if (ml < 10 || ml > 5000) {
                        errorText = "Enter between 10 ml and 5,000 ml (0.4 – 169 oz)"
                        return@Button
                    }
                    onConfirm(ml, noteText.trim().ifEmpty { null })
                },
                modifier = Modifier.testTag("confirm_custom_water_button")
            ) {
                Text("Log Drink")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun beverageIcon(type: BeverageType): ImageVector = when (type) {
    BeverageType.WATER -> Icons.Rounded.WaterDrop
    BeverageType.ELECTROLYTES -> Icons.Rounded.Bolt
    BeverageType.TEA -> Icons.Rounded.LocalCafe
    BeverageType.SPARKLING -> Icons.Rounded.BubbleChart
}
