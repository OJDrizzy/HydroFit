package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class UnitPreference(val code: String, val label: String) {
    ML("ML", "ml / L"),
    OZ("OZ", "fl oz");

    companion object {
        fun fromRaw(raw: String?): UnitPreference =
            entries.firstOrNull { it.name == raw } ?: ML
    }
}

enum class ThemePalette(val code: String, val label: String) {
    OCEAN("OCEAN", "Aqua Ocean"),
    MINT("MINT", "Forest Mint"),
    AMBER("AMBER", "Solar Amber"),
    CORAL("CORAL", "Coral Pulse"),
    COBALT("COBALT", "Cobalt Peak");

    companion object {
        fun fromRaw(raw: String?): ThemePalette =
            entries.firstOrNull { it.name == raw } ?: OCEAN
    }
}

enum class ThemeMode(val code: String, val label: String) {
    SYSTEM("SYSTEM", "System"),
    LIGHT("LIGHT", "Light"),
    DARK("DARK", "Dark");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class BeverageType(
    val code: String,
    val label: String,
    val hydrationFactor: Double
) {
    WATER("WATER", "Water", 1.0),
    ELECTROLYTES("ELECTROLYTES", "Electrolytes", 1.15),
    TEA("TEA", "Tea", 0.95),
    SPARKLING("SPARKLING", "Sparkling", 1.0);

    companion object {
        fun fromRaw(raw: String?): BeverageType =
            entries.firstOrNull { it.name == raw } ?: WATER
    }
}

enum class WorkoutCategory(val code: String, val label: String) {
    CARDIO("CARDIO", "Cardio"),
    STRENGTH("STRENGTH", "Strength"),
    CORE("CORE", "Core"),
    RECOVERY("RECOVERY", "Recovery");

    companion object {
        fun fromRaw(raw: String?): WorkoutCategory =
            entries.firstOrNull { it.name == raw } ?: CARDIO
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "HydroFit Athlete",
    val dailyGoalMl: Int = 2500,
    val primaryUnit: String = UnitPreference.ML.code,
    val themePalette: String = ThemePalette.OCEAN.code,
    val themeMode: String = ThemeMode.SYSTEM.code,
    val remindersEnabled: Boolean = true,
    val reminderIntervalMinutes: Int = 60,
    val reminderStartHour: Int = 8,
    val reminderEndHour: Int = 21,
    val reminderMessage: String = "Time for a refreshing glass of water to stay energized!",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val unitEnum: UnitPreference get() = UnitPreference.fromRaw(primaryUnit)
    val paletteEnum: ThemePalette get() = ThemePalette.fromRaw(themePalette)
    val modeEnum: ThemeMode get() = ThemeMode.fromRaw(themeMode)
}

@Keep
@IgnoreExtraProperties
data class WaterLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amountMl: Int = 0,
    val effectiveMl: Int = 0,
    val beverageType: String = BeverageType.WATER.code,
    val dateKey: String = "",
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val beverageEnum: BeverageType get() = BeverageType.fromRaw(beverageType)
}

@Keep
@IgnoreExtraProperties
data class WorkoutSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val planTitle: String = "",
    val category: String = WorkoutCategory.CARDIO.code,
    val durationSeconds: Int = 0,
    val exercisesCompleted: Int = 0,
    val recommendedFluidMl: Int = 0,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val categoryEnum: WorkoutCategory get() = WorkoutCategory.fromRaw(category)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DailyHydrationPoint(
    val dateKey: String,
    val dayLabel: String,
    val totalEffectiveMl: Int,
    val rawMl: Int,
    val goalMl: Int
) {
    val fraction: Float get() = if (goalMl <= 0) 0f else (totalEffectiveMl.toFloat() / goalMl).coerceIn(0f, 1.5f)
    val percent: Int get() = if (goalMl <= 0) 0 else ((totalEffectiveMl * 100f) / goalMl).roundToInt()
}

data class MonthlyHydrationSummary(
    val year: Int,
    val monthZeroIndexed: Int,
    val monthLabel: String,
    val daysInMonth: Int,
    val firstDayOfWeekOffset: Int, // 0 = Monday .. 6 = Sunday
    val dailyTotalsMl: Map<Int, Int>,
    val totalVolumeMl: Int,
    val dailyAverageMl: Int,
    val bestDayNumber: Int?,
    val bestDayMl: Int,
    val daysGoalMet: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val workoutsCompleted: Int
)

object HydrationUnits {
    private const val ML_PER_OZ = 29.5735

    fun mlToOz(ml: Int): Double = ml / ML_PER_OZ

    fun ozToMl(oz: Double): Int = (oz * ML_PER_OZ).roundToInt()

    fun formatPrimary(ml: Int, unit: UnitPreference): String = when (unit) {
        UnitPreference.ML -> {
            if (ml >= 1000) {
                val liters = ml / 1000.0
                String.format(Locale.US, "%.2f L", liters).replace(".00 L", " L")
            } else {
                String.format(Locale.US, "%,d ml", ml)
            }
        }
        UnitPreference.OZ -> String.format(Locale.US, "%.1f oz", mlToOz(ml)).replace(".0 oz", " oz")
    }

    fun formatSecondary(ml: Int, unit: UnitPreference): String = when (unit) {
        UnitPreference.ML -> String.format(Locale.US, "%.1f oz", mlToOz(ml)).replace(".0 oz", " oz")
        UnitPreference.OZ -> {
            if (ml >= 1000) {
                String.format(Locale.US, "%.2f L", ml / 1000.0).replace(".00 L", " L")
            } else {
                String.format(Locale.US, "%,d ml", ml)
            }
        }
    }

    fun formatExactMl(ml: Int): String = String.format(Locale.US, "%,d ml", ml)

    fun formatExactOz(ml: Int): String = String.format(Locale.US, "%.1f oz", mlToOz(ml)).replace(".0 oz", " oz")

    fun formatDual(ml: Int, unit: UnitPreference): String =
        "${formatPrimary(ml, unit)} (${formatSecondary(ml, unit)})"

    fun todayDateKey(): String = formatDateKey(Date())

    fun formatDateKey(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    fun parseDateKey(dateKey: String): Date? = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
    } catch (_: Exception) {
        null
    }

    fun formatHour(hour: Int): String {
        val h = hour.coerceIn(0, 23)
        val amPm = if (h < 12) "AM" else "PM"
        val display = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return "$display:00 $amPm"
    }

    fun formatDuration(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }

    fun dateKeysForCurrentWeek(): List<Pair<String, String>> {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val diffFromMonday = if (dayOfWeek == Calendar.SUNDAY) -6 else Calendar.MONDAY - dayOfWeek
        cal.add(Calendar.DAY_OF_YEAR, diffFromMonday)
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        return (0..6).map {
            val date = cal.time
            val pair = formatDateKey(date) to dayFmt.format(date).take(3)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            pair
        }
    }
}
