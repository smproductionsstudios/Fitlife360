package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.MembershipPlan
import com.example.data.UserProfile
import com.example.ui.components.FitLifeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioAttributionFooter
import com.example.ui.components.formatZar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@Composable
fun MembershipScreen(
    profile: UserProfile,
    plans: List<MembershipPlan>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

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
                    Text("Membership Plans", style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                    Text("South African Rand (ZAR) subscription structure", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                }
            }
        }

        item {
            Surface(
                color = AmberContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f))
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = AmberWarning)
                    Column {
                        Text("Payments Not Active Yet", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        Text(
                            "Subscription architecture and ZAR pricing are ready for PayFast, Peach Payments, or Google Play Billing. No charges are processed in this release.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }

        items(plans.filter { it.active }, key = { it.id.ifBlank { it.tier } }) { plan ->
            val isCurrent = profile.membershipTier.equals(plan.tier, ignoreCase = true)
            val isPro = plan.tier.equals("PREMIUM", ignoreCase = true)
            FitLifeCard(
                containerColor = if (isPro) ElectricGreenContainer.copy(alpha = 0.42f) else CharcoalElevated,
                borderColor = if (isPro || isCurrent) ElectricGreen.copy(alpha = 0.55f) else HairlineBorder
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(plan.name, style = MaterialTheme.typography.headlineMedium, color = PureWhite)
                        if (isCurrent) {
                            StatusPill(
                                text = "CURRENT PLAN",
                                textColor = ObsidianBlack,
                                containerColor = ElectricGreen
                            )
                        } else if (!plan.billingActive && isPro) {
                            StatusPill(
                                text = "BILLING SOON",
                                textColor = AmberWarning,
                                containerColor = AmberContainer
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (plan.monthlyPriceZar == 0.0) "R0" else formatZar(plan.monthlyPriceZar),
                            style = MaterialTheme.typography.displayMedium.copy(fontFamily = MonoFontFamily),
                            color = ElectricGreen
                        )
                        Text(" / month", style = MaterialTheme.typography.bodyMedium, color = MistSecondary, modifier = Modifier.padding(bottom = 4.dp))
                    }
                    if (plan.annualPriceZar > 0.0) {
                        Text("Or ${formatZar(plan.annualPriceZar)} / year (when billing is activated)", style = MaterialTheme.typography.labelSmall, color = MistSecondary)
                    }
                    Text(plan.tagline, style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.9f))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        plan.features.forEach { feat ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(16.dp))
                                Text(feat, style = MaterialTheme.typography.bodySmall, color = PureWhite)
                            }
                        }
                    }
                }
            }
        }

        item { StudioAttributionFooter() }
    }
}
