package com.example.getchoasap.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.IntentCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleStartEffect
import com.example.getchoasap.ringing.AlarmSound
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val DEFAULT_NAME = "Default"
private const val NOT_AVAILABLE = "Not available"

@Composable
fun RingtonePicker(selected: String?, onChange: (String?) -> Unit) {
    val context = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }
    val name by produceState(DEFAULT_NAME, selected) {
        value = if (selected == null) DEFAULT_NAME else withContext(Dispatchers.IO) { nameOf(context, selected.toUri()) }
    }
    val phoneSounds = rememberLauncherForActivityResult(StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val picked = result.data?.let {
                IntentCompat.getParcelableExtra(it, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            }
            onChange(picked?.takeIf { it != defaultSound }?.toString())
        }
    }
    val ownFiles = rememberLauncherForActivityResult(StartActivityForResult()) { result ->
        result.data?.data?.let { file ->
            context.contentResolver.takePersistableUriPermission(file, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            onChange(file.toString())
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.weight(1f)) {
            TextButton(onClick = { menuOpen = true }) {
                Text("Ringtone: $name", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text(DEFAULT_NAME) }, onClick = {
                    menuOpen = false
                    onChange(null)
                })
                DropdownMenuItem(text = { Text("Phone sounds") }, onClick = {
                    menuOpen = false
                    try {
                        phoneSounds.launch(phoneSoundsIntent(selected))
                    } catch (_: ActivityNotFoundException) {
                    }
                })
                DropdownMenuItem(text = { Text("My audio files") }, onClick = {
                    menuOpen = false
                    try {
                        ownFiles.launch(ownFilesIntent())
                    } catch (_: ActivityNotFoundException) {
                    }
                })
            }
        }
        PreviewButton(selected)
    }
}

@Composable
private fun PreviewButton(ringtone: String?) {
    val context = LocalContext.current
    val sound = remember { AlarmSound(context) }
    var playing by remember(ringtone) { mutableStateOf(false) }
    LifecycleStartEffect(ringtone) {
        onStopOrDispose {
            sound.stop()
            playing = false
        }
    }
    TextButton(onClick = {
        if (playing) sound.stop() else sound.start(ringtone)
        playing = !playing
    }) {
        Text(if (playing) "Stop" else "Play")
    }
}

private val defaultSound: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)

private fun phoneSoundsIntent(selected: String?) = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
    .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
    .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
    .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, defaultSound)
    .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, selected?.toUri() ?: defaultSound)

private fun ownFilesIntent() = Intent(Intent.ACTION_OPEN_DOCUMENT)
    .addCategory(Intent.CATEGORY_OPENABLE)
    .setType("audio/*")
    .putExtra(Intent.EXTRA_LOCAL_ONLY, true)

private fun nameOf(context: Context, sound: Uri): String =
    try {
        if (DocumentsContract.isDocumentUri(context, sound)) {
            context.contentResolver
                .query(sound, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                ?.substringBeforeLast('.')
                ?: NOT_AVAILABLE
        } else {
            sound.getQueryParameter("title") ?: RingtoneManager.getRingtone(context, sound).getTitle(context)
        }
    } catch (e: Exception) {
        NOT_AVAILABLE
    }
