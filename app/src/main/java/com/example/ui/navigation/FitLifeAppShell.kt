package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.signOutUser
import com.example.ui.components.BrandWordmark
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.MembershipScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.FitLifeViewModel

enum class MainDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("Home", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    WORKOUTS("Workouts", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    NUTRITION("Nutrition", Icons.Rounded.Restaurant, Icons.Outlined.Restaurant),
    GOALS("Goals", Icons.Rounded.Flag, Icons.Outlined.Flag),
    TRACKER("Track", Icons.Rounded.MonitorHeart, Icons.Outlined.MonitorHeart)
}

enum class SubDestination { NONE, PROFILE, MEMBERSHIP, REMINDERS, ADMIN }

@Composable
fun FitLifeAppShell(
    profile: UserProfile,
    viewModel: FitLifeViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentTab by remember { mutableStateOf(MainDestination.DASHBOARD) }
    var subRoute by remember { mutableStateOf(SubDestination.NONE) }

    val workouts by viewModel.workoutsCatalog.collectAsStateWithLifecycle()
    val meals by viewModel.mealsCatalog.collectAsStateWithLifecycle()
    val plans by viewModel.membershipPlans.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val workoutLogsState by viewModel.workoutLogsState.collectAsStateWithLifecycle()
    val savedMealsState by viewModel.savedMealsState.collectAsStateWithLifecycle()
    val shoppingListState by viewModel.shoppingListState.collectAsStateWithLifecycle()
    val goalsState by viewModel.goalsState.collectAsStateWithLifecycle()
    val healthLogsState by viewModel.healthLogsState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val workoutLogs = (workoutLogsState as? UiState.Success)?.data.orEmpty()
    val savedMeals = (savedMealsState as? UiState.Success)?.data.orEmpty()
    val shoppingList = (shoppingListState as? UiState.Success)?.data.orEmpty()
    val goals = (goalsState as? UiState.Success)?.data.orEmpty()
    val healthLogs = (healthLogsState as? UiState.Success)?.data.orEmpty()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBlack,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CharcoalElevated,
                        contentColor = PureWhite,
                        actionColor = ElectricGreen
                    )
                }
            },
            topBar = {
                if (subRoute == SubDestination.NONE) {
                    Surface(
                        color = CarbonSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BrandWordmark(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { subRoute = SubDestination.PROFILE },
                                modifier = Modifier.testTag("top_profile_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ElectricGreenContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = "Open profile",
                                        tint = ElectricGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars))
                }
            },
            bottomBar = {
                if (!useRail && subRoute == SubDestination.NONE) {
                    NavigationBar(
                        containerColor = CarbonSurface,
                        contentColor = PureWhite,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = ElectricGreen,
                                    indicatorColor = ElectricGreen,
                                    unselectedIconColor = MistSecondary,
                                    unselectedTextColor = MistSecondary
                                ),
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && subRoute == SubDestination.NONE) {
                    NavigationRail(
                        containerColor = CarbonSurface,
                        contentColor = PureWhite
                    ) {
                        MainDestination.entries.forEach { dest ->
                            val selected = currentTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = ElectricGreen,
                                    indicatorColor = ElectricGreen,
                                    unselectedIconColor = MistSecondary,
                                    unselectedTextColor = MistSecondary
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    ) {
                        when (subRoute) {
                            SubDestination.PROFILE -> ProfileScreen(
                                profile = profile,
                                isAdmin = isAdmin,
                                isBusy = isBusy,
                                onSaveProfile = { updated -> viewModel.updateProfile(updated) },
                                onOpenMembership = { subRoute = SubDestination.MEMBERSHIP },
                                onOpenReminders = { subRoute = SubDestination.REMINDERS },
                                onOpenAdmin = { if (isAdmin) subRoute = SubDestination.ADMIN },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                }
                            )

                            SubDestination.MEMBERSHIP -> MembershipScreen(
                                profile = profile,
                                plans = plans,
                                onBack = { subRoute = SubDestination.PROFILE }
                            )

                            SubDestination.REMINDERS -> RemindersScreen(
                                profile = profile,
                                onSave = { w, h, m, t -> viewModel.updateReminders(w, h, m, t) },
                                onBack = { subRoute = SubDestination.PROFILE }
                            )

                            SubDestination.ADMIN -> AdminScreen(
                                isAdmin = isAdmin,
                                usersState = adminUsersState,
                                workouts = workouts,
                                meals = meals,
                                plans = plans,
                                announcements = announcements,
                                isBusy = isBusy,
                                onSeedCatalog = viewModel::adminSeedCatalog,
                                onSetUserTier = viewModel::adminSetUserTier,
                                onSaveWorkout = { viewModel.adminSaveWorkout(it) },
                                onDeleteWorkout = viewModel::adminDeleteWorkout,
                                onSaveMeal = { viewModel.adminSaveMeal(it) },
                                onDeleteMeal = viewModel::adminDeleteMeal,
                                onUpdatePlan = viewModel::adminUpdatePlan,
                                onPublishAnnouncement = viewModel::adminAddAnnouncement,
                                onDeleteAnnouncement = viewModel::adminDeleteAnnouncement,
                                onBack = { subRoute = SubDestination.PROFILE }
                            )

                            SubDestination.NONE -> when (currentTab) {
                                MainDestination.DASHBOARD -> DashboardScreen(
                                    profile = profile,
                                    workouts = workouts,
                                    meals = meals,
                                    workoutLogs = workoutLogs,
                                    savedMeals = savedMeals,
                                    healthLogs = healthLogs,
                                    goals = goals,
                                    announcements = announcements,
                                    onQuickAddWater = { amount ->
                                        viewModel.logHealthEntry("WATER", amount, "mL", "VERIFIED", "Quick log")
                                    },
                                    onNavigateWorkouts = { currentTab = MainDestination.WORKOUTS },
                                    onNavigateNutrition = { currentTab = MainDestination.NUTRITION },
                                    onNavigateGoals = { currentTab = MainDestination.GOALS },
                                    onNavigateTracker = { currentTab = MainDestination.TRACKER }
                                )

                                MainDestination.WORKOUTS -> WorkoutsScreen(
                                    profile = profile,
                                    workouts = workouts,
                                    workoutLogs = workoutLogs,
                                    isBusy = isBusy,
                                    onCompleteWorkout = viewModel::completeWorkout,
                                    onDeleteWorkoutLog = viewModel::deleteWorkoutLog
                                )

                                MainDestination.NUTRITION -> NutritionScreen(
                                    profile = profile,
                                    meals = meals,
                                    savedMeals = savedMeals,
                                    shoppingList = shoppingList,
                                    onSaveMeal = viewModel::saveMeal,
                                    onRemoveSavedMeal = viewModel::removeSavedMeal,
                                    onAddMealToShopping = viewModel::addMealIngredients,
                                    onAddCustomShoppingItem = { name, qty, cat, cost ->
                                        viewModel.addShoppingItem(name, qty, cat, cost)
                                    },
                                    onToggleShoppingItem = viewModel::toggleShoppingItem,
                                    onDeleteShoppingItem = viewModel::deleteShoppingItem
                                )

                                MainDestination.GOALS -> GoalsScreen(
                                    goals = goals,
                                    workoutLogs = workoutLogs,
                                    healthLogs = healthLogs,
                                    onAddGoal = viewModel::addGoal,
                                    onUpdateGoal = viewModel::updateGoal,
                                    onDeleteGoal = viewModel::deleteGoal
                                )

                                MainDestination.TRACKER -> TrackerScreen(
                                    healthLogs = healthLogs,
                                    onLogHealth = viewModel::logHealthEntry,
                                    onDeleteLog = viewModel::deleteHealthLog
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
