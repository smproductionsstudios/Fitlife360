package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FitLifeOptions
import com.example.data.UserProfile
import com.example.data.Workout
import com.example.data.WorkoutLog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FitLifeAsyncBanner
import com.example.ui.components.FitLifeCard
import com.example.ui.components.SourceTypeBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.drawableForImageKey
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutsScreen(
    profile: UserProfile,
    workouts: List<Workout>,
    workoutLogs: List<WorkoutLog>,
    isBusy: Boolean,
    onCompleteWorkout: (Workout, String, String, () -> Unit) -> Unit,
    onDeleteWorkoutLog: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedEnv by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var activeWorkout by remember { mutableStateOf<Workout?>(null) }

    val filtered = remember(workouts, selectedCategory, selectedEnv, searchQuery) {
        workouts.filter { w ->
            val catMatch = selectedCategory == "All" ||
                w.category.equals(selectedCategory, ignoreCase = true) ||
                (selectedCategory == "Beginner" && w.beginnerFriendly)
            val envMatch = selectedEnv == "All" || w.environment == selectedEnv || w.environment == "Both"
            val qMatch = searchQuery.isBlank() ||
                w.title.contains(searchQuery, ignoreCase = true) ||
                w.description.contains(searchQuery, ignoreCase = true)
            w.active && catMatch && envMatch && qMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Workout Centre", style = MaterialTheme.typography.displayMedium, color = PureWhite)
            Text("Home, gym & beginner programmes built for sustainable strength", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianBlack,
            contentColor = ElectricGreen,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ElectricGreen
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Programmes (${filtered.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Completed (${workoutLogs.size})") }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search workouts...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MistSecondary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = MistSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricGreen,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedContainerColor = CharcoalElevated,
                            unfocusedContainerColor = CharcoalElevated
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FitLifeOptions.workoutCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CharcoalElevated,
                                    labelColor = PureWhite,
                                    selectedContainerColor = ElectricGreen,
                                    selectedLabelColor = ObsidianBlack
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Home", "Gym").forEach { env ->
                            FilterChip(
                                selected = selectedEnv == env,
                                onClick = { selectedEnv = env },
                                label = { Text(env) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianBlack,
                                    labelColor = MistSecondary,
                                    selectedContainerColor = ElectricGreenContainer,
                                    selectedLabelColor = ElectricGreen
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedEnv == env,
                                    borderColor = HairlineBorder,
                                    selectedBorderColor = ElectricGreen
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.FitnessCenter,
                            title = "No matching workouts",
                            message = "Try resetting your category, space, or search filters.",
                            actionLabel = "Reset Filters",
                            onAction = {
                                selectedCategory = "All"
                                selectedEnv = "All"
                                searchQuery = ""
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.id.ifBlank { it.title } }) { workout ->
                        val locked = workout.premiumOnly && profile.membershipTier != "PREMIUM"
                        FitLifeCard(
                            onClick = { activeWorkout = workout },
                            modifier = Modifier.testTag("workout_card_${workout.id}")
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                ) {
                                    FitLifeAsyncBanner(
                                        drawableRes = drawableForImageKey(workout.imageKey),
                                        contentDescription = workout.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(ObsidianBlack.copy(alpha = 0.1f), ObsidianBlack.copy(alpha = 0.85f))
                                                )
                                            )
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        StatusPill(text = workout.category.uppercase())
                                        if (locked) {
                                            StatusPill(
                                                text = "PRO",
                                                textColor = ObsidianBlack,
                                                containerColor = ElectricGreen,
                                                icon = Icons.Rounded.Lock
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(workout.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        workout.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "${workout.durationMinutes} min • ${workout.difficulty} • ${workout.environment}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite
                                            )
                                        }
                                        Text(
                                            "~${workout.estimatedCalories} kcal",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (workoutLogs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.CheckCircle,
                            title = "No completed sessions yet",
                            message = "Open any workout and tap Mark Completed to record real progress to Cloud Firestore.",
                            actionLabel = "Browse Programmes",
                            onAction = { selectedTab = 0 }
                        )
                    }
                } else {
                    items(workoutLogs, key = { it.id }) { log ->
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.workoutTitle, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "${log.dateKey} • ${log.durationMinutes} min • ~${log.estimatedCalories} kcal",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistSecondary
                                    )
                                    if (log.notes.isNotBlank()) {
                                        Text(log.notes, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    SourceTypeBadge(log.sourceType)
                                }
                                IconButton(onClick = { onDeleteWorkoutLog(log.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete log", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeWorkout?.let { workout ->
        var sourceType by remember { mutableStateOf("ESTIMATE") }
        var notes by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { activeWorkout = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CharcoalElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = "${workout.category} • ${workout.difficulty}")
                    Text("~${workout.estimatedCalories} kcal est.", style = MaterialTheme.typography.labelMedium, color = ElectricGreen)
                }
                Text(workout.title, style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                Text(workout.description, style = MaterialTheme.typography.bodyMedium, color = MistSecondary)

                Surface(
                    color = ObsidianBlack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Duration", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            Text("${workout.durationMinutes} min", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        }
                        Column {
                            Text("Environment", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            Text(workout.environment, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        }
                        Column {
                            Text("Equipment", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                            Text(workout.equipment.take(18), style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        }
                    }
                }

                Text("Exercise Instructions", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                workout.instructions.forEachIndexed { idx, stepText ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            color = ElectricGreenContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricGreen,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                        Text(stepText, style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.9f))
                    }
                }

                Text("Log Measurement Basis", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ESTIMATE" to "Estimate", "VERIFIED" to "Verified (Watch/Timer)").forEach { (key, label) ->
                        FilterChip(
                            selected = sourceType == key,
                            onClick = { sourceType = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricGreen,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = ObsidianBlack,
                                labelColor = MistSecondary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Session note (optional)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricGreen,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onCompleteWorkout(workout, sourceType, notes) {
                            activeWorkout = null
                            selectedTab = 1
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricGreen,
                        contentColor = ObsidianBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mark_workout_complete_button")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Mark Workout Completed", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
