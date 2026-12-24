package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.data.FitLifeRepository
import com.example.data.HealthLog
import com.example.data.Meal
import com.example.data.PersonalGoal
import com.example.data.SavedMeal
import com.example.data.UserProfile
import com.example.data.Workout
import com.example.data.WorkoutLog
import com.example.ui.components.FitLifeAsyncBanner
import com.example.ui.components.FitLifeCard
import com.example.ui.components.HealthDisclaimerBanner
import com.example.ui.components.MetricRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.SourceTypeBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAttributionFooter
import com.example.ui.components.drawableForImageKey
import com.example.ui.components.formatZar
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanHydration
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.LavenderSleep
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    profile: UserProfile,
    workouts: List<Workout>,
    meals: List<Meal>,
    workoutLogs: List<WorkoutLog>,
    savedMeals: List<SavedMeal>,
    healthLogs: List<HealthLog>,
    goals: List<PersonalGoal>,
    announcements: List<Announcement>,
    onQuickAddWater: (Double) -> Unit,
    onNavigateWorkouts: () -> Unit,
    onNavigateNutrition: () -> Unit,
    onNavigateGoals: () -> Unit,
    onNavigateTracker: () -> Unit
) {
    val todayKey = remember { FitLifeRepository.todayDateKey() }
    val todayPretty = remember { SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()) }

    val todayWaterMl = remember(healthLogs, todayKey) {
        healthLogs.filter { it.logType == "WATER" && it.dateKey == todayKey }.sumOf { it.value }
    }
    val todaySteps = remember(healthLogs, todayKey) {
        healthLogs.filter { it.logType == "STEPS" && it.dateKey == todayKey }.sumOf { it.value }
    }
    val latestSleepHrs = remember(healthLogs) {
        healthLogs.firstOrNull { it.logType == "SLEEP" }?.value
    }
    val todayWorkouts = remember(workoutLogs, todayKey) {
        workoutLogs.filter { it.dateKey == todayKey }
    }
    val recommendedWorkout = remember(workouts, profile) {
        workouts.firstOrNull {
            (it.environment == profile.environment || it.environment == "Both") &&
                (it.difficulty == profile.experienceLevel || profile.experienceLevel == "Beginner" && it.beginnerFriendly)
        } ?: workouts.firstOrNull()
    }
    val activeGoals = remember(goals) { goals.filter { it.status == "ACTIVE" } }
    val savedCalories = remember(savedMeals) { savedMeals.sumOf { it.calories } }
    val avgMealZar = remember(meals) {
        if (meals.isEmpty()) 0.0 else meals.map { it.estimatedCostZar }.average()
    }

    val firstName = profile.fullName.trim().substringBefore(" ").ifBlank { "Athlete" }
    val waterProgress = (todayWaterMl / profile.dailyWaterTargetMl.coerceAtLeast(1000L)).toFloat().coerceIn(0f, 1f)
    val stepProgress = (todaySteps / profile.dailyStepTarget.coerceAtLeast(1000L)).toFloat().coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = todayPretty.uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricGreen
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Welcome, $firstName",
                        style = MaterialTheme.typography.displayMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Goal: ${profile.primaryGoal} • ${profile.environment}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSecondary
                    )
                }
                StatusPill(
                    text = if (profile.membershipTier == "PREMIUM") "PRO" else "FREE",
                    textColor = if (profile.membershipTier == "PREMIUM") ObsidianBlack else ElectricGreen,
                    containerColor = if (profile.membershipTier == "PREMIUM") ElectricGreen else ElectricGreenContainer
                )
            }
        }

        // Daily Recommended Workout Hero Banner
        if (recommendedWorkout != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(206.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .clickable { onNavigateWorkouts() }
                        .testTag("dashboard_daily_workout_card")
                ) {
                    FitLifeAsyncBanner(
                        drawableRes = drawableForImageKey(recommendedWorkout.imageKey),
                        contentDescription = recommendedWorkout.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianBlack.copy(alpha = 0.25f),
                                        ObsidianBlack.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatusPill(
                                text = "DAILY PICK • ${recommendedWorkout.environment.uppercase(Locale.getDefault())}",
                                textColor = ObsidianBlack,
                                containerColor = ElectricGreen,
                                icon = Icons.Rounded.Bolt
                            )
                            if (todayWorkouts.isNotEmpty()) {
                                StatusPill(
                                    text = "${todayWorkouts.size} DONE TODAY",
                                    textColor = PureWhite,
                                    containerColor = ObsidianBlack.copy(alpha = 0.72f),
                                    icon = Icons.Rounded.CheckCircle
                                )
                            }
                        }
                        Column {
                            Text(
                                text = recommendedWorkout.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = PureWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${recommendedWorkout.durationMinutes} min  •  ${recommendedWorkout.difficulty}  •  ~${recommendedWorkout.estimatedCalories} kcal est.",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricGreen
                            )
                        }
                    }
                }
            }
        }

        // Quick Water Tracker
        item {
            FitLifeCard(containerColor = CharcoalElevated) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MetricRing(
                                progress = waterProgress,
                                color = CyanHydration,
                                size = 62.dp,
                                strokeWidth = 6.dp
                            ) {
                                Icon(
                                    Icons.Rounded.WaterDrop,
                                    contentDescription = "Water progress",
                                    tint = CyanHydration,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("Hydration Today", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                                Text(
                                    text = "${todayWaterMl.toInt()} / ${profile.dailyWaterTargetMl} mL",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                                    color = CyanHydration
                                )
                                Text(
                                    text = "${(waterProgress * 100).toInt()}% of daily goal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistSecondary
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onQuickAddWater(250.0) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanContainer,
                                contentColor = CyanHydration
                            ),
                            border = BorderStroke(1.dp, CyanHydration.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("quick_water_250")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("250 mL", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { onQuickAddWater(500.0) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricGreen,
                                contentColor = ObsidianBlack
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("quick_water_500")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("500 mL", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Steps & Sleep Bento Pair
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FitLifeCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateTracker
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ElectricGreenContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(18.dp))
                            }
                            SourceTypeBadge(if (todaySteps > 0) "ESTIMATE" else "VERIFIED")
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Steps", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                        Text(
                            text = "${todaySteps.toInt()}",
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily),
                            color = PureWhite
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { stepProgress },
                            color = ElectricGreen,
                            trackColor = CharcoalElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Target: ${profile.dailyStepTarget}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                    }
                }

                FitLifeCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateTracker
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(LavenderContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.NightlightRound, contentDescription = null, tint = LavenderSleep, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Latest Sleep", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                        Text(
                            text = if (latestSleepHrs != null) String.format(Locale.US, "%.1fh", latestSleepHrs) else "—",
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily),
                            color = PureWhite
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (latestSleepHrs != null) "Tap to log sleep" else "No sleep logged yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )
                    }
                }
            }
        }

        // Nutrition Summary Card
        item {
            SectionHeader(
                title = "Nutrition Summary",
                subtitle = "Affordable South African food guide",
                trailingText = "OPEN",
                onTrailingClick = onNavigateNutrition
            )
            Spacer(Modifier.height(8.dp))
            FitLifeCard(onClick = onNavigateNutrition) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ElectricGreenContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (savedMeals.isEmpty()) "Daily target: ${profile.dailyCalorieTarget} kcal" else "${savedMeals.size} saved • ~$savedCalories kcal est.",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite
                        )
                        Text(
                            text = "${meals.size} SA meals available • avg ${formatZar(avgMealZar)}/serving",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                        if (profile.allergies.isNotEmpty()) {
                            Text(
                                text = "Watching allergies: ${profile.allergies.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricGreen
                            )
                        }
                    }
                }
            }
        }

        // Active Goals Snapshot
        item {
            SectionHeader(
                title = "Personal Goals",
                subtitle = "${activeGoals.size} active • ${workoutLogs.size} total workouts logged",
                trailingText = "MANAGE",
                onTrailingClick = onNavigateGoals
            )
            Spacer(Modifier.height(8.dp))
            if (activeGoals.isEmpty()) {
                FitLifeCard(containerColor = CharcoalElevated) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Set your first realistic goal", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                            Text("Track steady habits, steps, or measurements weekly.", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                        }
                        Spacer(Modifier.width(12.dp))
                        OutlinedButton(
                            onClick = onNavigateGoals,
                            border = BorderStroke(1.dp, ElectricGreen),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add", color = ElectricGreen)
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeGoals.take(2).forEach { goal ->
                        val ratio = (goal.currentValue / goal.targetValue.coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
                        FitLifeCard(onClick = onNavigateGoals) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(goal.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    Text(
                                        "${goal.currentValue.toInt()} / ${goal.targetValue.toInt()} ${goal.unit}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricGreen
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = ElectricGreen,
                                    trackColor = CharcoalElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Motivation / Coach Note
        if (announcements.isNotEmpty()) {
            val tip = announcements.first()
            item {
                FitLifeCard(
                    containerColor = ElectricGreenContainer.copy(alpha = 0.6f),
                    borderColor = ElectricGreen.copy(alpha = 0.35f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(tip.category, style = MaterialTheme.typography.labelSmall, color = ElectricGreen)
                        Spacer(Modifier.height(4.dp))
                        Text(tip.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Spacer(Modifier.height(4.dp))
                        Text(tip.message, style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.88f))
                    }
                }
            }
        }

        // Completed workouts summary
        item {
            FitLifeCard(onClick = onNavigateWorkouts) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = ElectricGreen)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Workout Progress", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        Text(
                            if (workoutLogs.isEmpty()) "No completed workouts yet. Tap to begin your first session."
                            else "${workoutLogs.size} sessions completed • ${workoutLogs.sumOf { it.durationMinutes }} total minutes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                    }
                }
            }
        }

        item { HealthDisclaimerBanner() }
        item { StudioAttributionFooter() }
    }
}
