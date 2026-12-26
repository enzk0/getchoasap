package com.example.getchoasap.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.getchoasap.R

enum class MainTab(val title: String, @param:DrawableRes val icon: Int) {
    ALARM("Alarm", R.drawable.ic_alarm),
    STOPWATCH("Stopwatch", R.drawable.ic_stopwatch),
    TIMER("Timer", R.drawable.ic_timer)
}

@Composable
fun MainTabs(content: @Composable (MainTab) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(MainTab.ALARM) }
    val savedTabs = rememberSaveableStateHolder()

    BackHandler(enabled = selected != MainTab.ALARM) { selected = MainTab.ALARM }

    Scaffold(
        contentWindowInsets = WindowInsets(),
        bottomBar = {
            NavigationBar {
                for (tab in MainTab.entries) {
                    NavigationBarItem(
                        selected = tab == selected,
                        onClick = { selected = tab },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(tab.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) {
            savedTabs.SaveableStateProvider(selected) { content(selected) }
        }
    }
}
