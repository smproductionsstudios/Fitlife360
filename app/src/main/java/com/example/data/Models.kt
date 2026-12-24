package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_BOOTSTRAP_EMAIL = "sandilemasukuproductions@gmail.com"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val age: Long = 25L,
    val gender: String = "",
    val heightCm: Double = 170.0,
    val weightKg: Double = 70.0,
    val experienceLevel: String = "Beginner",
    val primaryGoal: String = "General Wellness",
    val environment: String = "Both",
    val dietaryPreferences: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val membershipTier: String = "FREE",
    val onboardingComplete: Boolean = false,
    val dailyWaterTargetMl: Long = 2500L,
    val dailyStepTarget: Long = 8000L,
    val dailyCalorieTarget: Long = 2000L,
    val reminderWorkouts: Boolean = true,
    val reminderHydration: Boolean = true,
    val reminderMotivation: Boolean = true,
    val workoutReminderTime: String = "06:30",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val workoutId: String = "",
    val workoutTitle: String = "",
    val category: String = "",
    val durationMinutes: Long = 0L,
    val estimatedCalories: Long = 0L,
    val difficulty: String = "Beginner",
    val sourceType: String = "ESTIMATE",
    val notes: String = "",
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedMeal(
    @DocumentId val id: String = "",
    val mealId: String = "",
    val title: String = "",
    val mealType: String = "Lunch",
    val calories: Long = 0L,
    val proteinG: Long = 0L,
    val carbsG: Long = 0L,
    val fatsG: Long = 0L,
    val estimatedCostZar: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShoppingItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val quantity: String = "1 unit",
    val category: String = "Pantry",
    val estimatedCostZar: Double = 0.0,
    val purchased: Boolean = false,
    val sourceMealTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PersonalGoal(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Habit",
    val targetValue: Double = 10.0,
    val currentValue: Double = 0.0,
    val unit: String = "sessions",
    val targetDate: String = "",
    val status: String = "ACTIVE",
    val weeklyNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HealthLog(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val logType: String = "WATER",
    val value: Double = 0.0,
    val unit: String = "mL",
    val sourceType: String = "VERIFIED",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Workout(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Strength",
    val environment: String = "Both",
    val difficulty: String = "Beginner",
    val durationMinutes: Long = 30L,
    val estimatedCalories: Long = 240L,
    val description: String = "",
    val instructions: List<String> = emptyList(),
    val equipment: String = "Bodyweight",
    val beginnerFriendly: Boolean = true,
    val featured: Boolean = false,
    val premiumOnly: Boolean = false,
    val active: Boolean = true,
    val imageKey: String = "strength",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Meal(
    @DocumentId val id: String = "",
    val title: String = "",
    val mealType: String = "Lunch",
    val description: String = "",
    val ingredients: List<String> = emptyList(),
    val portionSize: String = "1 bowl",
    val preparation: List<String> = emptyList(),
    val calories: Long = 450L,
    val proteinG: Long = 30L,
    val carbsG: Long = 45L,
    val fatsG: Long = 14L,
    val estimatedCostZar: Double = 45.0,
    val dietaryTags: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val saAffordable: Boolean = true,
    val premiumOnly: Boolean = false,
    val active: Boolean = true,
    val imageKey: String = "nutrition",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MembershipPlan(
    @DocumentId val id: String = "",
    val name: String = "Free",
    val tier: String = "FREE",
    val monthlyPriceZar: Double = 0.0,
    val annualPriceZar: Double = 0.0,
    val billingActive: Boolean = false,
    val tagline: String = "",
    val features: List<String> = emptyList(),
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "MOTIVATION",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object FitLifeOptions {
    val experienceLevels = listOf("Beginner", "Intermediate", "Advanced")
    val fitnessGoals = listOf(
        "Weight Loss",
        "Strength",
        "Muscle Building",
        "Cardio Fitness",
        "Flexibility",
        "General Wellness"
    )
    val environments = listOf("Home", "Gym", "Both")
    val dietaryOptions = listOf(
        "Balanced", "High Protein", "Vegetarian", "Vegan", "Halal", "Low Carb", "Dairy-Free", "Gluten-Free", "Budget SA"
    )
    val allergyOptions = listOf(
        "Peanuts", "Tree Nuts", "Dairy", "Gluten", "Eggs", "Soy", "Fish", "Shellfish"
    )
    val workoutCategories = listOf(
        "All", "Weight Loss", "Strength", "Muscle Building", "Cardio", "Flexibility", "Beginner"
    )
    val mealTypes = listOf("All", "Breakfast", "Lunch", "Dinner", "Snack")
    val goalCategories = listOf("Weight", "Strength", "Steps", "Habit", "Waist", "Endurance")
    val healthLogTypes = listOf("WATER", "STEPS", "SLEEP", "WEIGHT", "WAIST", "CHEST")
}
