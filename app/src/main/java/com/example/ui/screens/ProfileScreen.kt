package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FitLifeOptions
import com.example.data.UserProfile
import com.example.ui.components.FitLifeCard
import com.example.ui.components.HealthDisclaimerBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAttributionFooter
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    isAdmin: Boolean,
    isBusy: Boolean,
    onSaveProfile: (UserProfile) -> Unit,
    onOpenMembership: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    var fullName by remember(profile.id, profile.fullName) { mutableStateOf(profile.fullName) }
    var ageText by remember(profile.id, profile.age) { mutableStateOf(profile.age.toString()) }
    var heightText by remember(profile.id, profile.heightCm) { mutableStateOf(profile.heightCm.toInt().toString()) }
    var weightText by remember(profile.id, profile.weightKg) { mutableStateOf(profile.weightKg.toString()) }
    var goal by remember(profile.id, profile.primaryGoal) { mutableStateOf(profile.primaryGoal) }
    var experience by remember(profile.id, profile.experienceLevel) { mutableStateOf(profile.experienceLevel) }
    var environment by remember(profile.id, profile.environment) { mutableStateOf(profile.environment) }
    var waterText by remember(profile.id, profile.dailyWaterTargetMl) { mutableStateOf(profile.dailyWaterTargetMl.toString()) }
    var stepText by remember(profile.id, profile.dailyStepTarget) { mutableStateOf(profile.dailyStepTarget.toString()) }
    var kcalText by remember(profile.id, profile.dailyCalorieTarget) { mutableStateOf(profile.dailyCalorieTarget.toString()) }
    val diets = remember(profile.id, profile.dietaryPreferences) { mutableStateListOf(*profile.dietaryPreferences.toTypedArray()) }
    val allergies = remember(profile.id, profile.allergies) { mutableStateListOf(*profile.allergies.toTypedArray()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricGreen,
        unfocusedBorderColor = HairlineBorder,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite
    )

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
                    Text("Personal Profile", style = MaterialTheme.typography.displayMedium, color = PureWhite)
                    Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                }
                StatusPill(
                    text = if (profile.membershipTier == "PREMIUM") "PRO MEMBER" else "FREE TIER",
                    textColor = if (profile.membershipTier == "PREMIUM") ObsidianBlack else ElectricGreen,
                    containerColor = if (profile.membershipTier == "PREMIUM") ElectricGreen else ElectricGreenContainer
                )
            }
        }

        // Quick navigation rows
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "Membership & Plans (ZAR)",
                    subtitle = "Current: ${profile.membershipTier} • Billing architecture preview",
                    onClick = onOpenMembership,
                    testTag = "open_membership_button"
                )
                SettingsRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Notifications & Reminders",
                    subtitle = "Workout (${profile.workoutReminderTime}), hydration & motivation controls",
                    onClick = onOpenReminders,
                    testTag = "open_reminders_button"
                )
                if (isAdmin) {
                    SettingsRow(
                        icon = Icons.Rounded.AdminPanelSettings,
                        title = "Admin Studio Dashboard",
                        subtitle = "Manage users, workouts, SA meals, plans & announcements",
                        onClick = onOpenAdmin,
                        accent = true,
                        testTag = "open_admin_button"
                    )
                }
            }
        }

        // Edit Profile Form
        item {
            FitLifeCard(containerColor = CharcoalElevated) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Edit Details & Targets", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter { c -> c.isDigit() } },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = kcalText,
                            onValueChange = { kcalText = it.filter { c -> c.isDigit() } },
                            label = { Text("kcal/day") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = waterText,
                            onValueChange = { waterText = it.filter { c -> c.isDigit() } },
                            label = { Text("Water mL") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = stepText,
                            onValueChange = { stepText = it.filter { c -> c.isDigit() } },
                            label = { Text("Steps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Goal", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FitLifeOptions.fitnessGoals.forEach { g ->
                            FilterChip(
                                selected = goal == g,
                                onClick = { goal = g },
                                label = { Text(g, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricGreen, selectedLabelColor = ObsidianBlack, containerColor = ObsidianBlack, labelColor = MistSecondary),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Text("Experience & Training Space", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FitLifeOptions.experienceLevels.forEach { lv ->
                            FilterChip(
                                selected = experience == lv,
                                onClick = { experience = lv },
                                label = { Text(lv, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricGreen, selectedLabelColor = ObsidianBlack, containerColor = ObsidianBlack, labelColor = MistSecondary),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                        FitLifeOptions.environments.forEach { env ->
                            FilterChip(
                                selected = environment == env,
                                onClick = { environment = env },
                                label = { Text(env, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricGreenContainer, selectedLabelColor = ElectricGreen, containerColor = ObsidianBlack, labelColor = MistSecondary),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Text("Dietary Preferences", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FitLifeOptions.dietaryOptions.forEach { pref ->
                            val sel = pref in diets
                            FilterChip(
                                selected = sel,
                                onClick = { if (sel) diets.remove(pref) else diets.add(pref) },
                                label = { Text(pref, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricGreen, selectedLabelColor = ObsidianBlack, containerColor = ObsidianBlack, labelColor = MistSecondary),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Text("Allergies / Restrictions", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FitLifeOptions.allergyOptions.forEach { al ->
                            val sel = al in allergies
                            FilterChip(
                                selected = sel,
                                onClick = { if (sel) allergies.remove(al) else allergies.add(al) },
                                label = { Text(al, style = MaterialTheme.typography.bodySmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricGreenContainer, selectedLabelColor = ElectricGreen, containerColor = ObsidianBlack, labelColor = MistSecondary),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    errorMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = CrimsonError) }

                    Button(
                        onClick = {
                            val kcal = kcalText.toLongOrNull() ?: 2000L
                            if (fullName.trim().length < 2) {
                                errorMsg = "Name must be at least 2 characters."
                            } else if (kcal < 1200L) {
                                errorMsg = "Safe calorie minimum is 1,200 kcal/day."
                            } else {
                                errorMsg = null
                                onSaveProfile(
                                    profile.copy(
                                        fullName = fullName.trim(),
                                        age = (ageText.toLongOrNull() ?: profile.age).coerceIn(13L, 120L),
                                        heightCm = (heightText.toDoubleOrNull() ?: profile.heightCm).coerceIn(100.0, 250.0),
                                        weightKg = (weightText.toDoubleOrNull() ?: profile.weightKg).coerceIn(30.0, 350.0),
                                        primaryGoal = goal,
                                        experienceLevel = experience,
                                        environment = environment,
                                        dietaryPreferences = diets.toList(),
                                        allergies = allergies.toList(),
                                        dailyCalorieTarget = kcal.coerceIn(1200L, 6000L),
                                        dailyWaterTargetMl = (waterText.toLongOrNull() ?: 2500L).coerceIn(1000L, 6000L),
                                        dailyStepTarget = (stepText.toLongOrNull() ?: 8000L).coerceIn(1000L, 50000L)
                                    )
                                )
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("save_profile_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save Profile Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CrimsonContainer.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CrimsonError)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = CrimsonError, fontWeight = FontWeight.SemiBold)
            }
        }

        item { HealthDisclaimerBanner() }
        item { StudioAttributionFooter() }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    accent: Boolean = false,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = if (accent) ElectricGreenContainer.copy(alpha = 0.65f) else CharcoalElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (accent) ElectricGreen.copy(alpha = 0.45f) else HairlineBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MistSecondary)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MistSecondary)
        }
    }
}
