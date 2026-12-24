package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FitLifeOptions
import com.example.data.HealthLog
import com.example.data.PersonalGoal
import com.example.data.WorkoutLog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FitLifeCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalsScreen(
    goals: List<PersonalGoal>,
    workoutLogs: List<WorkoutLog>,
    healthLogs: List<HealthLog>,
    onAddGoal: (String, String, Double, Double, String, String, String, () -> Unit) -> Unit,
    onUpdateGoal: (String, Double, String, String) -> Unit,
    onDeleteGoal: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<PersonalGoal?>(null) }

    val totalWorkoutMins = remember(workoutLogs) { workoutLogs.sumOf { it.durationMinutes } }
    val totalSteps = remember(healthLogs) { healthLogs.filter { it.logType == "STEPS" }.sumOf { it.value } }
    val latestWeight = remember(healthLogs) { healthLogs.firstOrNull { it.logType == "WEIGHT" } }
    val completedGoalsCount = remember(goals) { goals.count { it.status == "COMPLETED" } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Personal Goals", style = MaterialTheme.typography.displayMedium, color = PureWhite)
                    Text("Realistic milestones & live weekly progress report", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                }
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_goal_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New")
                }
            }
        }

        // Weekly Report Card
        item {
            FitLifeCard(
                containerColor = ElectricGreenContainer.copy(alpha = 0.5f),
                borderColor = ElectricGreen.copy(alpha = 0.35f)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Assessment, contentDescription = null, tint = ElectricGreen)
                        Text("Live Activity Report", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ReportStat("Workouts", "${workoutLogs.size}")
                        ReportStat("Active Min", "$totalWorkoutMins")
                        ReportStat("Steps", "${totalSteps.toInt()}")
                        ReportStat("Goals Met", "$completedGoalsCount")
                    }
                    if (latestWeight != null) {
                        Text(
                            text = "Latest body weight: ${String.format(Locale.US, "%.1f", latestWeight.value)} ${latestWeight.unit} (${latestWeight.sourceType})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                    } else {
                        Text(
                            text = "Log body weight or waist measurements in the Tracker tab to see trends here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                    }
                }
            }
        }

        if (goals.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Flag,
                    title = "No goals created yet",
                    message = "Start with realistic habits like 3 workouts per week, 7,500 daily steps, or steady hydration.",
                    actionLabel = "Create First Goal",
                    onAction = { showAddDialog = true }
                )
            }
        } else {
            items(goals, key = { it.id }) { goal ->
                val ratio = (goal.currentValue / goal.targetValue.coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
                val completed = goal.status == "COMPLETED"
                FitLifeCard(containerColor = CharcoalElevated) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(text = goal.category.uppercase())
                                if (completed) {
                                    StatusPill(
                                        text = "COMPLETED",
                                        textColor = ObsidianBlack,
                                        containerColor = ElectricGreen,
                                        icon = Icons.Rounded.CheckCircle
                                    )
                                }
                            }
                            Row {
                                if (!completed) {
                                    IconButton(onClick = { editingGoal = goal }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Update goal", tint = ElectricGreen)
                                    }
                                }
                                IconButton(onClick = { onDeleteGoal(goal.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = CrimsonError)
                                }
                            }
                        }
                        Text(goal.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${formatNumber(goal.currentValue)} / ${formatNumber(goal.targetValue)} ${goal.unit}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricGreen
                            )
                            Text("Target: ${goal.targetDate}", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = ElectricGreen,
                            trackColor = ObsidianBlack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )
                        if (goal.weeklyNote.isNotBlank()) {
                            Text("Note: ${goal.weeklyNote}", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Habit") }
        var currentText by remember { mutableStateOf("0") }
        var targetText by remember { mutableStateOf("12") }
        var unit by remember { mutableStateOf("workouts") }
        var targetDate by remember { mutableStateOf("2027-01-31") }
        var note by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = CharcoalElevated,
            title = { Text("Create Realistic Goal", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Goal title") },
                        singleLine = true,
                        colors = goalFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FitLifeOptions.goalCategories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = currentText,
                            onValueChange = { currentText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Current") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = goalFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = { targetText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Target") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = goalFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unit") },
                            singleLine = true,
                            colors = goalFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetDate,
                            onValueChange = { targetDate = it },
                            label = { Text("Target Date") },
                            singleLine = true,
                            colors = goalFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Weekly reflection / plan") },
                        colors = goalFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = CrimsonError) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tVal = targetText.toDoubleOrNull() ?: 0.0
                        val cVal = currentText.toDoubleOrNull() ?: 0.0
                        when {
                            title.trim().length < 2 -> error = "Enter a goal title (min 2 characters)."
                            tVal <= 0.0 -> error = "Target value must be greater than zero."
                            else -> onAddGoal(title, category, tVal, cVal, unit, targetDate, note) {
                                showAddDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack)
                ) { Text("Save Goal") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = MistSecondary) }
            }
        )
    }

    editingGoal?.let { goal ->
        var currentText by remember { mutableStateOf(formatNumber(goal.currentValue)) }
        var note by remember { mutableStateOf(goal.weeklyNote) }
        var markDone by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { editingGoal = null },
            containerColor = CharcoalElevated,
            title = { Text("Update Progress", color = PureWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(goal.title, style = MaterialTheme.typography.titleSmall, color = ElectricGreen)
                    OutlinedTextField(
                        value = currentText,
                        onValueChange = { currentText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Current (${goal.unit}) — Target ${formatNumber(goal.targetValue)}") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = goalFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Weekly check-in note") },
                        colors = goalFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            markDone = !markDone
                            if (markDone) currentText = formatNumber(goal.targetValue)
                        },
                        border = BorderStroke(1.dp, if (markDone) ElectricGreen else HairlineBorder),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(
                            if (markDone) "Will mark COMPLETED (locked)" else "Mark as Completed",
                            color = if (markDone) ElectricGreen else PureWhite
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cVal = currentText.toDoubleOrNull() ?: goal.currentValue
                        val status = if (markDone) "COMPLETED" else "ACTIVE"
                        onUpdateGoal(goal.id, cVal, status, note)
                        editingGoal = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack)
                ) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { editingGoal = null }) { Text("Cancel", color = MistSecondary) }
            }
        )
    }
}

@Composable
private fun ReportStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily), color = PureWhite)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MistSecondary)
    }
}

@Composable
private fun goalFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricGreen,
    unfocusedBorderColor = HairlineBorder,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite
)

private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
