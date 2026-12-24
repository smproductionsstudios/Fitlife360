package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.data.Meal
import com.example.data.MembershipPlan
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.Workout
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FitLifeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatZar
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    usersState: UiState<List<UserProfile>>,
    workouts: List<Workout>,
    meals: List<Meal>,
    plans: List<MembershipPlan>,
    announcements: List<Announcement>,
    isBusy: Boolean,
    onSeedCatalog: () -> Unit,
    onSetUserTier: (String, String) -> Unit,
    onSaveWorkout: (Workout) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onSaveMeal: (Meal) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onUpdatePlan: (String, Double, Double, Boolean) -> Unit,
    onPublishAnnouncement: (String, String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    // Defense-in-depth UI gate (Firestore rules independently enforce isAdmin())
    if (!isAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            EmptyStateCard(
                icon = Icons.Rounded.Security,
                title = "Restricted Area",
                message = "Administrator privileges are required to view this dashboard.",
                actionLabel = "Go Back",
                onAction = onBack
            )
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricGreen,
        unfocusedBorderColor = HairlineBorder,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("Admin Studio", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                    Text("SM PRODUCTIONS STUDIOS Control", style = MaterialTheme.typography.labelSmall, color = ElectricGreen)
                }
            }
            OutlinedButton(
                onClick = onSeedCatalog,
                enabled = !isBusy,
                modifier = Modifier.heightIn(min = 48.dp).testTag("admin_seed_catalog_button")
            ) {
                Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Seed", color = ElectricGreen)
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianBlack,
            contentColor = ElectricGreen,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ElectricGreen
                )
            }
        ) {
            listOf("Users", "Workouts", "Meals", "Plans & Tips").forEachIndexed { idx, label ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(label) })
            }
        }

        when (selectedTab) {
            0 -> {
                val users = (usersState as? UiState.Success)?.data.orEmpty()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (usersState is UiState.Error) {
                        item {
                            Text(usersState.message, color = CrimsonError, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (users.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Security,
                                title = "No registered profiles loaded",
                                message = "Member profiles appear here as athletes complete onboarding."
                            )
                        }
                    } else {
                        items(users, key = { it.userId.ifBlank { it.id } }) { u ->
                            FitLifeCard(containerColor = CharcoalElevated) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.fullName, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                        Text(u.email, style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                                        Text("${u.primaryGoal} • ${u.environment}", style = MaterialTheme.typography.labelSmall, color = ElectricGreen)
                                    }
                                    val nextTier = if (u.membershipTier == "PREMIUM") "FREE" else "PREMIUM"
                                    OutlinedButton(
                                        onClick = { onSetUserTier(u.userId.ifBlank { u.id }, nextTier) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(u.membershipTier, color = ElectricGreen)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                var title by remember { mutableStateOf("") }
                var category by remember { mutableStateOf("Strength") }
                var durationText by remember { mutableStateOf("30") }
                var desc by remember { mutableStateOf("") }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add Workout to Firestore", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = durationText, onValueChange = { durationText = it.filter { c -> c.isDigit() } }, label = { Text("Min") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors, modifier = Modifier.weight(0.6f))
                                }
                                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (title.trim().length >= 2) {
                                            onSaveWorkout(
                                                Workout(
                                                    title = title.trim(),
                                                    category = category.ifBlank { "Strength" },
                                                    environment = "Both",
                                                    difficulty = "Beginner",
                                                    durationMinutes = (durationText.toLongOrNull() ?: 30L).coerceIn(5L, 240L),
                                                    estimatedCalories = 220L,
                                                    description = desc.ifBlank { "Guided FITLIFE 360 session." },
                                                    instructions = listOf("Warm up 5 min", "Perform 3 controlled rounds", "Cool down 5 min"),
                                                    equipment = "Bodyweight",
                                                    imageKey = "strength"
                                                )
                                            )
                                            title = ""
                                            desc = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Publish Workout", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    items(workouts, key = { it.id.ifBlank { it.title } }) { w ->
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    Text("${w.category} • ${w.durationMinutes} min • ${w.environment}", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                                }
                                IconButton(onClick = { onDeleteWorkout(w.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete workout", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                var mealTitle by remember { mutableStateOf("") }
                var mealType by remember { mutableStateOf("Lunch") }
                var kcalText by remember { mutableStateOf("450") }
                var costText by remember { mutableStateOf("35") }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add South African Meal", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                OutlinedTextField(value = mealTitle, onValueChange = { mealTitle = it }, label = { Text("Meal title") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = mealType, onValueChange = { mealType = it }, label = { Text("Type") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = kcalText, onValueChange = { kcalText = it.filter { c -> c.isDigit() } }, label = { Text("kcal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors, modifier = Modifier.weight(0.7f))
                                    OutlinedTextField(value = costText, onValueChange = { costText = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("ZAR") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, colors = fieldColors, modifier = Modifier.weight(0.7f))
                                }
                                Button(
                                    onClick = {
                                        if (mealTitle.trim().length >= 2) {
                                            onSaveMeal(
                                                Meal(
                                                    title = mealTitle.trim(),
                                                    mealType = mealType.takeIf { it in listOf("Breakfast", "Lunch", "Dinner", "Snack") }.orEmpty().ifBlank { "Lunch" },
                                                    description = "Budget-friendly South African nutritious meal.",
                                                    ingredients = listOf("Whole food protein", "Seasonal vegetables", "Whole-grain starch"),
                                                    portionSize = "1 serving",
                                                    preparation = listOf("Prepare ingredients fresh and season lightly."),
                                                    calories = (kcalText.toLongOrNull() ?: 450L).coerceIn(20L, 3000L),
                                                    proteinG = 30L,
                                                    carbsG = 45L,
                                                    fatsG = 12L,
                                                    estimatedCostZar = costText.toDoubleOrNull() ?: 35.0,
                                                    dietaryTags = listOf("Budget SA"),
                                                    allergens = emptyList(),
                                                    saAffordable = true
                                                )
                                            )
                                            mealTitle = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Text("Publish Meal", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    items(meals, key = { it.id.ifBlank { it.title } }) { m ->
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    Text("${m.mealType} • ${m.calories} kcal • ${formatZar(m.estimatedCostZar)}", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                                }
                                IconButton(onClick = { onDeleteMeal(m.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete meal", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                var annTitle by remember { mutableStateOf("") }
                var annMsg by remember { mutableStateOf("") }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("Membership Plans (ZAR)", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    }
                    items(plans, key = { it.id.ifBlank { it.tier } }) { p ->
                        var monthly by remember(p.id, p.monthlyPriceZar) { mutableStateOf(p.monthlyPriceZar.toInt().toString()) }
                        var annual by remember(p.id, p.annualPriceZar) { mutableStateOf(p.annualPriceZar.toInt().toString()) }
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(p.name, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    StatusPill(text = p.tier, containerColor = ElectricGreenContainer)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = monthly, onValueChange = { monthly = it.filter { c -> c.isDigit() } }, label = { Text("Monthly ZAR") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = annual, onValueChange = { annual = it.filter { c -> c.isDigit() } }, label = { Text("Annual ZAR") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f))
                                }
                                OutlinedButton(
                                    onClick = {
                                        onUpdatePlan(
                                            p.id,
                                            monthly.toDoubleOrNull() ?: p.monthlyPriceZar,
                                            annual.toDoubleOrNull() ?: p.annualPriceZar,
                                            false
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) { Text("Update ZAR Pricing", color = ElectricGreen) }
                            }
                        }
                    }

                    item {
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Publish Motivational Message", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Headline") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = annMsg, onValueChange = { annMsg = it }, label = { Text("Message") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (annTitle.trim().length >= 2 && annMsg.trim().length >= 4) {
                                            onPublishAnnouncement(annTitle, annMsg, "MOTIVATION")
                                            annTitle = ""
                                            annMsg = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) { Text("Publish Tip", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                    items(announcements, key = { it.id.ifBlank { it.title } }) { a ->
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(a.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    Text(a.message, style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                                }
                                IconButton(onClick = { onDeleteAnnouncement(a.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete tip", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
