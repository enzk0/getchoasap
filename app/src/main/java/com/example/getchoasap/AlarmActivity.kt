package com.example.getchoasap

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.getchoasap.ui.theme.GetchoasapTheme

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GetchoasapTheme {
                Column(modifier = Modifier.padding(32.dp)) {
                    Text(
                        "Wake Up!"
                    )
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