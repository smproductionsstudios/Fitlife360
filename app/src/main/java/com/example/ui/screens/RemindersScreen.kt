package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.components.FitLifeCard
import com.example.ui.components.FitLifeNotifications
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@Composable
fun RemindersScreen(
    profile: UserProfile,
    onSave: (Boolean, Boolean, Boolean, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var workouts by remember(profile.reminderWorkouts) { mutableStateOf(profile.reminderWorkouts) }
    var hydration by remember(profile.reminderHydration) { mutableStateOf(profile.reminderHydration) }
    var motivation by remember(profile.reminderMotivation) { mutableStateOf(profile.reminderMotivation) }
    var time by remember(profile.workoutReminderTime) { mutableStateOf(profile.workoutReminderTime.ifBlank { "06:30" }) }
    var previewFeedback by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val sent = FitLifeNotifications.showReminderPreview(
                context,
                "FITLIFE 360 Reminder",
                "Time to move & hydrate! Every steady session counts."
            )
            previewFeedback = if (sent) "Test notification sent!" else "Could not post notification on this device."
        } else {
            previewFeedback = "Notification permission denied. Preferences still saved to your profile."
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("Notifications", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                    Text("Control workout, hydration & motivation reminders", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                }
            }
        }

        item {
            FitLifeCard(containerColor = CharcoalElevated) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ReminderToggleRow("Workout Reminders", "Daily nudge at your preferred training time", workouts) { workouts = it }
                    ReminderToggleRow("Hydration Reminders", "Gentle prompts to sip water through the day", hydration) { hydration = it }
                    ReminderToggleRow("Motivational Messages", "Realistic encouragement from FITLIFE 360", motivation) { motivation = it }

                    Text("Preferred Workout Reminder Time", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("06:00", "06:30", "12:30", "17:30").forEach { slot ->
                            FilterChip(
                                selected = time == slot,
                                onClick = { time = slot },
                                label = { Text(slot) },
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

                    Button(
                        onClick = { onSave(workouts, hydration, motivation, time) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save Reminder Settings", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val sent = FitLifeNotifications.showReminderPreview(
                                    context,
                                    "FITLIFE 360 Reminder",
                                    "Hydration & workout check-in — stay consistent!"
                                )
                                previewFeedback = if (sent) "Test notification sent!" else "Notification blocked by system."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ElectricGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Send Test Reminder", color = ElectricGreen)
                    }
                    previewFeedback?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = ElectricGreen)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Note: Cloud push notifications (Firebase Cloud Messaging) can be enabled in your Firebase Console for remote campaign delivery.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MistSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBlack,
                checkedTrackColor = ElectricGreen
            )
        )
    }
}
