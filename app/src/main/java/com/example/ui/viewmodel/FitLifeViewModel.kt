package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Announcement
import com.example.data.FitLifeRepository
import com.example.data.HealthLog
import com.example.data.Meal
import com.example.data.MembershipPlan
import com.example.data.PersonalGoal
import com.example.data.SavedMeal
import com.example.data.ShoppingItem
import com.example.data.StarterCatalog
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.Workout
import com.example.data.WorkoutLog
import com.example.data.friendlyErrorMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class FitLifeViewModel(
    private val repository: FitLifeRepository,
    val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(tag: String, fallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tag", rootError)
                emit(UiState.Error(friendlyErrorMessage(rootError, fallback)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("profile", "Failed to load your profile.")

    val isAdmin: StateFlow<Boolean> =
        repository.observeAdminAccess(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                emit(false)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = false
            )

    val workoutLogsState: StateFlow<UiState<List<WorkoutLog>>> =
        repository.observeWorkoutLogs(currentUserId)
            .toUiStateFlow("workoutLogs", "Failed to load workout history.")

    val savedMealsState: StateFlow<UiState<List<SavedMeal>>> =
        repository.observeSavedMeals(currentUserId)
            .toUiStateFlow("savedMeals", "Failed to load saved meals.")

    val shoppingListState: StateFlow<UiState<List<ShoppingItem>>> =
        repository.observeShoppingList(currentUserId)
            .toUiStateFlow("shoppingList", "Failed to load shopping list.")

    val goalsState: StateFlow<UiState<List<PersonalGoal>>> =
        repository.observeGoals(currentUserId)
            .toUiStateFlow("goals", "Failed to load goals.")

    val healthLogsState: StateFlow<UiState<List<HealthLog>>> =
        repository.observeHealthLogs(currentUserId)
            .toUiStateFlow("healthLogs", "Failed to load health tracker records.")

    val workoutsCatalog: StateFlow<List<Workout>> =
        repository.observeWorkouts()
            .map { list -> if (list.isEmpty()) StarterCatalog.workouts else list }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(StarterCatalog.workouts)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StarterCatalog.workouts)

    val mealsCatalog: StateFlow<List<Meal>> =
        repository.observeMeals()
            .map { list -> if (list.isEmpty()) StarterCatalog.meals else list }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(StarterCatalog.meals)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StarterCatalog.meals)

    val membershipPlans: StateFlow<List<MembershipPlan>> =
        repository.observeMembershipPlans()
            .map { list -> if (list.isEmpty()) StarterCatalog.membershipPlans else list }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(StarterCatalog.membershipPlans)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StarterCatalog.membershipPlans)

    val announcements: StateFlow<List<Announcement>> =
        repository.observeAnnouncements()
            .map { list -> if (list.isEmpty()) StarterCatalog.announcements else list }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(StarterCatalog.announcements)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StarterCatalog.announcements)

    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        isAdmin.flatMapLatest { admin ->
            if (!admin) flowOf(emptyList())
            else repository.observeAllUsersForAdmin()
        }.toUiStateFlow("adminUsers", "Unable to load member directory.")

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun clearBanner() {
        _statusBanner.value = null
    }

    private fun runMutation(
        successMsg: String,
        fallbackError: String,
        block: suspend () -> Result<Unit>,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = block()
                if (res.isSuccess) {
                    _statusBanner.value = successMsg
                    onSuccess?.invoke()
                } else {
                    val err = res.exceptionOrNull()
                    _statusBanner.value = if (err != null) friendlyErrorMessage(err, fallbackError) else fallbackError
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusBanner.value = friendlyErrorMessage(e, fallbackError)
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun completeOnboarding(profile: UserProfile, onDone: () -> Unit = {}) {
        runMutation(
            successMsg = "Welcome to FITLIFE 360! Your profile is saved.",
            fallbackError = "Could not save your registration details.",
            block = { repository.createUserProfile(profile) },
            onSuccess = onDone
        )
    }

    fun updateProfile(profile: UserProfile, onDone: () -> Unit = {}) {
        runMutation(
            successMsg = "Profile updated in Cloud Firestore.",
            fallbackError = "Could not update profile.",
            block = { repository.updateUserProfile(profile) },
            onSuccess = onDone
        )
    }

    fun updateReminders(workouts: Boolean, hydration: Boolean, motivation: Boolean, time: String) {
        runMutation(
            successMsg = "Reminder preferences saved.",
            fallbackError = "Could not save reminder preferences.",
            block = { repository.updateReminderSettings(workouts, hydration, motivation, time) }
        )
    }

    fun completeWorkout(workout: Workout, sourceType: String, notes: String, onDone: () -> Unit = {}) {
        runMutation(
            successMsg = "Logged ${workout.title}!",
            fallbackError = "Could not log workout.",
            block = { repository.logCompletedWorkout(workout, sourceType, notes) },
            onSuccess = onDone
        )
    }

    fun deleteWorkoutLog(logId: String) {
        runMutation("Workout log removed.", "Could not delete workout log.", { repository.deleteWorkoutLog(logId) })
    }

    fun saveMeal(meal: Meal) {
        runMutation("Saved ${meal.title} to favourites.", "Could not save meal.", { repository.saveMeal(meal) })
    }

    fun removeSavedMeal(docId: String) {
        runMutation("Removed from saved meals.", "Could not remove saved meal.", { repository.removeSavedMeal(docId) })
    }

    fun addShoppingItem(name: String, quantity: String, category: String, costZar: Double, sourceMeal: String = "") {
        runMutation(
            "Added to shopping list.",
            "Could not add shopping item.",
            { repository.addShoppingItem(name, quantity, category, costZar, sourceMeal) }
        )
    }

    fun addMealIngredients(meal: Meal) {
        runMutation(
            "Added ${meal.ingredients.size} ingredients to shopping list.",
            "Could not add meal ingredients.",
            { repository.addMealIngredientsToShoppingList(meal) }
        )
    }

    fun toggleShoppingItem(itemId: String, purchased: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleShoppingItem(itemId, purchased)
            if (res.isFailure) {
                _statusBanner.value = friendlyErrorMessage(res.exceptionOrNull() ?: Exception(), "Could not update item.")
            }
        }
    }

    fun deleteShoppingItem(itemId: String) {
        runMutation("Item removed.", "Could not remove item.", { repository.deleteShoppingItem(itemId) })
    }

    fun addGoal(
        title: String,
        category: String,
        targetValue: Double,
        currentValue: Double,
        unit: String,
        targetDate: String,
        weeklyNote: String,
        onDone: () -> Unit = {}
    ) {
        runMutation(
            "Goal saved!",
            "Could not create goal.",
            { repository.addGoal(title, category, targetValue, currentValue, unit, targetDate, weeklyNote) },
            onSuccess = onDone
        )
    }

    fun updateGoal(goalId: String, currentValue: Double, status: String, weeklyNote: String) {
        runMutation(
            "Goal progress updated.",
            "Could not update goal.",
            { repository.updateGoalProgress(goalId, currentValue, status, weeklyNote) }
        )
    }

    fun deleteGoal(goalId: String) {
        runMutation("Goal deleted.", "Could not delete goal.", { repository.deleteGoal(goalId) })
    }

    fun logHealthEntry(logType: String, value: Double, unit: String, sourceType: String, note: String = "") {
        runMutation(
            "Logged $logType entry.",
            "Could not save health record.",
            { repository.addHealthLog(logType, value, unit, sourceType, note) }
        )
    }

    fun deleteHealthLog(logId: String) {
        runMutation("Entry removed.", "Could not delete entry.", { repository.deleteHealthLog(logId) })
    }

    // --- Admin Mutations ---

    fun adminSeedCatalog() {
        runMutation(
            "Starter workouts, SA meals, plans & tips seeded to Firestore.",
            "Failed to seed catalog. Verify admin privileges.",
            { repository.adminSeedStarterCatalog() }
        )
    }

    fun adminSaveWorkout(workout: Workout, onDone: () -> Unit = {}) {
        runMutation("Workout saved to Firestore.", "Could not save workout.", { repository.adminUpsertWorkout(workout) }, onDone)
    }

    fun adminDeleteWorkout(id: String) {
        runMutation("Workout deleted.", "Could not delete workout.", { repository.adminDeleteWorkout(id) })
    }

    fun adminSaveMeal(meal: Meal, onDone: () -> Unit = {}) {
        runMutation("Meal saved to Firestore.", "Could not save meal.", { repository.adminUpsertMeal(meal) }, onDone)
    }

    fun adminDeleteMeal(id: String) {
        runMutation("Meal deleted.", "Could not delete meal.", { repository.adminDeleteMeal(id) })
    }

    fun adminSetUserTier(userId: String, tier: String) {
        runMutation("Member tier updated to $tier.", "Could not update member tier.", { repository.adminUpdateUserTier(userId, tier) })
    }

    fun adminAddAnnouncement(title: String, message: String, category: String) {
        runMutation("Announcement published.", "Could not publish announcement.", { repository.adminUpsertAnnouncement(title, message, category) })
    }

    fun adminDeleteAnnouncement(id: String) {
        runMutation("Announcement removed.", "Could not delete announcement.", { repository.adminDeleteAnnouncement(id) })
    }

    fun adminUpdatePlan(planId: String, monthlyZar: Double, annualZar: Double, billingActive: Boolean) {
        runMutation("Membership plan updated.", "Could not update membership plan.", { repository.adminUpdatePlanPrice(planId, monthlyZar, annualZar, billingActive) })
    }

    companion object {
        private const val TAG = "FitLifeVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }
}
