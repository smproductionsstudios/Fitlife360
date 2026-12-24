package com.example.ui.components

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import coil.compose.AsyncImage
import com.example.R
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
import com.example.ui.theme.SlateMuted
import java.text.NumberFormat
import java.util.Locale

fun formatZar(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "ZA"))
    nf.minimumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    nf.maximumFractionDigits = 2
    return "R${nf.format(amount)}"
}

fun drawableForImageKey(imageKey: String): Int = when (imageKey) {
    "strength" -> R.drawable.img_workout_strength_1798110260530
    "cardio" -> R.drawable.img_workout_cardio_1798110261845
    "nutrition" -> R.drawable.img_nutrition_sa_1798110262482
    else -> R.drawable.img_hero_fitness_1798110261102
}

@Composable
fun FitLifeAsyncBanner(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    showSubtitle: Boolean = true
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(ElectricGreen)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "FITLIFE",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = PureWhite
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "360",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ElectricGreen
            )
        }
        if (showSubtitle) {
            Spacer(Modifier.height(1.dp))
            Text(
                text = "Powered by SM PRODUCTIONS STUDIOS",
                style = MaterialTheme.typography.labelSmall,
                color = SlateMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StudioAttributionFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "FITLIFE 360",
            style = MaterialTheme.typography.labelMedium,
            color = ElectricGreen
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Owned & Powered by SM PRODUCTIONS STUDIOS",
            style = MaterialTheme.typography.labelSmall,
            color = SlateMuted
        )
    }
}

@Composable
fun FitLifeCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = HairlineBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val cardMod = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }
    Card(
        modifier = cardMod,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}

@Composable
fun MetricRing(
    progress: Float,
    color: Color,
    trackColor: Color = Color(0xFF1F2B22),
    size: Dp = 64.dp,
    strokeWidth: Dp = 6.dp,
    centerContent: @Composable () -> Unit = {}
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (clamped > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(color, color.copy(alpha = 0.78f), color)),
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

@Composable
fun StatusPill(
    text: String,
    textColor: Color = ElectricGreen,
    containerColor: Color = ElectricGreenContainer,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SourceTypeBadge(sourceType: String) {
    val isVerified = sourceType.equals("VERIFIED", ignoreCase = true)
    StatusPill(
        text = if (isVerified) "VERIFIED" else "ESTIMATE",
        textColor = if (isVerified) ElectricGreen else AmberWarning,
        containerColor = if (isVerified) ElectricGreenContainer else AmberContainer,
        icon = if (isVerified) Icons.Rounded.VerifiedUser else Icons.Outlined.Info
    )
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    FitLifeCard(
        modifier = modifier,
        containerColor = CharcoalElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(ElectricGreenContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MistSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricGreen,
                        contentColor = ObsidianBlack
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun HealthDisclaimerBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = AmberContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Rounded.WarningAmber,
                contentDescription = "Health disclaimer",
                tint = AmberWarning,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Wellness Disclaimer: FITLIFE 360 offers general fitness and nutrition guidance — not medical diagnosis or guaranteed weight-loss results. Calorie values are estimates. Consult a qualified professional before starting intense exercise or changing your diet, and always check ingredient labels for allergies.",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MistSecondary)
            }
        }
        if (trailingText != null && onTrailingClick != null) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onTrailingClick)
                    .heightIn(min = 48.dp),
                color = Color.Transparent
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricGreen,
                        fontFamily = MonoFontFamily
                    )
                }
            }
        }
    }
}

object FitLifeNotifications {
    private const val CHANNEL_ID = "fitlife_reminders"

    fun showReminderPreview(context: Context, title: String, message: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "FITLIFE 360 Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Workout, hydration, and motivational reminders"
                }
                val manager = context.getSystemService(NotificationManager::class.java)
                manager?.createNotificationChannel(channel)
            }
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(
                (System.currentTimeMillis() % 10000).toInt(),
                notification
            )
            true
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
