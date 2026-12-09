package com.quiet.app.ui

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quiet.app.data.QuietPreferences
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Quiet's UI stays deliberately calm and minimal.
 * We only surface what is truly useful.
 */
@Composable
fun QuietApp(
    onRequestNotificationAccess: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { QuietPreferences(context) }
    val scope = rememberCoroutineScope()

    var hasAccess by remember { mutableStateOf(isNotificationServiceEnabled(context)) }
    var showSettings by remember { mutableStateOf(false) }

    val isFocusActive by prefs.isFocusActive.collectAsState(initial = false)
    val quietedToday by prefs.quietedToday.collectAsState(initial = 0)
    val quietHoursEnabled by prefs.quietHoursEnabled.collectAsState(initial = true)
    val quietHoursStart by prefs.quietHoursStart.collectAsState(initial = 22 * 60)
    val quietHoursEnd by prefs.quietHoursEnd.collectAsState(initial = 7 * 60)

    // Re-check permission periodically
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(2000)
            hasAccess = isNotificationServiceEnabled(context)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (hasAccess) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = { showSettings = !showSettings }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!hasAccess) {
                Spacer(modifier = Modifier.height(48.dp))
                Text(
                    text = "Quiet",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Your phone, calmer by default",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(modifier = Modifier.height(40.dp))
                PermissionCard(onRequestNotificationAccess = onRequestNotificationAccess)
            } else if (showSettings) {
                SettingsScreen(
                    quietHoursEnabled = quietHoursEnabled,
                    quietHoursStart = quietHoursStart,
                    quietHoursEnd = quietHoursEnd,
                    onQuietHoursChanged = { enabled, start, end ->
                        scope.launch {
                            prefs.setQuietHours(enabled, start, end)
                        }
                    },
                    onBack = { showSettings = false }
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Quiet",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Your phone, calmer by default",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Spacer(modifier = Modifier.height(36.dp))

                MainQuietContent(
                    isFocusActive = isFocusActive,
                    quietedToday = quietedToday,
                    quietHoursEnabled = quietHoursEnabled,
                    quietHoursStart = quietHoursStart,
                    quietHoursEnd = quietHoursEnd,
                    onToggleFocus = {
                        scope.launch {
                            prefs.setFocusActive(!isFocusActive)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PermissionCard(onRequestNotificationAccess: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "One permission. Instant calm.",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Quiet needs notification access so it can apply smart defaults and gently hold the noise. Everything stays on your device. No account. No tracking.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onRequestNotificationAccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Enable Quiet", fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "You can turn it off anytime in system settings",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MainQuietContent(
    isFocusActive: Boolean,
    quietedToday: Int,
    quietHoursEnabled: Boolean,
    quietHoursStart: Int,
    quietHoursEnd: Int,
    onToggleFocus: () -> Unit
) {
    // Stats card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$quietedToday",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Light
            )
            Text(
                text = "notifications quieted today",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Quiet Hours status (read-only on main screen)
    if (quietHoursEnabled) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccessTime,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Quiet Hours active",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${formatMinutes(quietHoursStart)} – ${formatMinutes(quietHoursEnd)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    // Focus button
    Button(
        onClick = onToggleFocus,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isFocusActive)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.secondaryContainer,
            contentColor = if (isFocusActive)
                MaterialTheme.colorScheme.onPrimary
            else
                MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Icon(
            imageVector = if (isFocusActive) Icons.Default.SelfImprovement else Icons.Default.NotificationsOff,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = if (isFocusActive) "Focus is on" else "Start Focus",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }

    if (isFocusActive) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Non-urgent notifications are being held",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }

    Spacer(modifier = Modifier.height(40.dp))

    Text(
        text = "Quiet learns what matters to you.\nLong-press any notification → Make quieter.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(bottom = 24.dp)
    )
}

@Composable
fun SettingsScreen(
    quietHoursEnabled: Boolean,
    quietHoursStart: Int,
    quietHoursEnd: Int,
    onQuietHoursChanged: (Boolean, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var enabled by remember { mutableStateOf(quietHoursEnabled) }
    var start by remember { mutableStateOf(quietHoursStart) }
    var end by remember { mutableStateOf(quietHoursEnd) }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Keep it simple. Only change what you need.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Quiet Hours section
        Text(
            text = "Quiet Hours",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "During these hours, Normal notifications are gently held.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Enable Quiet Hours")
            Switch(
                checked = enabled,
                onCheckedChange = {
                    enabled = it
                    onQuietHoursChanged(it, start, end)
                }
            )
        }

        if (enabled) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "From  ${formatMinutes(start)}",
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = start.toFloat(),
                onValueChange = {
                    start = it.toInt()
                    onQuietHoursChanged(enabled, start, end)
                },
                valueRange = 0f..(24 * 60 - 1).toFloat(),
                steps = 47
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Until  ${formatMinutes(end)}",
                style = MaterialTheme.typography.bodyLarge
            )
            Slider(
                value = end.toFloat(),
                onValueChange = {
                    end = it.toInt()
                    onQuietHoursChanged(enabled, start, end)
                },
                valueRange = 0f..(24 * 60 - 1).toFloat(),
                steps = 47
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Done")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Quiet stays fully local. No accounts. No tracking.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

fun formatMinutes(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return String.format(Locale.getDefault(), "%02d:%02d", hours, minutes)
}

fun isNotificationServiceEnabled(context: Context): Boolean {
    val packageName = context.packageName
    val flat = Settings.Secure.getString(
        context.contentResolver,
        "enabled_notification_listeners"
    )
    if (!TextUtils.isEmpty(flat)) {
        val names = flat.split(":")
        for (name in names) {
            val component = ComponentName.unflattenFromString(name)
            if (component != null && component.packageName == packageName) {
                return true
            }
        }
    }
    return false
}
