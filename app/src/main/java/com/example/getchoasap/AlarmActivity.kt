package com.example.getchoasap

import android.Manifest
import android.content.Intent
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
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.getchoasap.ui.theme.GetchoasapTheme

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
                        CameraPreview(modifier = Modifier.weight(1f).fillMaxWidth())
                    } else {
                        Text("Camera permission is off")
                    }
                    Button(onClick = {
                        startService(
                            Intent(
                                this@AlarmActivity,
                                AlarmService::class.java
                            ).setAction("STOP")
                        )
                        finish()
                    }) { Text("Stop") }
                }
            }
        }
    }
}