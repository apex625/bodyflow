package cz.purrsoft.android.bodyflow

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.purrsoft.android.bodyflow.ui.theme.BodyweightFitnessTheme
import cz.purrsoft.android.bodyflow.ui.theme.ForestGreen
import cz.purrsoft.android.bodyflow.ui.theme.Mint
import cz.purrsoft.android.bodyflow.ui.theme.WarmCream
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BodyweightFitnessTheme {
                FitnessDashboard()
            }
        }
    }
}

private data class Exercise(
    val id: Int,
    val name: String,
    val prescription: String,
    val focus: String
)

private data class ExerciseInstructions(
    val steps: List<String>,
    val breathing: String,
    val commonMistake: String,
    val easier: String,
    val harder: String,
    val muscles: String
)

private fun instructionsFor(name: String): ExerciseInstructions {
    fun guide(
        vararg steps: String,
        breathing: String,
        mistake: String,
        easier: String,
        harder: String,
        muscles: String
    ) = ExerciseInstructions(steps.toList(), breathing, mistake, easier, harder, muscles)

    return when (name) {
        "March in place", "High knees", "Fast high knees", "Standing knee drives" -> guide(
            "Stand tall and brace your stomach.",
            "Lift one knee while swinging the opposite arm.",
            "Land softly and alternate sides.",
            breathing = "Breathe steadily; exhale as each knee rises.",
            mistake = "Avoid leaning backward or stamping your feet.",
            easier = "Lift the knees lower and move more slowly.",
            harder = "Increase the pace and lift the knees higher.",
            muscles = "Hip flexors, legs, core and cardiovascular system"
        )
        "Arm circles" -> guide(
            "Stand tall with arms extended at shoulder height.",
            "Draw controlled circles from the shoulders.",
            "Keep your ribs down and reverse direction halfway.",
            breathing = "Use slow, relaxed breaths.",
            mistake = "Do not shrug your shoulders or arch your lower back.",
            easier = "Make smaller circles.",
            harder = "Make larger circles while maintaining control.",
            muscles = "Shoulders and upper back"
        )
        "Alternating toe reaches", "Deep squat stretch", "Deep squat pry" -> guide(
            "Move slowly into a comfortable stretch.",
            "Keep the spine long and knees aligned with the toes.",
            "Stop before the position becomes painful.",
            breathing = "Exhale into the stretch and inhale as you reset.",
            mistake = "Do not bounce or force your range of motion.",
            easier = "Reduce the depth or bend the knees more.",
            harder = "Pause briefly at the end of the comfortable range.",
            muscles = "Hips, hamstrings, inner thighs and back"
        )
        "Cat-cow stretch" -> guide(
            "Place wrists below shoulders and knees below hips.",
            "Gently lower the belly and open the chest.",
            "Round the spine upward and tuck the chin.",
            breathing = "Inhale in cow; exhale while rounding into cat.",
            mistake = "Do not force the neck or collapse into the shoulders.",
            easier = "Use a smaller spinal movement.",
            harder = "Move more slowly and pause at each end.",
            muscles = "Spine, abdominals and upper back"
        )
        "Bodyweight squats", "Squat pulses", "Squat to reach", "Jump squats" -> guide(
            "Set feet about shoulder-width apart.",
            "Push the hips back and bend the knees.",
            "Keep the chest lifted, heels down and knees tracking over toes.",
            breathing = "Inhale down; exhale as you stand or jump.",
            mistake = "Do not let the knees collapse inward or heels lift.",
            easier = "Squat to a chair or reduce the depth.",
            harder = "Squat deeper with control; jump only if landing is comfortable.",
            muscles = "Quadriceps, glutes, hamstrings and core"
        )
        "Pistol squat progression" -> guide(
            "Balance on one foot with arms forward.",
            "Sit the hips back while the standing knee follows the toes.",
            "Use support and stand by pressing through the whole foot.",
            breathing = "Inhale down; exhale while standing.",
            mistake = "Do not twist the knee or drop without control.",
            easier = "Hold a wall or squat onto a chair.",
            harder = "Use less support and extend the free leg farther.",
            muscles = "Quadriceps, glutes, hamstrings and ankle stabilizers"
        )
        "Wall push-ups", "Incline push-ups", "Knee push-ups", "Standard push-ups",
        "Close-grip push-ups", "Explosive push-ups", "Pike push-ups", "Walkout push-ups",
        "Push-up to rotation" -> guide(
            "Place hands securely and brace the core.",
            "Keep a straight line through the working body position.",
            "Bend the elbows with control, then press away strongly.",
            breathing = "Inhale while lowering; exhale while pressing.",
            mistake = "Avoid dropping the hips, flaring elbows or leading with the head.",
            easier = "Use a wall, higher surface or knees.",
            harder = "Use a lower surface or a more demanding variation.",
            muscles = "Chest, shoulders, triceps and core"
        )
        "Glute bridges", "Glute bridge hold", "Single-leg bridges" -> guide(
            "Lie down with knees bent and feet planted.",
            "Brace the stomach and squeeze the glutes.",
            "Lift the hips without arching the lower back.",
            breathing = "Exhale while lifting; inhale while lowering.",
            mistake = "Do not push from the toes or overextend the spine.",
            easier = "Use both feet and a smaller lift.",
            harder = "Pause at the top or use one leg.",
            muscles = "Glutes, hamstrings and core"
        )
        "Dead bug", "Hollow-body hold", "Hollow-body rocks" -> guide(
            "Press the lower back gently toward the floor.",
            "Brace the core before moving the arms or legs.",
            "Only extend as far as you can keep the back controlled.",
            breathing = "Exhale during the extension; inhale while returning.",
            mistake = "Stop if the lower back lifts or the neck strains.",
            easier = "Keep knees bent and move one limb at a time.",
            harder = "Extend the limbs farther without losing back contact.",
            muscles = "Deep abdominals and hip flexors"
        )
        "Reverse lunges", "Alternating lunges", "Split squats", "Lunge to knee drive",
        "Jumping lunges", "Alternating lunge jumps" -> guide(
            "Stand tall and step into a stable split stance.",
            "Lower both knees while keeping the front foot planted.",
            "Push through the front foot to return.",
            breathing = "Inhale while lowering; exhale while rising.",
            mistake = "Do not let the front knee collapse inward or lose balance.",
            easier = "Use a smaller range and hold a wall.",
            harder = "Add a knee drive or jump only with controlled landings.",
            muscles = "Quadriceps, glutes, hamstrings and calves"
        )
        "Bird dog", "Bear crawl" -> guide(
            "Start with hands below shoulders and knees below hips.",
            "Brace the core and keep the back neutral.",
            "Move opposite limbs without rotating the hips.",
            breathing = "Exhale during each reach or step.",
            mistake = "Avoid arching the back or rocking side to side.",
            easier = "Move one limb at a time or keep knees down.",
            harder = "Slow the movement and pause while balanced.",
            muscles = "Core, shoulders, glutes and back"
        )
        "Forearm plank", "Side plank", "Side plank reach-through", "Plank rotations",
        "Plank jacks", "Plank shoulder taps" -> guide(
            "Set shoulders directly above the supporting elbows or hands.",
            "Brace the core and keep the body long.",
            "Move without allowing the hips to sag or twist unnecessarily.",
            breathing = "Keep breathing steadily; do not hold your breath.",
            mistake = "Avoid sinking the lower back or shrugging the shoulders.",
            easier = "Place the knees down or shorten the interval.",
            harder = "Narrow the base of support or slow each movement.",
            muscles = "Core, shoulders, chest and glutes"
        )
        "Step jacks", "Jumping jacks" -> guide(
            "Start tall with feet together and arms down.",
            "Step or jump the feet apart as arms travel overhead.",
            "Return softly and maintain a steady rhythm.",
            breathing = "Breathe evenly with the rhythm.",
            mistake = "Avoid stiff, noisy landings or shrugging the shoulders.",
            easier = "Step one foot out at a time.",
            harder = "Jump faster while landing softly.",
            muscles = "Legs, shoulders and cardiovascular system"
        )
        "Slow mountain climbers", "Mountain climbers", "Mountain climber sprints" -> guide(
            "Begin in a strong high plank.",
            "Drive one knee toward the chest without lifting the hips.",
            "Alternate legs while keeping shoulders over wrists.",
            breathing = "Exhale on each knee drive.",
            mistake = "Do not bounce the hips or shorten the plank position.",
            easier = "Move slowly or place hands on a raised surface.",
            harder = "Increase speed without losing body alignment.",
            muscles = "Core, shoulders, hip flexors and cardiovascular system"
        )
        "Skater steps", "Skater jumps" -> guide(
            "Shift weight onto one leg with a soft knee.",
            "Move sideways and send the other leg behind.",
            "Keep the chest controlled and alternate directions.",
            breathing = "Exhale as you move to each side.",
            mistake = "Do not let the landing knee collapse inward.",
            easier = "Use small side steps without jumping.",
            harder = "Jump farther while landing quietly and balanced.",
            muscles = "Glutes, quadriceps, calves and lateral stabilizers"
        )
        "Half burpees", "Burpees" -> guide(
            "Squat and place both hands firmly on the floor.",
            "Step or jump into a strong plank.",
            "Return the feet forward and stand with control.",
            breathing = "Exhale when returning to standing.",
            mistake = "Avoid rounding excessively or letting the hips collapse in plank.",
            easier = "Step one foot at a time and omit the jump.",
            harder = "Add a push-up and controlled vertical jump.",
            muscles = "Full body and cardiovascular system"
        )
        "Tuck jumps" -> guide(
            "Start in a shallow athletic squat.",
            "Drive upward and bring the knees toward the chest.",
            "Land softly with knees aligned, then reset.",
            breathing = "Exhale during the jump; inhale while resetting.",
            mistake = "Do not land with locked knees or continue when fatigued.",
            easier = "Use squat-to-calf raises without leaving the floor.",
            harder = "Increase height only while landings remain quiet.",
            muscles = "Quadriceps, glutes, calves and core"
        )
        else -> guide(
            "Watch the trainer and begin slowly.",
            "Keep the core braced and use a comfortable range.",
            "Stop if you feel sharp pain.",
            breathing = "Breathe steadily throughout the interval.",
            mistake = "Do not sacrifice control for speed.",
            easier = "Reduce speed or range of motion.",
            harder = "Increase control, range or pace gradually.",
            muscles = "Full body"
        )
    }
}

private enum class Difficulty(val label: String) {
    Beginner("Beginner"),
    Intermediate("Intermediate"),
    Advanced("Advanced")
}

private enum class WorkoutType(val label: String, val description: String) {
    WorkoutOne("Workout 1 - Strength Workout", "Strength & full body"),
    Cardio("Workout 2 - Cardio", "Cardio & endurance")
}

private data class WorkoutPhase(
    val title: String,
    val exercises: List<Exercise>
)

private data class WorkoutPlan(
    val title: String,
    val minutes: Int,
    val workSeconds: Int,
    val phases: List<WorkoutPhase>
) {
    val exercises: List<Exercise> = phases.flatMap { it.exercises }

    fun exerciseRestSeconds(phaseIndex: Int): Int = when (phaseIndex) {
        0, 1 -> 25
        2, 3 -> 20
        else -> 15
    }
}

private data class WorkoutStats(
    val streakDays: Int = 0,
    val workoutsThisWeek: Int = 0,
    val totalMinutes: Int = 0
)

private data class WorkoutResult(
    val durationMinutes: Int,
    val completedExercises: Int,
    val skippedExercises: Int,
    val totalExercises: Int,
    val caloriesBurned: Int
)

private data class WorkoutHistoryEntry(
    val timestamp: Long,
    val difficulty: String,
    val workoutName: String,
    val durationMinutes: Int,
    val completedExercises: Int,
    val skippedExercises: Int,
    val totalExercises: Int,
    val caloriesBurned: Int
)

private fun estimateCalories(
    difficulty: Difficulty,
    bodyWeightKg: Int,
    durationMinutes: Int
): Int {
    val metabolicEquivalent = when (difficulty) {
        Difficulty.Beginner -> 5.0
        Difficulty.Intermediate -> 7.0
        Difficulty.Advanced -> 9.0
    }
    return (metabolicEquivalent * 3.5 * bodyWeightKg / 200.0 * durationMinutes)
        .roundToInt()
        .coerceAtLeast(1)
}

private class WorkoutStatsStore(context: Context) {
    private val preferences = context.getSharedPreferences("bodyflow_stats", Context.MODE_PRIVATE)

    fun load(): WorkoutStats {
        val calendar = Calendar.getInstance()
        val currentWeek = calendar.get(Calendar.YEAR) * 100 + calendar.get(Calendar.WEEK_OF_YEAR)
        val savedWeek = preferences.getInt("week_key", currentWeek)
        return WorkoutStats(
            streakDays = preferences.getInt("streak_days", 0),
            workoutsThisWeek = if (savedWeek == currentWeek) {
                preferences.getInt("workouts_this_week", 0)
            } else {
                0
            },
            totalMinutes = preferences.getInt("total_minutes", 0)
        )
    }

    fun loadBodyWeightKg(): Int = preferences.getInt("body_weight_kg", 70)

    fun saveBodyWeightKg(weightKg: Int) {
        preferences.edit().putInt("body_weight_kg", weightKg.coerceIn(30, 250)).apply()
    }

    fun loadHistory(): List<WorkoutHistoryEntry> =
        preferences.getString("workout_history", "")
            .orEmpty()
            .lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { savedEntry ->
                val values = savedEntry.split('|')
                if (values.size !in 6..8) return@mapNotNull null
                val timestamp = values[0].toLongOrNull() ?: return@mapNotNull null
                val hasWorkoutName = values.size == 8
                val offset = if (hasWorkoutName) 1 else 0
                val duration = values[2 + offset].toIntOrNull() ?: return@mapNotNull null
                val completed = values[3 + offset].toIntOrNull() ?: return@mapNotNull null
                val skipped = values[4 + offset].toIntOrNull() ?: return@mapNotNull null
                val total = values[5 + offset].toIntOrNull() ?: return@mapNotNull null
                val calories = values.getOrNull(6 + offset)?.toIntOrNull() ?: 0
                WorkoutHistoryEntry(
                    timestamp = timestamp,
                    difficulty = values[1],
                    workoutName = if (hasWorkoutName) values[2] else "Workout 1",
                    durationMinutes = duration,
                    completedExercises = completed,
                    skippedExercises = skipped,
                    totalExercises = total,
                    caloriesBurned = calories
                )
            }
            .toList()

    fun recordCompletedWorkout(
        difficulty: Difficulty,
        workoutName: String,
        result: WorkoutResult
    ): WorkoutStats {
        val calendar = Calendar.getInstance()
        val currentWeek = calendar.get(Calendar.YEAR) * 100 + calendar.get(Calendar.WEEK_OF_YEAR)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val today = calendar.timeInMillis / 86_400_000L
        val previousDay = preferences.getLong("last_workout_day", Long.MIN_VALUE)
        val previousStreak = preferences.getInt("streak_days", 0)
        val newStreak = when {
            previousDay == today -> previousStreak
            previousDay == today - 1 -> previousStreak + 1
            else -> 1
        }
        val savedWeek = preferences.getInt("week_key", currentWeek)
        val previousWeekCount = if (savedWeek == currentWeek) {
            preferences.getInt("workouts_this_week", 0)
        } else {
            0
        }
        val updated = WorkoutStats(
            streakDays = newStreak,
            workoutsThisWeek = previousWeekCount + 1,
            totalMinutes = preferences.getInt("total_minutes", 0) + result.durationMinutes
        )
        val newHistoryEntry = listOf(
            System.currentTimeMillis().toString(),
            difficulty.label,
            workoutName,
            result.durationMinutes.toString(),
            result.completedExercises.toString(),
            result.skippedExercises.toString(),
            result.totalExercises.toString(),
            result.caloriesBurned.toString()
        ).joinToString("|")
        val savedHistory = loadHistory()
            .take(49)
            .joinToString("\n") { entry ->
                listOf(
                    entry.timestamp,
                    entry.difficulty,
                    entry.workoutName,
                    entry.durationMinutes,
                    entry.completedExercises,
                    entry.skippedExercises,
                    entry.totalExercises,
                    entry.caloriesBurned
                ).joinToString("|")
            }
        val updatedHistory = if (savedHistory.isBlank()) {
            newHistoryEntry
        } else {
            "$newHistoryEntry\n$savedHistory"
        }
        preferences.edit()
            .putInt("streak_days", updated.streakDays)
            .putInt("workouts_this_week", updated.workoutsThisWeek)
            .putInt("total_minutes", updated.totalMinutes)
            .putInt("week_key", currentWeek)
            .putLong("last_workout_day", today)
            .putString("workout_history", updatedHistory)
            .apply()
        return updated
    }
}

private enum class IntervalPhase {
    Work,
    Rest,
    PhaseRest,
    Finished
}

private data class ActiveWorkoutState(
    val difficulty: Difficulty,
    val workoutType: WorkoutType,
    val phase: IntervalPhase,
    val phaseIndex: Int,
    val exerciseIndex: Int,
    val secondsRemaining: Int,
    val elapsedSeconds: Int,
    val completedExerciseIds: Set<Int>,
    val skippedExerciseIds: Set<Int>,
    val alertsEnabled: Boolean
)

private class ActiveWorkoutStore(context: Context) {
    private val preferences = context.getSharedPreferences(
        "bodyflow_active_workout",
        Context.MODE_PRIVATE
    )

    fun load(): ActiveWorkoutState? {
        if (!preferences.getBoolean("has_active_workout", false)) return null
        val difficulty = Difficulty.entries.firstOrNull {
            it.name == preferences.getString("difficulty", null)
        } ?: return null
        val workoutType = WorkoutType.entries.firstOrNull {
            it.name == preferences.getString("workout_type", null)
        } ?: return null
        val phase = IntervalPhase.entries.firstOrNull {
            it.name == preferences.getString("interval_phase", null)
        } ?: return null
        if (phase == IntervalPhase.Finished) return null

        fun loadIds(key: String): Set<Int> = preferences.getString(key, "")
            .orEmpty()
            .split(',')
            .mapNotNull(String::toIntOrNull)
            .toSet()

        return ActiveWorkoutState(
            difficulty = difficulty,
            workoutType = workoutType,
            phase = phase,
            phaseIndex = preferences.getInt("phase_index", 0).coerceAtLeast(0),
            exerciseIndex = preferences.getInt("exercise_index", 0).coerceAtLeast(0),
            secondsRemaining = preferences.getInt("seconds_remaining", 0).coerceAtLeast(0),
            elapsedSeconds = preferences.getInt("elapsed_seconds", 0).coerceAtLeast(0),
            completedExerciseIds = loadIds("completed_ids"),
            skippedExerciseIds = loadIds("skipped_ids"),
            alertsEnabled = preferences.getBoolean("alerts_enabled", true)
        )
    }

    fun save(state: ActiveWorkoutState) {
        preferences.edit()
            .putBoolean("has_active_workout", true)
            .putString("difficulty", state.difficulty.name)
            .putString("workout_type", state.workoutType.name)
            .putString("interval_phase", state.phase.name)
            .putInt("phase_index", state.phaseIndex)
            .putInt("exercise_index", state.exerciseIndex)
            .putInt("seconds_remaining", state.secondsRemaining)
            .putInt("elapsed_seconds", state.elapsedSeconds)
            .putString("completed_ids", state.completedExerciseIds.joinToString(","))
            .putString("skipped_ids", state.skippedExerciseIds.joinToString(","))
            .putBoolean("alerts_enabled", state.alertsEnabled)
            .apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }
}

private data class ExerciseGuide(
    val startImage: Int,
    val endImage: Int
)

private fun exerciseGuideFor(exerciseName: String): ExerciseGuide? = when (exerciseName) {
    "March in place" -> ExerciseGuide(R.drawable.guide_march_start, R.drawable.guide_march_end)
    "Arm circles" -> ExerciseGuide(R.drawable.guide_arm_circles_start, R.drawable.guide_arm_circles_end)
    "Alternating toe reaches" -> ExerciseGuide(R.drawable.guide_toe_reach_start, R.drawable.guide_toe_reach_end)
    "Cat-cow stretch" -> ExerciseGuide(R.drawable.guide_cat_cow_start, R.drawable.guide_cat_cow_end)
    "Bodyweight squats" -> ExerciseGuide(R.drawable.guide_squat_start, R.drawable.guide_squat_end)
    "Wall push-ups" -> ExerciseGuide(R.drawable.guide_wall_pushup_start, R.drawable.guide_wall_pushup_end)
    "Glute bridges" -> ExerciseGuide(R.drawable.guide_bridge_start, R.drawable.guide_bridge_end)
    "Dead bug" -> ExerciseGuide(R.drawable.guide_deadbug_start, R.drawable.guide_deadbug_end)
    "Reverse lunges" -> ExerciseGuide(R.drawable.guide_reverse_lunge_start, R.drawable.guide_reverse_lunge_end)
    "Incline push-ups" -> ExerciseGuide(R.drawable.guide_incline_pushup_start, R.drawable.guide_incline_pushup_end)
    "Bird dog" -> ExerciseGuide(R.drawable.guide_bird_dog_start, R.drawable.guide_bird_dog_end)
    "Forearm plank" -> ExerciseGuide(R.drawable.guide_forearm_plank_start, R.drawable.guide_forearm_plank_end)
    "Step jacks" -> ExerciseGuide(R.drawable.guide_step_jack_start, R.drawable.guide_step_jack_end)
    "Squat to reach" -> ExerciseGuide(R.drawable.guide_squat_reach_start, R.drawable.guide_squat_reach_end)
    "Slow mountain climbers" -> ExerciseGuide(R.drawable.guide_slow_climber_start, R.drawable.guide_slow_climber_end)
    "Standing knee drives" -> ExerciseGuide(R.drawable.guide_knee_drive_start, R.drawable.guide_knee_drive_end)
    "Squat pulses" -> ExerciseGuide(R.drawable.guide_squat_pulse_start, R.drawable.guide_squat_pulse_end)
    "Knee push-ups" -> ExerciseGuide(R.drawable.guide_knee_pushup_start, R.drawable.guide_knee_pushup_end)
    "Glute bridge hold" -> ExerciseGuide(R.drawable.guide_bridge_hold_start, R.drawable.guide_bridge_hold_end)
    "Plank shoulder taps" -> ExerciseGuide(R.drawable.guide_shoulder_tap_start, R.drawable.guide_shoulder_tap_end)
    "Jumping jacks" -> ExerciseGuide(R.drawable.guide_step_jack_start, R.drawable.guide_step_jack_end)
    "High knees" -> ExerciseGuide(R.drawable.guide_knee_drive_start, R.drawable.guide_knee_drive_end)
    "Deep squat stretch" -> ExerciseGuide(R.drawable.guide_squat_start, R.drawable.guide_squat_end)
    "Alternating lunges" -> ExerciseGuide(R.drawable.guide_reverse_lunge_start, R.drawable.guide_reverse_lunge_end)
    "Split squats" -> ExerciseGuide(R.drawable.guide_reverse_lunge_start, R.drawable.guide_reverse_lunge_end)
    "Jump squats" -> ExerciseGuide(R.drawable.guide_squat_end, R.drawable.guide_jump_squat_air)
    "Mountain climbers" -> ExerciseGuide(R.drawable.guide_slow_climber_start, R.drawable.guide_slow_climber_end)
    "Lunge to knee drive" -> ExerciseGuide(R.drawable.guide_reverse_lunge_end, R.drawable.guide_knee_drive_start)
    "Inchworms" -> ExerciseGuide(R.drawable.guide_inchworm_start, R.drawable.guide_inchworm_end)
    "Standard push-ups" -> ExerciseGuide(R.drawable.guide_pushup_start, R.drawable.guide_pushup_end)
    "Close-grip push-ups" -> ExerciseGuide(R.drawable.guide_pushup_start, R.drawable.guide_pushup_end)
    "Pike push-ups" -> ExerciseGuide(R.drawable.guide_pike_pushup_start, R.drawable.guide_pike_pushup_end)
    "Single-leg bridges" -> ExerciseGuide(R.drawable.guide_single_bridge_start, R.drawable.guide_single_bridge_end)
    "Side plank" -> ExerciseGuide(R.drawable.guide_side_plank_start, R.drawable.guide_side_plank_end)
    "Skater steps" -> ExerciseGuide(R.drawable.guide_skater_start, R.drawable.guide_skater_end)
    "Bear crawl" -> ExerciseGuide(R.drawable.guide_bear_crawl_start, R.drawable.guide_bear_crawl_end)
    "Half burpees" -> ExerciseGuide(R.drawable.guide_half_burpee_start, R.drawable.guide_half_burpee_end)
    "Hollow-body hold" -> ExerciseGuide(R.drawable.guide_hollow_hold_start, R.drawable.guide_hollow_hold_end)
    "Fast high knees" -> ExerciseGuide(R.drawable.guide_knee_drive_start, R.drawable.guide_knee_drive_end)
    "Walkout push-ups" -> ExerciseGuide(R.drawable.guide_inchworm_start, R.drawable.guide_pushup_end)
    "Deep squat pry" -> ExerciseGuide(R.drawable.guide_squat_start, R.drawable.guide_squat_end)
    "Plank rotations" -> ExerciseGuide(R.drawable.guide_pushup_start, R.drawable.guide_plank_rotation_end)
    "Explosive push-ups" -> ExerciseGuide(R.drawable.guide_pushup_end, R.drawable.guide_explosive_pushup_air)
    "Jumping lunges" -> ExerciseGuide(R.drawable.guide_reverse_lunge_start, R.drawable.guide_reverse_lunge_end)
    "Plank jacks" -> ExerciseGuide(R.drawable.guide_pushup_start, R.drawable.guide_plank_jack_wide)
    "Pistol squat progression" -> ExerciseGuide(R.drawable.guide_pistol_start, R.drawable.guide_pistol_end)
    "Side plank reach-through" -> ExerciseGuide(R.drawable.guide_side_plank_end, R.drawable.guide_side_reach_end)
    "Burpees" -> ExerciseGuide(R.drawable.guide_half_burpee_start, R.drawable.guide_half_burpee_end)
    "Mountain climber sprints" -> ExerciseGuide(R.drawable.guide_slow_climber_start, R.drawable.guide_slow_climber_end)
    "Skater jumps" -> ExerciseGuide(R.drawable.guide_skater_start, R.drawable.guide_skater_end)
    "Tuck jumps" -> ExerciseGuide(R.drawable.guide_tuck_start, R.drawable.guide_tuck_end)
    "Push-up to rotation" -> ExerciseGuide(R.drawable.guide_pushup_end, R.drawable.guide_push_rotation_end)
    "Alternating lunge jumps" -> ExerciseGuide(R.drawable.guide_reverse_lunge_start, R.drawable.guide_reverse_lunge_end)
    "Hollow-body rocks" -> ExerciseGuide(R.drawable.guide_hollow_hold_start, R.drawable.guide_hollow_hold_end)
    else -> null
}

private fun motionFramesFor(exerciseName: String): List<Int>? = when (exerciseName) {
    "March in place" -> listOf(
        R.drawable.guide_march_frame_1,
        R.drawable.guide_march_frame_2,
        R.drawable.guide_march_start,
        R.drawable.guide_march_frame_4,
        R.drawable.guide_march_frame_5,
        R.drawable.guide_march_end
    )
    else -> null
}

private val strengthWorkoutPlans = mapOf(
    Difficulty.Beginner to WorkoutPlan(
        title = "Full body foundation",
        minutes = 20,
        workSeconds = 30,
        phases = listOf(
            WorkoutPhase("Warm-up & Stretch", listOf(
                Exercise(1, "March in place", "30-second interval", "WARM-UP"),
                Exercise(2, "Arm circles", "30-second interval", "SHOULDERS"),
                Exercise(3, "Alternating toe reaches", "30-second interval", "MOBILITY"),
                Exercise(4, "Cat-cow stretch", "30-second interval", "BACK")
            )),
            WorkoutPhase("Foundation", listOf(
                Exercise(5, "Bodyweight squats", "30-second interval", "LEGS"),
                Exercise(6, "Wall push-ups", "30-second interval", "CHEST"),
                Exercise(7, "Glute bridges", "30-second interval", "GLUTES"),
                Exercise(8, "Dead bug", "30-second interval", "CORE")
            )),
            WorkoutPhase("Strength", listOf(
                Exercise(9, "Reverse lunges", "30-second interval", "LEGS"),
                Exercise(10, "Incline push-ups", "30-second interval", "CHEST"),
                Exercise(11, "Bird dog", "30-second interval", "CORE"),
                Exercise(12, "Forearm plank", "30-second interval", "CORE")
            )),
            WorkoutPhase("Conditioning", listOf(
                Exercise(13, "Step jacks", "30-second interval", "CARDIO"),
                Exercise(14, "Squat to reach", "30-second interval", "FULL BODY"),
                Exercise(15, "Slow mountain climbers", "30-second interval", "CORE"),
                Exercise(16, "Standing knee drives", "30-second interval", "CARDIO")
            )),
            WorkoutPhase("Finisher", listOf(
                Exercise(17, "Squat pulses", "30-second interval", "LEGS"),
                Exercise(18, "Knee push-ups", "30-second interval", "CHEST"),
                Exercise(19, "Glute bridge hold", "30-second interval", "GLUTES"),
                Exercise(20, "Plank shoulder taps", "30-second interval", "CORE")
            ))
        )
    ),
    Difficulty.Intermediate to WorkoutPlan(
        title = "Strength and stamina",
        minutes = 23,
        workSeconds = 40,
        phases = listOf(
            WorkoutPhase("Warm-up & Stretch", listOf(
                Exercise(1, "Jumping jacks", "40-second interval", "WARM-UP"),
                Exercise(2, "Inchworms", "40-second interval", "MOBILITY"),
                Exercise(3, "High knees", "40-second interval", "CARDIO"),
                Exercise(4, "Deep squat stretch", "40-second interval", "HIPS")
            )),
            WorkoutPhase("Foundation", listOf(
                Exercise(5, "Bodyweight squats", "40-second interval", "LEGS"),
                Exercise(6, "Standard push-ups", "40-second interval", "CHEST"),
                Exercise(7, "Alternating lunges", "40-second interval", "LEGS"),
                Exercise(8, "Forearm plank", "40-second interval", "CORE")
            )),
            WorkoutPhase("Strength", listOf(
                Exercise(9, "Split squats", "40-second interval", "LEGS"),
                Exercise(10, "Pike push-ups", "40-second interval", "SHOULDERS"),
                Exercise(11, "Single-leg bridges", "40-second interval", "GLUTES"),
                Exercise(12, "Side plank", "40-second interval", "CORE")
            )),
            WorkoutPhase("Conditioning", listOf(
                Exercise(13, "Jump squats", "40-second interval", "POWER"),
                Exercise(14, "Mountain climbers", "40-second interval", "CARDIO"),
                Exercise(15, "Skater steps", "40-second interval", "CARDIO"),
                Exercise(16, "Bear crawl", "40-second interval", "FULL BODY")
            )),
            WorkoutPhase("Finisher", listOf(
                Exercise(17, "Half burpees", "40-second interval", "FULL BODY"),
                Exercise(18, "Close-grip push-ups", "40-second interval", "TRICEPS"),
                Exercise(19, "Lunge to knee drive", "40-second interval", "LEGS"),
                Exercise(20, "Hollow-body hold", "40-second interval", "CORE")
            ))
        )
    ),
    Difficulty.Advanced to WorkoutPlan(
        title = "Total body challenge",
        minutes = 25,
        workSeconds = 45,
        phases = listOf(
            WorkoutPhase("Warm-up & Stretch", listOf(
                Exercise(1, "Fast high knees", "45-second interval", "WARM-UP"),
                Exercise(2, "Walkout push-ups", "45-second interval", "FULL BODY"),
                Exercise(3, "Deep squat pry", "45-second interval", "MOBILITY"),
                Exercise(4, "Plank rotations", "45-second interval", "CORE")
            )),
            WorkoutPhase("Power", listOf(
                Exercise(5, "Jump squats", "45-second interval", "POWER"),
                Exercise(6, "Explosive push-ups", "45-second interval", "CHEST"),
                Exercise(7, "Jumping lunges", "45-second interval", "LEGS"),
                Exercise(8, "Plank jacks", "45-second interval", "CARDIO")
            )),
            WorkoutPhase("Strength", listOf(
                Exercise(9, "Pistol squat progression", "45-second interval", "LEGS"),
                Exercise(10, "Pike push-ups", "45-second interval", "SHOULDERS"),
                Exercise(11, "Single-leg bridges", "45-second interval", "GLUTES"),
                Exercise(12, "Side plank reach-through", "45-second interval", "CORE")
            )),
            WorkoutPhase("Conditioning", listOf(
                Exercise(13, "Burpees", "45-second interval", "FULL BODY"),
                Exercise(14, "Mountain climber sprints", "45-second interval", "CARDIO"),
                Exercise(15, "Skater jumps", "45-second interval", "POWER"),
                Exercise(16, "Bear crawl", "45-second interval", "FULL BODY")
            )),
            WorkoutPhase("Finisher", listOf(
                Exercise(17, "Tuck jumps", "45-second interval", "POWER"),
                Exercise(18, "Push-up to rotation", "45-second interval", "CHEST"),
                Exercise(19, "Alternating lunge jumps", "45-second interval", "LEGS"),
                Exercise(20, "Hollow-body rocks", "45-second interval", "CORE")
            ))
        )
    )
)

private val cardioWorkoutPlans = mapOf(
    Difficulty.Beginner to WorkoutPlan(
        title = "Cardio starter",
        minutes = 18,
        workSeconds = 30,
        phases = listOf(
            WorkoutPhase("Cardio warm-up", listOf(
                Exercise(101, "March in place", "30-second interval", "WARM-UP"),
                Exercise(102, "Step jacks", "30-second interval", "CARDIO"),
                Exercise(103, "Standing knee drives", "30-second interval", "CARDIO"),
                Exercise(104, "Skater steps", "30-second interval", "CARDIO")
            )),
            WorkoutPhase("Build the pace", listOf(
                Exercise(105, "Jumping jacks", "30-second interval", "CARDIO"),
                Exercise(106, "High knees", "30-second interval", "CARDIO"),
                Exercise(107, "Squat to reach", "30-second interval", "FULL BODY"),
                Exercise(108, "Slow mountain climbers", "30-second interval", "CORE")
            )),
            WorkoutPhase("Move & control", listOf(
                Exercise(109, "Bodyweight squats", "30-second interval", "LEGS"),
                Exercise(110, "Alternating lunges", "30-second interval", "LEGS"),
                Exercise(111, "Inchworms", "30-second interval", "FULL BODY"),
                Exercise(112, "Plank shoulder taps", "30-second interval", "CORE")
            )),
            WorkoutPhase("Cardio circuit", listOf(
                Exercise(113, "Mountain climbers", "30-second interval", "CARDIO"),
                Exercise(114, "Lunge to knee drive", "30-second interval", "CARDIO"),
                Exercise(115, "Half burpees", "30-second interval", "FULL BODY"),
                Exercise(116, "Bear crawl", "30-second interval", "FULL BODY")
            )),
            WorkoutPhase("Cardio finisher", listOf(
                Exercise(117, "Squat pulses", "30-second interval", "LEGS"),
                Exercise(118, "Knee push-ups", "30-second interval", "CHEST"),
                Exercise(119, "Jump squats", "30-second interval", "POWER"),
                Exercise(120, "Forearm plank", "30-second interval", "CORE")
            ))
        )
    ),
    Difficulty.Intermediate to WorkoutPlan(
        title = "Cardio endurance",
        minutes = 22,
        workSeconds = 40,
        phases = listOf(
            WorkoutPhase("Dynamic warm-up", listOf(
                Exercise(101, "Jumping jacks", "40-second interval", "WARM-UP"),
                Exercise(102, "High knees", "40-second interval", "CARDIO"),
                Exercise(103, "Inchworms", "40-second interval", "FULL BODY"),
                Exercise(104, "Deep squat stretch", "40-second interval", "MOBILITY")
            )),
            WorkoutPhase("Leg engine", listOf(
                Exercise(105, "Jump squats", "40-second interval", "POWER"),
                Exercise(106, "Alternating lunges", "40-second interval", "LEGS"),
                Exercise(107, "Skater steps", "40-second interval", "CARDIO"),
                Exercise(108, "Lunge to knee drive", "40-second interval", "CARDIO")
            )),
            WorkoutPhase("Floor cardio", listOf(
                Exercise(109, "Mountain climbers", "40-second interval", "CARDIO"),
                Exercise(110, "Bear crawl", "40-second interval", "FULL BODY"),
                Exercise(111, "Plank jacks", "40-second interval", "CARDIO"),
                Exercise(112, "Plank shoulder taps", "40-second interval", "CORE")
            )),
            WorkoutPhase("Total-body pace", listOf(
                Exercise(113, "Half burpees", "40-second interval", "FULL BODY"),
                Exercise(114, "Fast high knees", "40-second interval", "CARDIO"),
                Exercise(115, "Skater jumps", "40-second interval", "POWER"),
                Exercise(116, "Plank rotations", "40-second interval", "CORE")
            )),
            WorkoutPhase("Endurance finisher", listOf(
                Exercise(117, "Burpees", "40-second interval", "FULL BODY"),
                Exercise(118, "Mountain climber sprints", "40-second interval", "CARDIO"),
                Exercise(119, "Jumping lunges", "40-second interval", "POWER"),
                Exercise(120, "Hollow-body rocks", "40-second interval", "CORE")
            ))
        )
    ),
    Difficulty.Advanced to WorkoutPlan(
        title = "Cardio power blast",
        minutes = 25,
        workSeconds = 45,
        phases = listOf(
            WorkoutPhase("Fast warm-up", listOf(
                Exercise(101, "Fast high knees", "45-second interval", "WARM-UP"),
                Exercise(102, "Walkout push-ups", "45-second interval", "FULL BODY"),
                Exercise(103, "Jumping jacks", "45-second interval", "CARDIO"),
                Exercise(104, "Plank rotations", "45-second interval", "CORE")
            )),
            WorkoutPhase("Explosive legs", listOf(
                Exercise(105, "Jump squats", "45-second interval", "POWER"),
                Exercise(106, "Jumping lunges", "45-second interval", "POWER"),
                Exercise(107, "Skater jumps", "45-second interval", "POWER"),
                Exercise(108, "Pistol squat progression", "45-second interval", "LEGS")
            )),
            WorkoutPhase("Full-body speed", listOf(
                Exercise(109, "Burpees", "45-second interval", "FULL BODY"),
                Exercise(110, "Mountain climber sprints", "45-second interval", "CARDIO"),
                Exercise(111, "Bear crawl", "45-second interval", "FULL BODY"),
                Exercise(112, "Plank jacks", "45-second interval", "CARDIO")
            )),
            WorkoutPhase("Power circuit", listOf(
                Exercise(113, "Tuck jumps", "45-second interval", "POWER"),
                Exercise(114, "Explosive push-ups", "45-second interval", "CHEST"),
                Exercise(115, "Alternating lunge jumps", "45-second interval", "LEGS"),
                Exercise(116, "Push-up to rotation", "45-second interval", "FULL BODY")
            )),
            WorkoutPhase("Maximum finisher", listOf(
                Exercise(117, "Half burpees", "45-second interval", "FULL BODY"),
                Exercise(118, "Lunge to knee drive", "45-second interval", "CARDIO"),
                Exercise(119, "Side plank reach-through", "45-second interval", "CORE"),
                Exercise(120, "Hollow-body rocks", "45-second interval", "CORE")
            ))
        )
    )
)

@Composable
fun FitnessDashboard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val statsStore = remember { WorkoutStatsStore(context.applicationContext) }
    val activeWorkoutStore = remember { ActiveWorkoutStore(context.applicationContext) }
    val savedActiveWorkout = remember { activeWorkoutStore.load() }
    var workoutStats by remember { mutableStateOf(statsStore.load()) }
    var workoutHistory by remember { mutableStateOf(statsStore.loadHistory()) }
    var bodyWeightKg by remember { mutableStateOf(statsStore.loadBodyWeightKg()) }
    var weightDialogVisible by remember { mutableStateOf(false) }
    var selectedDifficulty by remember {
        mutableStateOf(savedActiveWorkout?.difficulty ?: Difficulty.Beginner)
    }
    var selectedWorkoutType by remember {
        mutableStateOf(savedActiveWorkout?.workoutType ?: WorkoutType.WorkoutOne)
    }
    var completedExerciseIds by remember {
        mutableStateOf(savedActiveWorkout?.completedExerciseIds ?: emptySet())
    }
    var activeWorkoutState by remember { mutableStateOf(savedActiveWorkout) }
    var resumeDialogVisible by remember { mutableStateOf(savedActiveWorkout != null) }
    var workoutStarted by remember { mutableStateOf(false) }
    var historyVisible by remember { mutableStateOf(false) }
    val selectedPlan = checkNotNull(
        when (selectedWorkoutType) {
            WorkoutType.WorkoutOne -> strengthWorkoutPlans[selectedDifficulty]
            WorkoutType.Cardio -> cardioWorkoutPlans[selectedDifficulty]
        }
    )
    val progress = completedExerciseIds.size.toFloat() / selectedPlan.exercises.size

    if (resumeDialogVisible) {
        activeWorkoutState?.let { savedWorkout ->
            ResumeWorkoutDialog(
                state = savedWorkout,
                onResume = {
                    resumeDialogVisible = false
                    workoutStarted = true
                },
                onDiscard = {
                    activeWorkoutStore.clear()
                    activeWorkoutState = null
                    completedExerciseIds = emptySet()
                    resumeDialogVisible = false
                }
            )
        }
    }

    if (weightDialogVisible) {
        BodyWeightDialog(
            currentWeightKg = bodyWeightKg,
            onSave = { newWeight ->
                bodyWeightKg = newWeight
                statsStore.saveBodyWeightKg(newWeight)
                weightDialogVisible = false
            },
            onDismiss = { weightDialogVisible = false }
        )
    }

    if (historyVisible) {
        WorkoutHistoryScreen(
            modifier = modifier,
            stats = workoutStats,
            history = workoutHistory,
            onBack = { historyVisible = false }
        )
        return
    }

    if (workoutStarted) {
        IntervalWorkoutScreen(
            modifier = modifier,
            plan = selectedPlan,
            difficulty = selectedDifficulty,
            workoutType = selectedWorkoutType,
            bodyWeightKg = bodyWeightKg,
            workoutStats = workoutStats,
            restoredState = activeWorkoutState,
            onActiveStateChanged = { updatedState ->
                activeWorkoutStore.save(updatedState)
            },
            onActiveStateCleared = { activeWorkoutStore.clear() },
            onExerciseCompleted = { exerciseId ->
                completedExerciseIds = completedExerciseIds + exerciseId
            },
            onExerciseUncompleted = { exerciseId ->
                completedExerciseIds = completedExerciseIds - exerciseId
            },
            onExercisesUncompleted = { exerciseIds ->
                completedExerciseIds = completedExerciseIds - exerciseIds.toSet()
            },
            onWorkoutFinished = { result ->
                workoutStats = statsStore.recordCompletedWorkout(
                    difficulty = selectedDifficulty,
                    workoutName = selectedWorkoutType.label,
                    result = result
                )
                workoutHistory = statsStore.loadHistory()
                activeWorkoutStore.clear()
            },
            onRestart = { completedExerciseIds = emptySet() },
            onExit = {
                activeWorkoutStore.clear()
                activeWorkoutState = null
                completedExerciseIds = emptySet()
                workoutStarted = false
            }
        )
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            Header()
            WeeklySummary(workoutStats)
            Button(
                onClick = { historyVisible = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("VIEW WORKOUT HISTORY", fontWeight = FontWeight.Black)
            }
            BodyWeightCard(
                bodyWeightKg = bodyWeightKg,
                onChange = { weightDialogVisible = true }
            )
            DifficultySelector(
                selectedDifficulty = selectedDifficulty,
                onDifficultySelected = { difficulty ->
                    selectedDifficulty = difficulty
                    completedExerciseIds = emptySet()
                    workoutStarted = false
                }
            )
            WorkoutTypeSelector(
                selectedWorkoutType = selectedWorkoutType,
                onWorkoutTypeSelected = { workoutType ->
                    selectedWorkoutType = workoutType
                    completedExerciseIds = emptySet()
                    workoutStarted = false
                }
            )
            TodayWorkoutCard(
                difficulty = selectedDifficulty,
                plan = selectedPlan,
                progress = progress,
                workoutStarted = workoutStarted,
                onStartWorkout = {
                    activeWorkoutStore.clear()
                    activeWorkoutState = null
                    completedExerciseIds = emptySet()
                    workoutStarted = true
                }
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "TODAY'S MOVES",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                selectedPlan.phases.forEachIndexed { phaseIndex, phase ->
                    PhaseHeader(
                        phaseNumber = phaseIndex + 1,
                        title = phase.title,
                        restSeconds = selectedPlan.exerciseRestSeconds(phaseIndex)
                    )
                    phase.exercises.forEachIndexed { exerciseIndex, exercise ->
                        val displayNumber = selectedPlan.phases
                            .take(phaseIndex)
                            .sumOf { it.exercises.size } + exerciseIndex + 1
                        ExerciseCard(
                            exercise = exercise,
                            displayNumber = displayNumber,
                            completed = exercise.id in completedExerciseIds,
                            onToggle = {
                                completedExerciseIds = if (exercise.id in completedExerciseIds) {
                                    completedExerciseIds - exercise.id
                                } else {
                                    completedExerciseIds + exercise.id
                                }
                            }
                        )
                    }
                }
            }
            MotivationCard(
                completedCount = completedExerciseIds.size,
                totalCount = selectedPlan.exercises.size
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PhaseHeader(
    phaseNumber: Int,
    title: String,
    restSeconds: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "PHASE $phaseNumber  •  ${title.uppercase()}",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp
        )
        Text(
            text = "${restSeconds}s rest",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun DifficultySelector(
    selectedDifficulty: Difficulty,
    onDifficultySelected: (Difficulty) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "CHOOSE YOUR LEVEL",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Difficulty.entries.forEach { difficulty ->
                val selected = difficulty == selectedDifficulty
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onDifficultySelected(difficulty) },
                    color = if (selected) ForestGreen else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = if (selected) 0.dp else 1.dp
                ) {
                    Text(
                        text = difficulty.label,
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutTypeSelector(
    selectedWorkoutType: WorkoutType,
    onWorkoutTypeSelected: (WorkoutType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "CHOOSE YOUR WORKOUT",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WorkoutType.entries.forEach { workoutType ->
                val selected = workoutType == selectedWorkoutType
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onWorkoutTypeSelected(workoutType) },
                    color = if (selected) ForestGreen else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = if (selected) 0.dp else 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = workoutType.label.uppercase(),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = workoutType.description,
                            color = if (selected) {
                                Color.White.copy(alpha = 0.78f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "BODYFLOW",
                color = ForestGreen,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )
            Text(
                text = "Ready to move?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "No equipment. Just you.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(ForestGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "BF",
                color = Color.White,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun WeeklySummary(stats: WorkoutStats) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Mint),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            SummaryValue(value = stats.streakDays.toString(), label = "DAY STREAK")
            SummaryValue(value = stats.workoutsThisWeek.toString(), label = "THIS WEEK")
            SummaryValue(value = stats.totalMinutes.toString(), label = "MINUTES")
        }
    }
}

@Composable
private fun BodyWeightCard(
    bodyWeightKg: Int,
    onChange: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "BODY WEIGHT",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "$bodyWeightKg kg",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
            }
            TextButton(onClick = onChange) {
                Text("CHANGE", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BodyWeightDialog(
    currentWeightKg: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedWeight by remember(currentWeightKg) { mutableStateOf(currentWeightKg) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your body weight", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "$selectedWeight kg",
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(-5, -1, 1, 5).forEach { change ->
                        TextButton(
                            onClick = {
                                selectedWeight = (selectedWeight + change).coerceIn(30, 250)
                            }
                        ) {
                            Text(
                                text = if (change > 0) "+$change" else change.toString(),
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
                Text(
                    text = "Used only to estimate calories. The result can differ from your actual burn.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedWeight) }) {
                Text("SAVE", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL")
            }
        }
    )
}

@Composable
private fun ResumeWorkoutDialog(
    state: ActiveWorkoutState,
    onResume: () -> Unit,
    onDiscard: () -> Unit
) {
    val plan = when (state.workoutType) {
        WorkoutType.WorkoutOne -> strengthWorkoutPlans[state.difficulty]
        WorkoutType.Cardio -> cardioWorkoutPlans[state.difficulty]
    }
    val workoutPhase = plan?.phases?.getOrNull(state.phaseIndex)
    val exercise = workoutPhase?.exercises?.getOrNull(state.exerciseIndex)

    AlertDialog(
        onDismissRequest = { },
        title = { Text("Resume your workout?", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${state.difficulty.label} • ${state.workoutType.label}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = plan?.title ?: "Saved workout",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Phase ${state.phaseIndex + 1} • ${exercise?.name ?: workoutPhase?.title.orEmpty()}"
                )
                Text(
                    text = "${state.secondsRemaining.toClockTime()} remaining • " +
                        "${state.completedExerciseIds.size} exercises completed",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "The timer will stay paused until you press Resume.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onResume) {
                Text("RESUME", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDiscard) {
                Text("DISCARD")
            }
        }
    )
}

@Composable
private fun WorkoutHistoryScreen(
    modifier: Modifier = Modifier,
    stats: WorkoutStats,
    history: List<WorkoutHistoryEntry>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TextButton(onClick = onBack) {
                Text("← BACK", fontWeight = FontWeight.Bold)
            }
            Text(
                text = "WORKOUT HISTORY",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Your completed sessions and progress",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            WeeklySummary(stats)

            if (history.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "NO COMPLETED WORKOUTS YET",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Finish your first workout and it will appear here.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                history.forEach { entry ->
                    WorkoutHistoryCard(entry)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun WorkoutHistoryCard(entry: WorkoutHistoryEntry) {
    val completion = if (entry.totalExercises > 0) {
        entry.completedExercises.toFloat() / entry.totalExercises
    } else {
        0f
    }
    val dateText = remember(entry.timestamp) {
        SimpleDateFormat("d MMM yyyy • HH:mm", Locale.getDefault())
            .format(Date(entry.timestamp))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${entry.difficulty.uppercase()} • ${entry.workoutName.uppercase()}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "${entry.durationMinutes} min",
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = dateText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
            LinearProgressIndicator(
                progress = { completion.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            )
            Text(
                text = "${entry.completedExercises} of ${entry.totalExercises} exercises  •  " +
                    "${(completion * 100).toInt()}% complete",
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${entry.skippedExercises} skipped",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
            if (entry.caloriesBurned > 0) {
                Text(
                    text = "≈ ${entry.caloriesBurned} kcal burned",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun SummaryValue(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = ForestGreen,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = label,
            color = ForestGreen.copy(alpha = 0.72f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp
        )
    }
}

@Composable
private fun TodayWorkoutCard(
    difficulty: Difficulty,
    plan: WorkoutPlan,
    progress: Float,
    workoutStarted: Boolean,
    onStartWorkout: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ForestGreen),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODAY'S WORKOUT",
                    color = Mint,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = difficulty.label.uppercase(),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = plan.title,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${plan.phases.size} phases  •  ${plan.exercises.size} exercises  •  About ${plan.minutes} min",
                color = Color.White.copy(alpha = 0.72f)
            )
            Text(
                text = "${plan.workSeconds}s work  •  25 → 20 → 15s rest",
                color = Mint,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = Mint,
                trackColor = Color.White.copy(alpha = 0.18f)
            )
            Text(
                text = "${(progress * 100).toInt()}% complete",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
            Button(
                onClick = onStartWorkout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmCream,
                    contentColor = ForestGreen
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (workoutStarted) "WORKOUT IN PROGRESS" else "START WORKOUT",
                    modifier = Modifier.padding(vertical = 5.dp),
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

@Composable
private fun IntervalWorkoutScreen(
    modifier: Modifier = Modifier,
    plan: WorkoutPlan,
    difficulty: Difficulty,
    workoutType: WorkoutType,
    bodyWeightKg: Int,
    workoutStats: WorkoutStats,
    restoredState: ActiveWorkoutState?,
    onActiveStateChanged: (ActiveWorkoutState) -> Unit,
    onActiveStateCleared: () -> Unit,
    onExerciseCompleted: (Int) -> Unit,
    onExerciseUncompleted: (Int) -> Unit,
    onExercisesUncompleted: (List<Int>) -> Unit,
    onWorkoutFinished: (WorkoutResult) -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit
) {
    val activity = LocalContext.current as? Activity

    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    BackHandler(onBack = onExit)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "ACTIVE SESSION",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.8.sp
            )
            Text(
                text = plan.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${plan.phases.size} phases  •  ${plan.workSeconds}s work  •  60s phase rest",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
            IntervalTimer(
                plan = plan,
                difficulty = difficulty,
                workoutType = workoutType,
                bodyWeightKg = bodyWeightKg,
                workoutStats = workoutStats,
                restoredState = restoredState,
                onActiveStateChanged = onActiveStateChanged,
                onActiveStateCleared = onActiveStateCleared,
                onExerciseCompleted = onExerciseCompleted,
                onExerciseUncompleted = onExerciseUncompleted,
                onExercisesUncompleted = onExercisesUncompleted,
                onWorkoutFinished = onWorkoutFinished,
                onRestart = onRestart
            )
            Button(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("END WORKOUT", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun IntervalTimer(
    plan: WorkoutPlan,
    difficulty: Difficulty,
    workoutType: WorkoutType,
    bodyWeightKg: Int,
    workoutStats: WorkoutStats,
    restoredState: ActiveWorkoutState?,
    onActiveStateChanged: (ActiveWorkoutState) -> Unit,
    onActiveStateCleared: () -> Unit,
    onExerciseCompleted: (Int) -> Unit,
    onExerciseUncompleted: (Int) -> Unit,
    onExercisesUncompleted: (List<Int>) -> Unit,
    onWorkoutFinished: (WorkoutResult) -> Unit,
    onRestart: () -> Unit
) {
    val context = LocalContext.current
    var speechReady by remember { mutableStateOf(false) }
    val alerts = remember { WorkoutAlertPlayer(context) { speechReady = true } }
    val restoredPhaseIndex = restoredState?.phaseIndex
        ?.coerceIn(0, plan.phases.lastIndex) ?: 0
    val restoredExerciseIndex = restoredState?.exerciseIndex
        ?.coerceIn(0, plan.phases[restoredPhaseIndex].exercises.lastIndex) ?: 0
    var currentPhaseIndex by remember(plan, restoredState) { mutableStateOf(restoredPhaseIndex) }
    var currentExerciseIndex by remember(plan, restoredState) {
        mutableStateOf(restoredExerciseIndex)
    }
    var phase by remember(plan, restoredState) {
        mutableStateOf(restoredState?.phase ?: IntervalPhase.Work)
    }
    var secondsRemaining by remember(plan, restoredState) {
        mutableStateOf(restoredState?.secondsRemaining ?: plan.workSeconds)
    }
    var elapsedSeconds by remember(plan, restoredState) {
        mutableStateOf(restoredState?.elapsedSeconds ?: 0)
    }
    var paused by remember(plan, restoredState) { mutableStateOf(restoredState != null) }
    var alertsEnabled by remember(plan, restoredState) {
        mutableStateOf(restoredState?.alertsEnabled ?: true)
    }
    var instructionExercise by remember { mutableStateOf<String?>(null) }
    var completedInTimer by remember(plan, restoredState) {
        mutableStateOf(restoredState?.completedExerciseIds ?: emptySet())
    }
    var skippedInTimer by remember(plan, restoredState) {
        mutableStateOf(restoredState?.skippedExerciseIds ?: emptySet())
    }
    var workoutRecorded by remember(plan) { mutableStateOf(false) }
    var workoutCalories by remember(plan) { mutableStateOf(0) }

    DisposableEffect(alerts) {
        onDispose { alerts.release() }
    }

    LaunchedEffect(
        phase,
        currentPhaseIndex,
        currentExerciseIndex,
        secondsRemaining,
        elapsedSeconds,
        alertsEnabled,
        completedInTimer,
        skippedInTimer
    ) {
        if (phase != IntervalPhase.Finished) {
            onActiveStateChanged(
                ActiveWorkoutState(
                    difficulty = difficulty,
                    workoutType = workoutType,
                    phase = phase,
                    phaseIndex = currentPhaseIndex,
                    exerciseIndex = currentExerciseIndex,
                    secondsRemaining = secondsRemaining,
                    elapsedSeconds = elapsedSeconds,
                    completedExerciseIds = completedInTimer,
                    skippedExerciseIds = skippedInTimer,
                    alertsEnabled = alertsEnabled
                )
            )
        } else {
            onActiveStateCleared()
        }
    }

    LaunchedEffect(phase, currentPhaseIndex, currentExerciseIndex, alertsEnabled, speechReady) {
        if (!alertsEnabled || !speechReady) return@LaunchedEffect
        when (phase) {
            IntervalPhase.Work -> alerts.announceWork(
                plan.phases[currentPhaseIndex].exercises[currentExerciseIndex].name
            )
            IntervalPhase.Rest -> alerts.announceRest(
                plan.phases[currentPhaseIndex].exercises[currentExerciseIndex + 1].name
            )
            IntervalPhase.PhaseRest -> alerts.announcePhaseRest(
                plan.phases[currentPhaseIndex + 1].title
            )
            IntervalPhase.Finished -> alerts.announceFinished()
        }
    }

    LaunchedEffect(secondsRemaining, phase, alertsEnabled, paused) {
        if (alertsEnabled && !paused && phase != IntervalPhase.Finished && secondsRemaining in 1..3) {
            alerts.announceCountdown(secondsRemaining)
        }
    }

    LaunchedEffect(
        secondsRemaining,
        paused,
        phase,
        currentPhaseIndex,
        currentExerciseIndex,
        plan
    ) {
        if (paused || phase == IntervalPhase.Finished) return@LaunchedEffect

        if (secondsRemaining > 0) {
            delay(1_000)
            secondsRemaining -= 1
            elapsedSeconds += 1
        } else if (phase == IntervalPhase.Work) {
            val currentPhase = plan.phases[currentPhaseIndex]
            val completedExerciseId = currentPhase.exercises[currentExerciseIndex].id
            val updatedCompleted = completedInTimer + completedExerciseId
            val updatedSkipped = skippedInTimer - completedExerciseId
            onExerciseCompleted(completedExerciseId)
            completedInTimer = updatedCompleted
            skippedInTimer = updatedSkipped
            if (currentExerciseIndex == currentPhase.exercises.lastIndex) {
                if (currentPhaseIndex == plan.phases.lastIndex) {
                    phase = IntervalPhase.Finished
                    workoutRecorded = true
                    val elapsedMinutes = (elapsedSeconds / 60).coerceAtLeast(1)
                    val estimatedCalories = estimateCalories(
                        difficulty = difficulty,
                        bodyWeightKg = bodyWeightKg,
                        durationMinutes = elapsedMinutes
                    )
                    workoutCalories = estimatedCalories
                    onWorkoutFinished(
                        WorkoutResult(
                            durationMinutes = elapsedMinutes,
                            completedExercises = updatedCompleted.size,
                            skippedExercises = updatedSkipped.size,
                            totalExercises = plan.exercises.size,
                            caloriesBurned = estimatedCalories
                        )
                    )
                } else {
                    phase = IntervalPhase.PhaseRest
                    secondsRemaining = 60
                }
            } else {
                phase = IntervalPhase.Rest
                secondsRemaining = plan.exerciseRestSeconds(currentPhaseIndex)
            }
        } else if (phase == IntervalPhase.Rest) {
            currentExerciseIndex += 1
            phase = IntervalPhase.Work
            secondsRemaining = plan.workSeconds
        } else {
            currentPhaseIndex += 1
            currentExerciseIndex = 0
            phase = IntervalPhase.Work
            secondsRemaining = plan.workSeconds
        }
    }

    val phaseDuration = when (phase) {
        IntervalPhase.Work -> plan.workSeconds
        IntervalPhase.Rest -> plan.exerciseRestSeconds(currentPhaseIndex)
        IntervalPhase.PhaseRest -> 60
        IntervalPhase.Finished -> 1
    }
    val timerProgress = secondsRemaining.toFloat() / phaseDuration
    val currentExercise = plan.phases[currentPhaseIndex].exercises[currentExerciseIndex]
    val guideExerciseName = when (phase) {
        IntervalPhase.Work -> currentExercise.name
        IntervalPhase.Rest -> plan.phases[currentPhaseIndex]
            .exercises[currentExerciseIndex + 1].name
        else -> null
    }
    val displayedInstructions = guideExerciseName?.let(::instructionsFor)
    val phaseColor = when (phase) {
        IntervalPhase.Rest -> Color(0xFFFFA15C)
        IntervalPhase.PhaseRest -> Color(0xFF68C5FF)
        else -> MaterialTheme.colorScheme.primary
    }

    fun showWork(phaseIndex: Int, exerciseIndex: Int) {
        currentPhaseIndex = phaseIndex
        currentExerciseIndex = exerciseIndex
        phase = IntervalPhase.Work
        secondsRemaining = plan.workSeconds
        paused = false
    }

    fun goToPreviousExercise() {
        when {
            phase == IntervalPhase.Rest || phase == IntervalPhase.PhaseRest || phase == IntervalPhase.Finished -> {
                onExerciseUncompleted(currentExercise.id)
                completedInTimer = completedInTimer - currentExercise.id
                skippedInTimer = skippedInTimer - currentExercise.id
                showWork(currentPhaseIndex, currentExerciseIndex)
            }
            currentExerciseIndex > 0 -> {
                val previousIndex = currentExerciseIndex - 1
                onExerciseUncompleted(plan.phases[currentPhaseIndex].exercises[previousIndex].id)
                completedInTimer = completedInTimer - plan.phases[currentPhaseIndex].exercises[previousIndex].id
                skippedInTimer = skippedInTimer - plan.phases[currentPhaseIndex].exercises[previousIndex].id
                showWork(currentPhaseIndex, previousIndex)
            }
            currentPhaseIndex > 0 -> {
                val previousPhaseIndex = currentPhaseIndex - 1
                val previousExerciseIndex = plan.phases[previousPhaseIndex].exercises.lastIndex
                onExerciseUncompleted(
                    plan.phases[previousPhaseIndex].exercises[previousExerciseIndex].id
                )
                completedInTimer = completedInTimer -
                    plan.phases[previousPhaseIndex].exercises[previousExerciseIndex].id
                skippedInTimer = skippedInTimer -
                    plan.phases[previousPhaseIndex].exercises[previousExerciseIndex].id
                showWork(previousPhaseIndex, previousExerciseIndex)
            }
            else -> showWork(0, 0)
        }
    }

    fun restartCurrentExercise() {
        onExerciseUncompleted(currentExercise.id)
        completedInTimer = completedInTimer - currentExercise.id
        skippedInTimer = skippedInTimer - currentExercise.id
        showWork(currentPhaseIndex, currentExerciseIndex)
    }

    fun restartCurrentPhase() {
        val phaseExerciseIds = plan.phases[currentPhaseIndex].exercises.map { it.id }
        onExercisesUncompleted(phaseExerciseIds)
        completedInTimer = completedInTimer - phaseExerciseIds.toSet()
        skippedInTimer = skippedInTimer - phaseExerciseIds.toSet()
        showWork(currentPhaseIndex, 0)
    }

    fun skipCurrentInterval() {
        paused = false
        when (phase) {
            IntervalPhase.Work -> {
                val currentWorkoutPhase = plan.phases[currentPhaseIndex]
                skippedInTimer = skippedInTimer + currentExercise.id
                completedInTimer = completedInTimer - currentExercise.id
                if (currentExerciseIndex == currentWorkoutPhase.exercises.lastIndex) {
                    if (currentPhaseIndex == plan.phases.lastIndex) {
                        phase = IntervalPhase.Finished
                    } else {
                        phase = IntervalPhase.PhaseRest
                        secondsRemaining = 60
                    }
                } else {
                    phase = IntervalPhase.Rest
                    secondsRemaining = plan.exerciseRestSeconds(currentPhaseIndex)
                }
            }
            IntervalPhase.Rest -> showWork(currentPhaseIndex, currentExerciseIndex + 1)
            IntervalPhase.PhaseRest -> showWork(currentPhaseIndex + 1, 0)
            IntervalPhase.Finished -> Unit
        }
    }

    instructionExercise?.let { exerciseName ->
        ExerciseInstructionsDialog(
            exerciseName = exerciseName,
            onDismiss = { instructionExercise = null }
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (phase == IntervalPhase.Finished) {
                Text(
                    text = if (workoutRecorded) "WORKOUT COMPLETE" else "WORKOUT ENDED",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = if (workoutRecorded) {
                        "Strong work! Your workout has been saved."
                    } else {
                        "You reached the end, but skipped intervals are not added to your statistics."
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                val elapsedMinutes = (elapsedSeconds / 60).coerceAtLeast(1)
                Text(
                    text = "${completedInTimer.size} of ${plan.exercises.size} exercises completed",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${skippedInTimer.size} skipped  •  $elapsedMinutes min  •  ${workoutStats.streakDays}-day streak",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (workoutRecorded) {
                    Text(
                        text = "≈ $workoutCalories kcal burned",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Estimated from $bodyWeightKg kg, workout level and duration",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = if (workoutRecorded) "Progress saved" else "Statistics not changed",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = {
                        currentPhaseIndex = 0
                        currentExerciseIndex = 0
                        phase = IntervalPhase.Work
                        secondsRemaining = plan.workSeconds
                        paused = false
                        completedInTimer = emptySet()
                        skippedInTimer = emptySet()
                        elapsedSeconds = 0
                        workoutRecorded = false
                        workoutCalories = 0
                        onRestart()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("RESTART WORKOUT", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = when (phase) {
                        IntervalPhase.Work -> "WORK"
                        IntervalPhase.Rest -> "REST"
                        IntervalPhase.PhaseRest -> "PHASE REST"
                        IntervalPhase.Finished -> ""
                    },
                    color = phaseColor,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                guideExerciseName?.let { exerciseName ->
                    ExerciseGuideAnimation(exerciseName)
                }
                Text(
                    text = secondsRemaining.toClockTime(),
                    color = phaseColor,
                    fontSize = 58.sp,
                    lineHeight = 62.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = when (phase) {
                        IntervalPhase.Work -> currentExercise.name
                        IntervalPhase.Rest -> {
                            "Next: ${plan.phases[currentPhaseIndex].exercises[currentExerciseIndex + 1].name}"
                        }
                        IntervalPhase.PhaseRest -> {
                            "Next: Phase ${currentPhaseIndex + 2} • ${plan.phases[currentPhaseIndex + 1].title}"
                        }
                        IntervalPhase.Finished -> ""
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                displayedInstructions?.let { instructions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExerciseVariationCard(
                            label = "EASIER",
                            description = instructions.easier,
                            modifier = Modifier.weight(1f)
                        )
                        ExerciseVariationCard(
                            label = "HARDER",
                            description = instructions.harder,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    text = "Phase ${currentPhaseIndex + 1} of ${plan.phases.size}  •  " +
                        "Exercise ${currentExerciseIndex + 1} of ${plan.phases[currentPhaseIndex].exercises.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = {
                        instructionExercise = guideExerciseName ?: currentExercise.name
                    }
                ) {
                    Text("HOW TO", fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                }
                LinearProgressIndicator(
                    progress = { timerProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = phaseColor,
                    trackColor = phaseColor.copy(alpha = 0.15f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { goToPreviousExercise() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("BACK", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { skipCurrentInterval() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("SKIP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { restartCurrentExercise() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("RESTART EXERCISE", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { restartCurrentPhase() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("RESTART PHASE", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            paused = !paused
                            if (alertsEnabled) {
                                alerts.announceStatus(if (paused) "Paused" else "Resume")
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (paused) MaterialTheme.colorScheme.primary else WarmCream,
                            contentColor = if (paused) MaterialTheme.colorScheme.onPrimary else ForestGreen
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (paused) "RESUME" else "PAUSE",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = {
                            alertsEnabled = !alertsEnabled
                            if (alertsEnabled) alerts.announceStatus("Sound on")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (alertsEnabled) MaterialTheme.colorScheme.primary else WarmCream,
                            contentColor = if (alertsEnabled) MaterialTheme.colorScheme.onPrimary else ForestGreen
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (alertsEnabled) "SOUND ON" else "SOUND OFF",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseVariationCard(
    label: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp
            )
            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ExerciseInstructionsDialog(
    exerciseName: String,
    onDismiss: () -> Unit
) {
    val instructions = instructionsFor(exerciseName)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(exerciseName, fontWeight = FontWeight.Black)
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("HOW TO", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                instructions.steps.forEachIndexed { index, step ->
                    Text("${index + 1}. $step")
                }
                InstructionSection("BREATHING", instructions.breathing)
                InstructionSection("AVOID", instructions.commonMistake)
                InstructionSection("EASIER", instructions.easier)
                InstructionSection("HARDER", instructions.harder)
                InstructionSection("MUSCLES", instructions.muscles)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("GOT IT", fontWeight = FontWeight.Black)
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun InstructionSection(title: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp
        )
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun Int.toClockTime(): String = "%02d:%02d".format(this / 60, this % 60)

private class WorkoutAlertPlayer(
    context: Context,
    private val onReady: () -> Unit
) : TextToSpeech.OnInitListener {
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
    private val textToSpeech = TextToSpeech(context.applicationContext, this)
    private var speechReady = false

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return

        val languageResult = textToSpeech.setLanguage(Locale.US)
        speechReady = languageResult != TextToSpeech.LANG_MISSING_DATA &&
            languageResult != TextToSpeech.LANG_NOT_SUPPORTED
        textToSpeech.setSpeechRate(1.05f)
        textToSpeech.setPitch(1.0f)
        if (speechReady) onReady()
    }

    fun announceWork(exerciseName: String) {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 220)
        speak("Work. $exerciseName")
    }

    fun announceRest(nextExerciseName: String) {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
        speak("Rest. Next exercise, $nextExerciseName")
    }

    fun announcePhaseRest(nextPhaseName: String) {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 350)
        speak("Phase complete. Rest for one minute. Next phase, $nextPhaseName")
    }

    fun announceCountdown(seconds: Int) {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
        speak(seconds.toString())
    }

    fun announceFinished() {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 500)
        speak("Workout complete. Strong work!")
    }

    fun announceStatus(message: String) {
        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
        speak(message)
    }

    private fun speak(message: String) {
        if (!speechReady) return
        textToSpeech.speak(message, TextToSpeech.QUEUE_FLUSH, null, "workout-alert")
    }

    fun release() {
        textToSpeech.stop()
        textToSpeech.shutdown()
        toneGenerator.release()
    }
}

@Composable
private fun ExerciseGuideAnimation(exerciseName: String) {
    val motionFrames = motionFramesFor(exerciseName)
    if (motionFrames != null) {
        var frameIndex by remember(exerciseName) { mutableStateOf(0) }

        LaunchedEffect(exerciseName) {
            while (true) {
                delay(170)
                frameIndex = (frameIndex + 1) % motionFrames.size
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(motionFrames[frameIndex]),
                contentDescription = "$exerciseName movement demonstration",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        return
    }

    val guide = exerciseGuideFor(exerciseName) ?: return
    val transition = rememberInfiniteTransition(label = "exercise guide")
    val endPoseAlpha by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pose crossfade"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(155.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(guide.startImage),
            contentDescription = "$exerciseName starting position",
            modifier = Modifier
                .fillMaxSize()
                .alpha(1f - endPoseAlpha),
            contentScale = ContentScale.Fit
        )
        Image(
            painter = painterResource(guide.endImage),
            contentDescription = "$exerciseName ending position",
            modifier = Modifier
                .fillMaxSize()
                .alpha(endPoseAlpha),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun ExerciseCard(
    exercise: Exercise,
    displayNumber: Int,
    completed: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        colors = CardDefaults.cardColors(
            containerColor = if (completed) Mint.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (completed) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (completed) ForestGreen else WarmCream),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (completed) "✓" else displayNumber.toString(),
                    color = if (completed) Color.White else ForestGreen,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(
                    text = exercise.name,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = exercise.prescription,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
            Text(
                text = exercise.focus,
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.7.sp
            )
        }
    }
}

@Composable
private fun MotivationCard(completedCount: Int, totalCount: Int) {
    val message = when (completedCount) {
        0 -> "Small steps build strong habits. Start with one movement."
        in 1 until totalCount -> "Great momentum. Keep going—you are ${totalCount - completedCount} moves away."
        else -> "Workout complete. Strong work today!"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = WarmCream,
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(18.dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FitnessDashboardPreview() {
    BodyweightFitnessTheme(dynamicColor = false) {
        FitnessDashboard()
    }
}
