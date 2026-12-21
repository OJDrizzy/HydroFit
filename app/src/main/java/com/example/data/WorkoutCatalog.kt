package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.WorkoutCategory

data class WorkoutExercise(
    val name: String,
    val durationSeconds: Int,
    val restSeconds: Int,
    val instruction: String,
    val hydrationTip: String
)

data class WorkoutPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: WorkoutCategory,
    val difficulty: String,
    val recommendedFluidMl: Int,
    @DrawableRes val bannerRes: Int,
    val preWorkoutTip: String,
    val postWorkoutTip: String,
    val exercises: List<WorkoutExercise>
) {
    val totalDurationSeconds: Int
        get() = exercises.sumOf { it.durationSeconds + it.restSeconds }

    val totalMinutes: Int
        get() = (totalDurationSeconds + 59) / 60
}

object WorkoutCatalog {
    val plans: List<WorkoutPlan> = listOf(
        WorkoutPlan(
            id = "hiit_sweat",
            title = "HIIT Sweat Express",
            subtitle = "High-energy cardio bursts to boost endurance and torch calories.",
            category = WorkoutCategory.CARDIO,
            difficulty = "Intermediate",
            recommendedFluidMl = 500,
            bannerRes = R.drawable.img_workout_cardio,
            preWorkoutTip = "Drink 250 ml (8.5 oz) of cool water 15 minutes before starting.",
            postWorkoutTip = "Replenish 500 ml (17 oz) with electrolytes to restore sodium and fluid balance.",
            exercises = listOf(
                WorkoutExercise(
                    name = "High Knees",
                    durationSeconds = 40,
                    restSeconds = 20,
                    instruction = "Drive your knees rapidly to hip height while pumping your arms on the balls of your feet.",
                    hydrationTip = "Take a small 2-sip check during rest—avoid gulping during rapid heart rate."
                ),
                WorkoutExercise(
                    name = "Jumping Jacks",
                    durationSeconds = 45,
                    restSeconds = 20,
                    instruction = "Land softly with bent knees and reach arms fully overhead on each repetition.",
                    hydrationTip = "Sweat starts building now. Keep your bottle within arm's reach."
                ),
                WorkoutExercise(
                    name = "Mountain Climbers",
                    durationSeconds = 40,
                    restSeconds = 25,
                    instruction = "Maintain a rigid plank and alternate driving knees swiftly toward your chest.",
                    hydrationTip = "Halfway through! Sip ~100 ml (3.5 oz) during this longer rest."
                ),
                WorkoutExercise(
                    name = "Squat Jumps",
                    durationSeconds = 35,
                    restSeconds = 25,
                    instruction = "Lower into a balanced squat, explode upward, and absorb the landing through your heels.",
                    hydrationTip = "Control your breathing first, then take two calm sips."
                ),
                WorkoutExercise(
                    name = "Fast Feet Shuffle",
                    durationSeconds = 40,
                    restSeconds = 20,
                    instruction = "Stay low in an athletic stance and move your feet quickly in short lateral bursts.",
                    hydrationTip = "Almost done—cool water lowers core temperature quickly."
                ),
                WorkoutExercise(
                    name = "Standing Cooldown Walk",
                    durationSeconds = 45,
                    restSeconds = 10,
                    instruction = "March gently in place with deep nasal inhales and long exhales to settle your pulse.",
                    hydrationTip = "Great finish! Log your post-workout hydration refill right after this."
                )
            )
        ),
        WorkoutPlan(
            id = "strength_circuit",
            title = "Full Body Strength Circuit",
            subtitle = "Controlled bodyweight and dumbbell movements for functional power.",
            category = WorkoutCategory.STRENGTH,
            difficulty = "Intermediate",
            recommendedFluidMl = 450,
            bannerRes = R.drawable.img_workout_strength,
            preWorkoutTip = "Hydrated muscles contract more efficiently. Sip 250 ml (8.5 oz) pre-session.",
            postWorkoutTip = "Pair 450 ml (15 oz) of water with your post-workout meal for optimal recovery.",
            exercises = listOf(
                WorkoutExercise(
                    name = "Tempo Squats",
                    durationSeconds = 50,
                    restSeconds = 20,
                    instruction = "Take 3 seconds to lower, pause briefly at the bottom, and drive powerfully up.",
                    hydrationTip = "Consistent sipping prevents strength dip from mild dehydration."
                ),
                WorkoutExercise(
                    name = "Push-Ups",
                    durationSeconds = 45,
                    restSeconds = 25,
                    instruction = "Keep elbows angled 45 degrees and body locked straight from head to heels.",
                    hydrationTip = "Use the rest window to take 2-3 unhurried sips."
                ),
                WorkoutExercise(
                    name = "Reverse Lunges",
                    durationSeconds = 50,
                    restSeconds = 20,
                    instruction = "Step smoothly backward, hover your rear knee near the floor, and alternate legs.",
                    hydrationTip = "Stay steady—even 2% fluid loss noticeably reduces muscular endurance."
                ),
                WorkoutExercise(
                    name = "Dumbbell Rows",
                    durationSeconds = 45,
                    restSeconds = 20,
                    instruction = "Hinge forward with a flat back and pull elbows close to your ribs, squeezing shoulder blades.",
                    hydrationTip = "Reset posture, shake out forearms, and take a sip."
                ),
                WorkoutExercise(
                    name = "Glute Bridges",
                    durationSeconds = 45,
                    restSeconds = 15,
                    instruction = "Drive through heels to lift hips high and pause for 2 seconds at peak squeeze.",
                    hydrationTip = "Hydrate generously in the next 30 minutes to support muscle repair."
                )
            )
        ),
        WorkoutPlan(
            id = "core_burner",
            title = "Core Stability Burner",
            subtitle = "Targeted trunk strength and anti-rotation control with minimal impact.",
            category = WorkoutCategory.CORE,
            difficulty = "All Levels",
            recommendedFluidMl = 300,
            bannerRes = R.drawable.img_workout_cardio,
            preWorkoutTip = "Take light sips—150 ml (5 oz) avoids stomach sloshing during floor work.",
            postWorkoutTip = "Finish with 300 ml (10 oz) of room-temperature water to refresh.",
            exercises = listOf(
                WorkoutExercise(
                    name = "Forearm Plank",
                    durationSeconds = 45,
                    restSeconds = 15,
                    instruction = "Brace your abs, tuck your pelvis slightly, and breathe steadily behind the shield.",
                    hydrationTip = "Small sip only during rest to keep core engagement comfortable."
                ),
                WorkoutExercise(
                    name = "Dead Bugs",
                    durationSeconds = 45,
                    restSeconds = 15,
                    instruction = "Press your lower back gently to the floor as opposite arm and leg extend smoothly.",
                    hydrationTip = "Focus on slow exhales; steady hydration keeps focus razor-sharp."
                ),
                WorkoutExercise(
                    name = "Bicycle Crunches",
                    durationSeconds = 40,
                    restSeconds = 20,
                    instruction = "Rotate your ribcage smoothly toward each knee without pulling on your neck.",
                    hydrationTip = "Midpoint sip: ~75 ml (2.5 oz) right now."
                ),
                WorkoutExercise(
                    name = "Side Plank Hold",
                    durationSeconds = 40,
                    restSeconds = 15,
                    instruction = "Stack shoulders over elbows and lift hips high. Switch sides halfway through.",
                    hydrationTip = "Room-temp water absorbs comfortably after ab compression."
                ),
                WorkoutExercise(
                    name = "Bird Dog Reach",
                    durationSeconds = 45,
                    restSeconds = 10,
                    instruction = "Extend opposite arm and leg from hands and knees while keeping hips level.",
                    hydrationTip = "Drink 250 ml (8.5 oz) once you stand up to restore steady hydration."
                )
            )
        ),
        WorkoutPlan(
            id = "morning_mobility",
            title = "Morning Mobility Flow",
            subtitle = "Gentle joint opening and breathwork to wake up body and mind.",
            category = WorkoutCategory.RECOVERY,
            difficulty = "Beginner",
            recommendedFluidMl = 350,
            bannerRes = R.drawable.img_workout_recovery,
            preWorkoutTip = "Start the day with 350 ml (12 oz) of water before caffeine to rehydrate overnight.",
            postWorkoutTip = "Try warm lemon water or herbal tea to keep mornings calm and hydrated.",
            exercises = listOf(
                WorkoutExercise(
                    name = "Cat-Cow Spine Wave",
                    durationSeconds = 45,
                    restSeconds = 10,
                    instruction = "Inhale to arch softly and gaze ahead; exhale to round the spine and drop the chin.",
                    hydrationTip = "Water lubricates joints and spinal discs—ideal right after waking."
                ),
                WorkoutExercise(
                    name = "World's Greatest Stretch",
                    durationSeconds = 55,
                    restSeconds = 15,
                    instruction = "From a low lunge, rotate your chest open toward the front knee. Switch sides midway.",
                    hydrationTip = "Unwind shoulders and take a refreshing morning sip."
                ),
                WorkoutExercise(
                    name = "Hip Circles & Openers",
                    durationSeconds = 45,
                    restSeconds = 10,
                    instruction = "Standing tall, draw slow wide circles with each knee to nourish hip mobility.",
                    hydrationTip = "Rehydrating early boosts morning alertness and mood."
                ),
                WorkoutExercise(
                    name = "Child's Pose Breathing",
                    durationSeconds = 50,
                    restSeconds = 10,
                    instruction = "Reach fingertips long on the mat, sink hips toward heels, and take slow belly breaths.",
                    hydrationTip = "Pair this calm finish with a full glass of water."
                )
            )
        ),
        WorkoutPlan(
            id = "post_run_recovery",
            title = "Post-Run Cool Recovery",
            subtitle = "Restore flexibility, flush soreness, and rehydrate smartly after cardio.",
            category = WorkoutCategory.RECOVERY,
            difficulty = "All Levels",
            recommendedFluidMl = 600,
            bannerRes = R.drawable.img_workout_recovery,
            preWorkoutTip = "Grab a 600 ml (20 oz) bottle with electrolytes before beginning your cooldown.",
            postWorkoutTip = "Continue sipping steadily over the next hour until thirst fully settles.",
            exercises = listOf(
                WorkoutExercise(
                    name = "Standing Quad Stretch",
                    durationSeconds = 50,
                    restSeconds = 10,
                    instruction = "Keep knees side-by-side and gently draw one heel toward your glute. Switch sides at 25s.",
                    hydrationTip = "Sip steadily—post-run recovery depends heavily on fluid replacement."
                ),
                WorkoutExercise(
                    name = "Seated Hamstring Fold",
                    durationSeconds = 50,
                    restSeconds = 10,
                    instruction = "Lengthen through the crown of your head and hinge gently from your hips over extended legs.",
                    hydrationTip = "Electrolytes help retain the water you drink right after heavy sweat."
                ),
                WorkoutExercise(
                    name = "Figure-Four Glute Release",
                    durationSeconds = 55,
                    restSeconds = 10,
                    instruction = "Cross ankle over opposite knee lying supine and hug thigh gently toward your chest.",
                    hydrationTip = "Cool water speeds post-exercise heart rate recovery."
                ),
                WorkoutExercise(
                    name = "Supine Twist",
                    durationSeconds = 50,
                    restSeconds = 10,
                    instruction = "Let knees drift gently to one side while shoulders remain grounded; switch sides halfway.",
                    hydrationTip = "Log your recovery bottle now to keep your streak accurate."
                )
            )
        )
    )
}
