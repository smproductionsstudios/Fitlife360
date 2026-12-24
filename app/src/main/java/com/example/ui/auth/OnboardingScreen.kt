package com.example.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.UserProfile
import com.example.ui.components.BrandWordmark
import com.example.ui.components.HealthDisclaimerBanner
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    defaultName: String,
    email: String,
    isBusy: Boolean,
    errorBanner: String?,
    onComplete: (UserProfile) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var fullName by remember { mutableStateOf(defaultName) }
    var ageText by remember { mutableStateOf("26") }
    var gender by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("170") }
    var weightText by remember { mutableStateOf("72") }

    var experience by remember { mutableStateOf("Beginner") }
    var goal by remember { mutableStateOf("General Wellness") }
    var environment by remember { mutableStateOf("Both") }

    val selectedDiets = remember { mutableStateListOf("Balanced", "Budget SA") }
    val selectedAllergies = remember { mutableStateListOf<String>() }
    var waterTargetText by remember { mutableStateOf("2500") }
    var stepTargetText by remember { mutableStateOf("8000") }
    var calorieTargetText by remember { mutableStateOf("2000") }
    var localError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricGreen,
        unfocusedBorderColor = HairlineBorder,
        focusedLabelColor = ElectricGreen,
        unfocusedLabelColor = MistSecondary,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        cursorColor = ElectricGreen,
        focusedContainerColor = CharcoalElevated,
        unfocusedContainerColor = CharcoalElevated
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandWordmark()
                    Surface(
                        color = ElectricGreenContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "STEP ${step + 1}/3",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { (step + 1) / 3f },
                    color = ElectricGreen,
                    trackColor = CharcoalElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(99.dp))
                )
                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            when (currentStep) {
                                0 -> {
                                    Text(
                                        "Create Your Profile",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = PureWhite
                                    )
                                    Text(
                                        "Your personal details tailor realistic targets and stay private in Cloud Firestore.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistSecondary
                                    )
                                    OutlinedTextField(
                                        value = fullName,
                                        onValueChange = { fullName = it },
                                        label = { Text("Full Name") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("onboarding_name_input")
                                    )
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = {},
                                        enabled = false,
                                        label = { Text("Google Account Email") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        OutlinedTextField(
                                            value = ageText,
                                            onValueChange = { ageText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Age") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = gender,
                                            onValueChange = { gender = it },
                                            label = { Text("Gender (optional)") },
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        OutlinedTextField(
                                            value = heightText,
                                            onValueChange = { heightText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                            label = { Text("Height (cm)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = weightText,
                                            onValueChange = { weightText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                            label = { Text("Weight (kg)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                1 -> {
                                    Text(
                                        "Training Preferences",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = PureWhite
                                    )
                                    Text(
                                        "We recommend workouts matched to your experience, goals, and space.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistSecondary
                                    )

                                    Text("Fitness Experience", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FitLifeOptions.experienceLevels.forEach { level ->
                                            SelectableChip(level, experience == level) { experience = level }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Text("Primary Goal", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FitLifeOptions.fitnessGoals.forEach { g ->
                                            SelectableChip(g, goal == g) { goal = g }
                                        }
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Text("Preferred Training Space", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FitLifeOptions.environments.forEach { env ->
                                            SelectableChip(env, environment == env) { environment = env }
                                        }
                                    }
                                }

                                else -> {
                                    Text(
                                        "Nutrition & Safe Targets",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = PureWhite
                                    )
                                    Text(
                                        "Flag dietary preferences and allergies so FITLIFE 360 highlights potential triggers in meal plans.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistSecondary
                                    )

                                    Text("Dietary Preferences", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FitLifeOptions.dietaryOptions.forEach { pref ->
                                            val selected = pref in selectedDiets
                                            SelectableChip(pref, selected) {
                                                if (selected) selectedDiets.remove(pref) else selectedDiets.add(pref)
                                            }
                                        }
                                    }

                                    Text("Allergies / Restrictions", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FitLifeOptions.allergyOptions.forEach { allergy ->
                                            val selected = allergy in selectedAllergies
                                            SelectableChip(allergy, selected) {
                                                if (selected) selectedAllergies.remove(allergy) else selectedAllergies.add(allergy)
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedTextField(
                                            value = calorieTargetText,
                                            onValueChange = { calorieTargetText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Daily kcal*") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = waterTargetText,
                                            onValueChange = { waterTargetText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Water (mL)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            colors = fieldColors,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = stepTargetText,
                                        onValueChange = { stepTargetText = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Daily Step Target") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        "*Safe minimum enforced: 1,200 kcal/day. No crash diets or extreme deficits.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistSecondary
                                    )
                                    HealthDisclaimerBanner()
                                }
                            }
                        }
                    }

                    val displayError = localError ?: errorBanner
                    if (displayError != null) {
                        Text(
                            text = displayError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // Bottom navigation buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = {
                                localError = null
                                step -= 1
                            },
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Back", color = PureWhite)
                        }
                    }
                    Button(
                        onClick = {
                            localError = null
                            if (step == 0) {
                                val age = ageText.toLongOrNull() ?: 0L
                                val h = heightText.toDoubleOrNull() ?: 0.0
                                val w = weightText.toDoubleOrNull() ?: 0.0
                                when {
                                    fullName.trim().length < 2 -> localError = "Please enter your full name (at least 2 characters)."
                                    age !in 13..120 -> localError = "Please enter a valid age between 13 and 120."
                                    h !in 100.0..250.0 -> localError = "Height must be between 100 and 250 cm."
                                    w !in 30.0..350.0 -> localError = "Weight must be between 30 and 350 kg."
                                    else -> step = 1
                                }
                            } else if (step == 1) {
                                step = 2
                            } else {
                                val kcal = calorieTargetText.toLongOrNull() ?: 2000L
                                if (kcal < 1200L) {
                                    localError = "For safety, FITLIFE 360 enforces a minimum of 1,200 kcal/day."
                                    return@Button
                                }
                                onComplete(
                                    UserProfile(
                                        fullName = fullName.trim(),
                                        email = email,
                                        age = ageText.toLongOrNull() ?: 26L,
                                        gender = gender.trim(),
                                        heightCm = heightText.toDoubleOrNull() ?: 170.0,
                                        weightKg = weightText.toDoubleOrNull() ?: 72.0,
                                        experienceLevel = experience,
                                        primaryGoal = goal,
                                        environment = environment,
                                        dietaryPreferences = selectedDiets.toList(),
                                        allergies = selectedAllergies.toList(),
                                        membershipTier = "FREE",
                                        onboardingComplete = true,
                                        dailyWaterTargetMl = (waterTargetText.toLongOrNull() ?: 2500L).coerceIn(1000L, 6000L),
                                        dailyStepTarget = (stepTargetText.toLongOrNull() ?: 8000L).coerceIn(1000L, 50000L),
                                        dailyCalorieTarget = kcal.coerceIn(1200L, 6000L)
                                    )
                                )
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricGreen,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .weight(if (step > 0) 1.5f else 1f)
                            .testTag("onboarding_next_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = ObsidianBlack, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (step == 2) "Save & Launch Dashboard" else "Continue",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                if (step == 2) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = CharcoalElevated,
            labelColor = PureWhite,
            selectedContainerColor = ElectricGreen,
            selectedLabelColor = ObsidianBlack
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = HairlineBorder,
            selectedBorderColor = ElectricGreen
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    )
}
