package com.example.getchoasap.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.getchoasap.getchoasapApp
import com.example.getchoasap.schedule.canBookAlarms

private const val ANSWERED = "answered"

private val neededPermissions = buildList {
    add(Manifest.permission.CAMERA)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@Composable
fun AskForPermissions() {
    val activity = LocalActivity.current ?: return
    var blocked by remember { mutableStateOf(emptyList<String>()) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val answered = activity.rememberAnswered()
        blocked = activity.blockedAlarms() + results.filterValues { granted -> !granted }.keys
            .filter { it in answered && !activity.shouldShowRequestPermissionRationale(it) }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        blocked = activity.blockedAlarms()
        activity.rememberAnswered()
        val missing = neededPermissions.filterNot { activity.isGranted(it) }
        val app = activity.getchoasapApp
        val nothingRinging = app.wakeUp.ring.value == null && app.timerRepository.ringing.value.isEmpty()
        if (missing.isNotEmpty() && nothingRinging) launcher.launch(missing.toTypedArray())
    }

    if (blocked.isNotEmpty()) {
        BlockedPermissionsDialog(
            blocked = blocked,
            onOpenSettings = {
                blocked = emptyList()
                activity.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", activity.packageName, null)
                    )
                )
            },
            onClose = { blocked = emptyList() }
        )
    }
}

private fun Activity.blockedAlarms(): List<String> =
    if (canBookAlarms()) emptyList() else listOf(Manifest.permission.SCHEDULE_EXACT_ALARM)

private fun Activity.isGranted(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

private fun Activity.rememberAnswered(): Set<String> {
    val saved = getSharedPreferences("permissions", Context.MODE_PRIVATE)
    val answered = saved.getStringSet(ANSWERED, null).orEmpty() +
        neededPermissions.filter { isGranted(it) || shouldShowRequestPermissionRationale(it) }
    saved.edit { putStringSet(ANSWERED, answered) }
    return answered
}

@Composable
private fun BlockedPermissionsDialog(blocked: List<String>, onOpenSettings: () -> Unit, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Permissions are off") },
        text = { Text(blocked.joinToString("\n\n") { reasonFor(it) }) },
        confirmButton = { Button(onClick = onOpenSettings) { Text("Open settings") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Not now") } }
    )
}

private fun reasonFor(permission: String): String = when (permission) {
    Manifest.permission.CAMERA -> "Camera: needed to see you move, so you can end the alarm."
    Manifest.permission.SCHEDULE_EXACT_ALARM -> "Alarms & reminders: without it no alarm or timer can ring."
    else -> "Notifications: needed to show the alarm when it rings."
}
