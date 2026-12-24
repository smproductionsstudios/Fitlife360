package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FitLifeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to continue.")
        }
        return uid
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String? = null): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }

    // --- Real-time Observers ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.GET, path, userId)
        )
    }

    fun observeAdminAccess(userId: String): Flow<Boolean> = flow {
        val path = "admins/$userId"
        emitAll(
            db.collection("admins").document(userId)
                .snapshots()
                .map { snapshot ->
                    val email = auth.currentUser?.email
                    val emailVerified = auth.currentUser?.isEmailVerified == true
                    snapshot.exists() || (emailVerified && email == ADMIN_BOOTSTRAP_EMAIL)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val email = auth.currentUser?.email
                    val emailVerified = auth.currentUser?.isEmailVerified == true
                    emit(emailVerified && email == ADMIN_BOOTSTRAP_EMAIL)
                }
        )
    }

    fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLog>> = flow {
        val path = "users/$userId/workoutLogs"
        emitAll(
            db.collection("users").document(userId).collection("workoutLogs")
                .snapshots()
                .map { qs ->
                    qs.toObjects(WorkoutLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeSavedMeals(userId: String): Flow<List<SavedMeal>> = flow {
        val path = "users/$userId/savedMeals"
        emitAll(
            db.collection("users").document(userId).collection("savedMeals")
                .snapshots()
                .map { qs ->
                    qs.toObjects(SavedMeal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeShoppingList(userId: String): Flow<List<ShoppingItem>> = flow {
        val path = "users/$userId/shoppingList"
        emitAll(
            db.collection("users").document(userId).collection("shoppingList")
                .snapshots()
                .map { qs ->
                    qs.toObjects(ShoppingItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<ShoppingItem> { it.purchased }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeGoals(userId: String): Flow<List<PersonalGoal>> = flow {
        val path = "users/$userId/goals"
        emitAll(
            db.collection("users").document(userId).collection("goals")
                .snapshots()
                .map { qs ->
                    qs.toObjects(PersonalGoal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<PersonalGoal> { it.status == "COMPLETED" }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeHealthLogs(userId: String): Flow<List<HealthLog>> = flow {
        val path = "users/$userId/healthLogs"
        emitAll(
            db.collection("users").document(userId).collection("healthLogs")
                .snapshots()
                .map { qs ->
                    qs.toObjects(HealthLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, userId)
        )
    }

    fun observeWorkouts(): Flow<List<Workout>> =
        db.collection("workouts").snapshots()
            .map { qs ->
                qs.toObjects(Workout::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.featured }
            }
            .logFirestoreErrors(OperationType.LIST, "workouts")

    fun observeMeals(): Flow<List<Meal>> =
        db.collection("meals").snapshots()
            .map { qs ->
                qs.toObjects(Meal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.estimatedCostZar }
            }
            .logFirestoreErrors(OperationType.LIST, "meals")

    fun observeMembershipPlans(): Flow<List<MembershipPlan>> =
        db.collection("membershipPlans").snapshots()
            .map { qs ->
                qs.toObjects(MembershipPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.monthlyPriceZar }
            }
            .logFirestoreErrors(OperationType.LIST, "membershipPlans")

    fun observeAnnouncements(): Flow<List<Announcement>> =
        db.collection("announcements").snapshots()
            .map { qs ->
                qs.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "announcements")

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> =
        db.collection("users").snapshots()
            .map { qs ->
                qs.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "users")

    // --- Profile Mutations ---

    suspend fun createUserProfile(profile: UserProfile): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email.orEmpty().ifBlank { profile.email }
            val safeCalorieTarget = profile.dailyCalorieTarget.coerceIn(1200L, 6000L)
            val safeWaterTarget = profile.dailyWaterTargetMl.coerceIn(1000L, 6000L)
            val safeStepTarget = profile.dailyStepTarget.coerceIn(1000L, 50000L)
            val payload = mapOf(
                "userId" to uid,
                "fullName" to profile.fullName.trim().take(100).ifBlank { "FITLIFE Member" },
                "email" to email.take(160).ifBlank { "member@fitlife360.local" },
                "age" to profile.age.coerceIn(13L, 120L),
                "gender" to profile.gender.trim().take(40).ifBlank { null },
                "heightCm" to profile.heightCm.coerceIn(100.0, 250.0),
                "weightKg" to profile.weightKg.coerceIn(30.0, 350.0),
                "experienceLevel" to profile.experienceLevel.takeIf { it in FitLifeOptions.experienceLevels }.orEmpty().ifBlank { "Beginner" },
                "primaryGoal" to profile.primaryGoal.takeIf { it in FitLifeOptions.fitnessGoals }.orEmpty().ifBlank { "General Wellness" },
                "environment" to profile.environment.takeIf { it in FitLifeOptions.environments }.orEmpty().ifBlank { "Both" },
                "dietaryPreferences" to profile.dietaryPreferences.take(10),
                "allergies" to profile.allergies.take(15),
                "membershipTier" to "FREE",
                "onboardingComplete" to true,
                "dailyWaterTargetMl" to safeWaterTarget,
                "dailyStepTarget" to safeStepTarget,
                "dailyCalorieTarget" to safeCalorieTarget,
                "reminderWorkouts" to profile.reminderWorkouts,
                "reminderHydration" to profile.reminderHydration,
                "reminderMotivation" to profile.reminderMotivation,
                "workoutReminderTime" to profile.workoutReminderTime.take(10).ifBlank { "06:30" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("users").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(profile: UserProfile): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val payload = mutableMapOf<String, Any>(
                "fullName" to profile.fullName.trim().take(100).ifBlank { "FITLIFE Member" },
                "age" to profile.age.coerceIn(13L, 120L),
                "gender" to profile.gender.trim().take(40),
                "heightCm" to profile.heightCm.coerceIn(100.0, 250.0),
                "weightKg" to profile.weightKg.coerceIn(30.0, 350.0),
                "experienceLevel" to profile.experienceLevel.takeIf { it in FitLifeOptions.experienceLevels }.orEmpty().ifBlank { "Beginner" },
                "primaryGoal" to profile.primaryGoal.takeIf { it in FitLifeOptions.fitnessGoals }.orEmpty().ifBlank { "General Wellness" },
                "environment" to profile.environment.takeIf { it in FitLifeOptions.environments }.orEmpty().ifBlank { "Both" },
                "dietaryPreferences" to profile.dietaryPreferences.take(10),
                "allergies" to profile.allergies.take(15),
                "onboardingComplete" to true,
                "dailyWaterTargetMl" to profile.dailyWaterTargetMl.coerceIn(1000L, 6000L),
                "dailyStepTarget" to profile.dailyStepTarget.coerceIn(1000L, 50000L),
                "dailyCalorieTarget" to profile.dailyCalorieTarget.coerceIn(1200L, 6000L),
                "reminderWorkouts" to profile.reminderWorkouts,
                "reminderHydration" to profile.reminderHydration,
                "reminderMotivation" to profile.reminderMotivation,
                "workoutReminderTime" to profile.workoutReminderTime.take(10).ifBlank { "06:30" },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReminderSettings(
        workouts: Boolean,
        hydration: Boolean,
        motivation: Boolean,
        time: String
    ): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "reminderWorkouts" to workouts,
                    "reminderHydration" to hydration,
                    "reminderMotivation" to motivation,
                    "workoutReminderTime" to time.take(10).ifBlank { "06:30" },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Workout Logs ---

    suspend fun logCompletedWorkout(workout: Workout, sourceType: String = "ESTIMATE", notes: String = ""): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workoutLogs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workoutLogs").document()
            path = docRef.path
            val payload = mapOf(
                "workoutId" to workout.id.ifBlank { "custom" }.take(128),
                "workoutTitle" to workout.title.take(120),
                "category" to workout.category.take(50),
                "durationMinutes" to workout.durationMinutes.coerceIn(1L, 360L),
                "estimatedCalories" to workout.estimatedCalories.coerceIn(0L, 4000L),
                "difficulty" to workout.difficulty.take(30),
                "sourceType" to if (sourceType == "VERIFIED") "VERIFIED" else "ESTIMATE",
                "notes" to notes.trim().take(500).ifBlank { null },
                "dateKey" to todayDateKey(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkoutLog(logId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workoutLogs/$logId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workoutLogs").document(logId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Saved Meals & Shopping List ---

    suspend fun saveMeal(meal: Meal): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedMeals"
        return try {
            val uid = requireUserId()
            val docId = meal.id.ifBlank { "meal_${System.currentTimeMillis()}" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val docRef = db.collection("users").document(uid).collection("savedMeals").document(docId)
            path = docRef.path
            val payload = mapOf(
                "mealId" to docId.take(128),
                "title" to meal.title.take(120),
                "mealType" to meal.mealType.takeIf { it in listOf("Breakfast", "Lunch", "Dinner", "Snack") }.orEmpty().ifBlank { "Lunch" },
                "calories" to meal.calories.coerceIn(0L, 4000L),
                "proteinG" to meal.proteinG.coerceIn(0L, 400L),
                "carbsG" to meal.carbsG.coerceIn(0L, 500L),
                "fatsG" to meal.fatsG.coerceIn(0L, 300L),
                "estimatedCostZar" to meal.estimatedCostZar.coerceIn(0.0, 5000.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeSavedMeal(mealDocId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savedMeals/$mealDocId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedMeals").document(mealDocId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addShoppingItem(
        name: String,
        quantity: String = "1 unit",
        category: String = "Groceries",
        estimatedCostZar: Double = 0.0,
        sourceMealTitle: String = ""
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shoppingList"
        return try {
            val uid = requireUserId()
            val trimmed = name.trim().take(120)
            require(trimmed.isNotEmpty()) { "Item name cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("shoppingList").document()
            path = docRef.path
            val payload = mapOf(
                "name" to trimmed,
                "quantity" to quantity.trim().take(60).ifBlank { "1 unit" },
                "category" to category.trim().take(40).ifBlank { "Groceries" },
                "estimatedCostZar" to estimatedCostZar.coerceIn(0.0, 2000.0),
                "purchased" to false,
                "sourceMealTitle" to sourceMealTitle.trim().take(120).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMealIngredientsToShoppingList(meal: Meal): Result<Unit> {
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val perIngredient = if (meal.ingredients.isNotEmpty()) meal.estimatedCostZar / meal.ingredients.size else 0.0
            meal.ingredients.take(15).forEach { ingredient ->
                val ref = db.collection("users").document(uid).collection("shoppingList").document()
                val payload = mapOf(
                    "name" to ingredient.trim().take(120),
                    "quantity" to "1 serving",
                    "category" to meal.mealType.take(40),
                    "estimatedCostZar" to perIngredient.coerceIn(0.0, 2000.0),
                    "purchased" to false,
                    "sourceMealTitle" to meal.title.take(120),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(ref, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/shoppingList")
            Result.failure(e)
        }
    }

    suspend fun toggleShoppingItem(itemId: String, purchased: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shoppingList/$itemId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("shoppingList").document(itemId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "purchased" to purchased,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteShoppingItem(itemId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shoppingList/$itemId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("shoppingList").document(itemId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Personal Goals ---

    suspend fun addGoal(
        title: String,
        category: String,
        targetValue: Double,
        currentValue: Double,
        unit: String,
        targetDate: String,
        weeklyNote: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("goals").document()
            path = docRef.path
            val payload = mapOf(
                "title" to title.trim().take(100),
                "category" to category.takeIf { it in FitLifeOptions.goalCategories }.orEmpty().ifBlank { "Habit" },
                "targetValue" to targetValue.coerceIn(0.1, 500000.0),
                "currentValue" to currentValue.coerceIn(0.0, 500000.0),
                "unit" to unit.trim().take(20).ifBlank { "units" },
                "targetDate" to targetDate.trim().take(20).ifBlank { todayDateKey() },
                "status" to "ACTIVE",
                "weeklyNote" to weeklyNote.trim().take(400).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGoalProgress(
        goalId: String,
        currentValue: Double,
        status: String,
        weeklyNote: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/$goalId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "currentValue" to currentValue.coerceIn(0.0, 500000.0),
                "status" to status.takeIf { it in listOf("ACTIVE", "COMPLETED", "PAUSED") }.orEmpty().ifBlank { "ACTIVE" },
                "weeklyNote" to weeklyNote.trim().take(400),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/$goalId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Health Tracker Logs ---

    suspend fun addHealthLog(
        logType: String,
        value: Double,
        unit: String,
        sourceType: String,
        note: String = "",
        dateKey: String = todayDateKey()
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/healthLogs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("healthLogs").document()
            path = docRef.path
            val payload = mapOf(
                "dateKey" to dateKey.take(12),
                "logType" to logType.takeIf { it in FitLifeOptions.healthLogTypes }.orEmpty().ifBlank { "WATER" },
                "value" to value.coerceIn(0.0, 200000.0),
                "unit" to unit.trim().take(20).ifBlank { "unit" },
                "sourceType" to if (sourceType == "VERIFIED") "VERIFIED" else "ESTIMATE",
                "note" to note.trim().take(300).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHealthLog(logId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/healthLogs/$logId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("healthLogs").document(logId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Actions (Protected by Firestore Security Rules isAdmin()) ---

    suspend fun adminSeedStarterCatalog(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            StarterCatalog.workouts.forEach { w ->
                val ref = db.collection("workouts").document(w.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to w.title,
                        "category" to w.category,
                        "environment" to w.environment,
                        "difficulty" to w.difficulty,
                        "durationMinutes" to w.durationMinutes,
                        "estimatedCalories" to w.estimatedCalories,
                        "description" to w.description,
                        "instructions" to w.instructions,
                        "equipment" to w.equipment,
                        "beginnerFriendly" to w.beginnerFriendly,
                        "featured" to w.featured,
                        "premiumOnly" to w.premiumOnly,
                        "active" to w.active,
                        "imageKey" to w.imageKey,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            StarterCatalog.meals.forEach { m ->
                val ref = db.collection("meals").document(m.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to m.title,
                        "mealType" to m.mealType,
                        "description" to m.description,
                        "ingredients" to m.ingredients,
                        "portionSize" to m.portionSize,
                        "preparation" to m.preparation,
                        "calories" to m.calories,
                        "proteinG" to m.proteinG,
                        "carbsG" to m.carbsG,
                        "fatsG" to m.fatsG,
                        "estimatedCostZar" to m.estimatedCostZar,
                        "dietaryTags" to m.dietaryTags,
                        "allergens" to m.allergens,
                        "saAffordable" to m.saAffordable,
                        "premiumOnly" to m.premiumOnly,
                        "active" to m.active,
                        "imageKey" to m.imageKey,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            StarterCatalog.membershipPlans.forEach { p ->
                val ref = db.collection("membershipPlans").document(p.id)
                batch.set(
                    ref,
                    mapOf(
                        "name" to p.name,
                        "tier" to p.tier,
                        "monthlyPriceZar" to p.monthlyPriceZar,
                        "annualPriceZar" to p.annualPriceZar,
                        "billingActive" to p.billingActive,
                        "tagline" to p.tagline,
                        "features" to p.features,
                        "active" to p.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            StarterCatalog.announcements.forEach { a ->
                val ref = db.collection("announcements").document(a.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to a.title,
                        "message" to a.message,
                        "category" to a.category,
                        "active" to a.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalog/seed")
            Result.failure(e)
        }
    }

    suspend fun adminUpsertWorkout(workout: Workout): Result<Unit> {
        return try {
            requireUserId()
            val ref = if (workout.id.isNotBlank()) {
                db.collection("workouts").document(workout.id)
            } else {
                db.collection("workouts").document()
            }
            val exists = ref.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "title" to workout.title.trim().take(120),
                "category" to workout.category.trim().take(50),
                "environment" to workout.environment.takeIf { it in FitLifeOptions.environments }.orEmpty().ifBlank { "Both" },
                "difficulty" to workout.difficulty.takeIf { it in FitLifeOptions.experienceLevels }.orEmpty().ifBlank { "Beginner" },
                "durationMinutes" to workout.durationMinutes.coerceIn(5L, 240L),
                "estimatedCalories" to workout.estimatedCalories.coerceIn(10L, 3000L),
                "description" to workout.description.trim().take(800).ifBlank { "Guided fitness session." },
                "instructions" to workout.instructions.take(20),
                "equipment" to workout.equipment.trim().take(120).ifBlank { "Bodyweight" },
                "beginnerFriendly" to workout.beginnerFriendly,
                "featured" to workout.featured,
                "premiumOnly" to workout.premiumOnly,
                "active" to workout.active,
                "imageKey" to workout.imageKey.ifBlank { "strength" }.take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "workouts")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteWorkout(workoutId: String): Result<Unit> =
        adminDeleteDoc("workouts", workoutId)

    suspend fun adminUpsertMeal(meal: Meal): Result<Unit> {
        return try {
            requireUserId()
            val ref = if (meal.id.isNotBlank()) db.collection("meals").document(meal.id) else db.collection("meals").document()
            val exists = ref.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "title" to meal.title.trim().take(120),
                "mealType" to meal.mealType.takeIf { it in listOf("Breakfast", "Lunch", "Dinner", "Snack") }.orEmpty().ifBlank { "Lunch" },
                "description" to meal.description.trim().take(800).ifBlank { "Balanced nutritious meal." },
                "ingredients" to meal.ingredients.take(25),
                "portionSize" to meal.portionSize.trim().take(100).ifBlank { "1 bowl" },
                "preparation" to meal.preparation.take(15),
                "calories" to meal.calories.coerceIn(20L, 3000L),
                "proteinG" to meal.proteinG.coerceIn(0L, 250L),
                "carbsG" to meal.carbsG.coerceIn(0L, 350L),
                "fatsG" to meal.fatsG.coerceIn(0L, 200L),
                "estimatedCostZar" to meal.estimatedCostZar.coerceIn(0.0, 2000.0),
                "dietaryTags" to meal.dietaryTags.take(10),
                "allergens" to meal.allergens.take(15),
                "saAffordable" to meal.saAffordable,
                "premiumOnly" to meal.premiumOnly,
                "active" to meal.active,
                "imageKey" to "nutrition",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                ref.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "meals")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteMeal(mealId: String): Result<Unit> =
        adminDeleteDoc("meals", mealId)

    suspend fun adminUpdateUserTier(targetUserId: String, tier: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "membershipTier" to if (tier == "PREMIUM") "PREMIUM" else "FREE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUserId")
            Result.failure(e)
        }
    }

    suspend fun adminUpsertAnnouncement(title: String, message: String, category: String): Result<Unit> {
        return try {
            requireUserId()
            val ref = db.collection("announcements").document()
            ref.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "message" to message.trim().take(800),
                    "category" to category.takeIf { it in listOf("MOTIVATION", "NUTRITION", "RECOVERY", "UPDATE") }.orEmpty().ifBlank { "MOTIVATION" },
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "announcements")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteAnnouncement(id: String): Result<Unit> =
        adminDeleteDoc("announcements", id)

    suspend fun adminUpdatePlanPrice(planId: String, monthlyZar: Double, annualZar: Double, billingActive: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("membershipPlans").document(planId).update(
                mapOf(
                    "monthlyPriceZar" to monthlyZar.coerceIn(0.0, 10000.0),
                    "annualPriceZar" to annualZar.coerceIn(0.0, 100000.0),
                    "billingActive" to billingActive,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "membershipPlans/$planId")
            Result.failure(e)
        }
    }

    private suspend fun adminDeleteDoc(collection: String, id: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection(collection).document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "$collection/$id")
            Result.failure(e)
        }
    }

    companion object {
        fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
