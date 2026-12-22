package com.example.getchoasap.ringing

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.getchoasap.motion.CameraPreview
import com.example.getchoasap.ui.theme.GetchoasapTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            AlarmService.ringing.first { ringing -> !ringing }
            finish()
        }
        val hasCameraPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        setContent {
            GetchoasapTheme {
                Column(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                    Text(
                        "Wake Up!"
                    )
                    if (hasCameraPermission) {
                        var progress by remember { mutableFloatStateOf(0f) }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        CameraPreview(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            onProgress = { value ->
                                progress = value
                                if (value >= 1f) AlarmService.stop(this@AlarmActivity)
                            }
                        )
                    } else {
                        Text("Camera permission is off")
                    }
                    Button(onClick = { AlarmService.stop(this@AlarmActivity) }) { Text("Stop") }
                }
            }
        }
    }
}
