package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BeverageType
import com.example.model.HydrationUnits
import com.example.model.ThemeMode
import com.example.model.ThemePalette
import com.example.model.UnitPreference
import com.example.model.UserProfile
import com.example.model.WaterLog
import com.example.model.WorkoutCategory
import com.example.model.WorkoutSession
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

class HydroRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val docPath = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
                    }
                    throw error
                }
        )
    }

    fun observeWaterLogs(uid: String): Flow<List<WaterLog>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val colPath = "users/$uid/waterLogs"
        emitAll(
            db.collection("users").document(uid).collection("waterLogs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WaterLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colPath)
                    }
                    throw error
                }
        )
    }

    fun observeWorkoutSessions(uid: String): Flow<List<WorkoutSession>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val colPath = "users/$uid/workoutSessions"
        emitAll(
            db.collection("users").document(uid).collection("workoutSessions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WorkoutSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colPath)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        initialPrefs: LocalAppPrefs
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snapshot = ref.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName.trim().ifEmpty { "HydroFit Athlete" }.take(80)
                val safeMsg = initialPrefs.reminderMessage.trim()
                    .ifEmpty { "Time for a refreshing glass of water to stay energized!" }
                    .take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "dailyGoalMl" to 2500,
                    "primaryUnit" to initialPrefs.primaryUnit.code,
                    "themePalette" to initialPrefs.themePalette.code,
                    "themeMode" to initialPrefs.themeMode.code,
                    "remindersEnabled" to initialPrefs.remindersEnabled,
                    "reminderIntervalMinutes" to initialPrefs.reminderIntervalMinutes.coerceIn(30, 240),
                    "reminderStartHour" to initialPrefs.reminderStartHour.coerceIn(0, 23),
                    "reminderEndHour" to initialPrefs.reminderEndHour.coerceIn(0, 23),
                    "reminderMessage" to safeMsg,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(
        dailyGoalMl: Int? = null,
        primaryUnit: UnitPreference? = null,
        themePalette: ThemePalette? = null,
        themeMode: ThemeMode? = null,
        remindersEnabled: Boolean? = null,
        reminderIntervalMinutes: Int? = null,
        reminderStartHour: Int? = null,
        reminderEndHour: Int? = null,
        reminderMessage: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            dailyGoalMl?.let { updates["dailyGoalMl"] = it.coerceIn(500, 8000) }
            primaryUnit?.let { updates["primaryUnit"] = it.code }
            themePalette?.let { updates["themePalette"] = it.code }
            themeMode?.let { updates["themeMode"] = it.code }
            remindersEnabled?.let { updates["remindersEnabled"] = it }
            reminderIntervalMinutes?.let { updates["reminderIntervalMinutes"] = it.coerceIn(30, 240) }
            reminderStartHour?.let { updates["reminderStartHour"] = it.coerceIn(0, 23) }
            reminderEndHour?.let { updates["reminderEndHour"] = it.coerceIn(0, 23) }
            reminderMessage?.let { msg ->
                val cleaned = msg.trim().ifEmpty { "Time for a sip of water!" }.take(120)
                updates["reminderMessage"] = cleaned
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addWaterLog(
        amountMl: Int,
        beverageType: BeverageType,
        note: String? = null,
        dateKey: String = HydrationUnits.todayDateKey()
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/waterLogs"
        return try {
            val uid = requireUserId()
            val safeAmount = amountMl.coerceIn(10, 5000)
            val safeEffective = (safeAmount * beverageType.hydrationFactor).roundToInt().coerceIn(10, 6000)
            val docRef = db.collection("users").document(uid).collection("waterLogs").document()
            docPath = docRef.path
            val trimmedNote = note?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "amountMl" to safeAmount,
                "effectiveMl" to safeEffective,
                "beverageType" to beverageType.code,
                "dateKey" to dateKey,
                "note" to trimmedNote,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWaterLog(logId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/waterLogs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank()) { "Log ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("waterLogs").document(logId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addWorkoutSession(
        planId: String,
        planTitle: String,
        category: WorkoutCategory,
        durationSeconds: Int,
        exercisesCompleted: Int,
        recommendedFluidMl: Int,
        dateKey: String = HydrationUnits.todayDateKey()
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workoutSessions"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workoutSessions").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "planId" to planId.take(64).ifBlank { "custom" },
                "planTitle" to planTitle.take(80).ifBlank { "Guided Workout" },
                "category" to category.code,
                "durationSeconds" to durationSeconds.coerceIn(1, 14400),
                "exercisesCompleted" to exercisesCompleted.coerceIn(1, 50),
                "recommendedFluidMl" to recommendedFluidMl.coerceIn(0, 3000),
                "dateKey" to dateKey,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
