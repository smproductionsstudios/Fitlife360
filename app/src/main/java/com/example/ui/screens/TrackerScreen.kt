package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FitLifeOptions
import com.example.data.HealthLog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FitLifeCard
import com.example.ui.components.HealthDisclaimerBanner
import com.example.ui.components.SourceTypeBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrackerScreen(
    healthLogs: List<HealthLog>,
    onLogHealth: (String, Double, String, String, String) -> Unit,
    onDeleteLog: (String) -> Unit
) {
    var selectedType by remember { mutableStateOf("WATER") }
    var valueText by remember { mutableStateOf("") }
    var sourceType by remember { mutableStateOf("ESTIMATE") }
    var noteText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val unitForType = when (selectedType) {
        "WATER" -> "mL"
        "STEPS" -> "steps"
        "SLEEP" -> "hrs"
        "WEIGHT" -> "kg"
        else -> "cm"
    }

    val hintForType = when (selectedType) {
        "WATER" -> "e.g., 500"
        "STEPS" -> "e.g., 6500"
        "SLEEP" -> "e.g., 7.5"
        "WEIGHT" -> "e.g., 71.5"
        else -> "e.g., 82"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Health Tracker", style = MaterialTheme.typography.displayMedium, color = PureWhite)
            Text(
                "Manual entry for hydration, steps, sleep & body measurements. Every log labels Estimate vs Verified.",
                style = MaterialTheme.typography.bodySmall,
                color = MistSecondary
            )
        }

        item {
            FitLifeCard(containerColor = CharcoalElevated) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Log Measurement", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FitLifeOptions.healthLogTypes.forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = t },
                                label = { Text(t) },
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
                        value = valueText,
                        onValueChange = { valueText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Value ($unitForType) — $hintForType") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricGreen,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracker_value_input")
                    )

                    Text("Data Source Classification", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = sourceType == "ESTIMATE",
                            onClick = { sourceType = "ESTIMATE" },
                            label = { Text("Estimate (Manual)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberWarning,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = ObsidianBlack,
                                labelColor = MistSecondary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = sourceType == "VERIFIED",
                            onClick = { sourceType = "VERIFIED" },
                            label = { Text("Verified (Scale/Device)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricGreen,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = ObsidianBlack,
                                labelColor = MistSecondary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Optional note (e.g., morning fasted weight)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricGreen,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    localError?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = CrimsonError) }

                    Button(
                        onClick = {
                            val parsed = valueText.toDoubleOrNull()
                            if (parsed == null || parsed <= 0.0) {
                                localError = "Please enter a valid number greater than 0."
                            } else {
                                localError = null
                                onLogHealth(selectedType, parsed, unitForType, sourceType, noteText)
                                valueText = ""
                                noteText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("tracker_save_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Save $selectedType Entry", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("History (${healthLogs.size})", style = MaterialTheme.typography.titleLarge, color = PureWhite)
        }

        if (healthLogs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.MonitorHeart,
                    title = "No health entries yet",
                    message = "Record water, steps, sleep, or body measurements above. Every entry is stored privately in Cloud Firestore."
                )
            }
        } else {
            items(healthLogs, key = { it.id }) { log ->
                FitLifeCard(containerColor = CharcoalElevated) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(log.logType, style = MaterialTheme.typography.labelMedium, color = ElectricGreen)
                                SourceTypeBadge(log.sourceType)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${if (log.value % 1.0 == 0.0) log.value.toInt() else String.format(Locale.US, "%.1f", log.value)} ${log.unit}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                                color = PureWhite
                            )
                            Text(
                                text = log.dateKey + if (log.note.isNotBlank()) " • ${log.note}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                        }
                        IconButton(onClick = { onDeleteLog(log.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete health entry", tint = CrimsonError)
                        }
                    }
                }
            }
        }

        item { HealthDisclaimerBanner() }
    }
}
