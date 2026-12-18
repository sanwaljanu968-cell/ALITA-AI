package com.alita.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    private val tick = mutableIntStateOf(0)

    override fun onResume() {
        super.onResume()
        tick.intValue = tick.intValue + 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Alarms.rescheduleAll(this)
        setContent { AlitaTheme { App(tick.intValue) } }
    }
}

@Composable
fun App(tick: Int) {
    val ctx = LocalContext.current
    val store = remember { Store(ctx) }
    var screen by remember { mutableStateOf("home") }
    val history = remember { mutableStateListOf<Pair<String, String>>() }
    BackHandler(enabled = screen != "home") { screen = "home" }
    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B1D55), Navy, Ink)))
    ) {
        when (screen) {
            "chat" -> ChatScreen(store, history) { screen = "home" }
            "settings" -> SettingsScreen(store, tick, { screen = "home" }, { screen = "memory" })
            "memory" -> MemoryScreen(store) { screen = "home" }
            else -> HomeScreen(store, history, { screen = "chat" }, { screen = "settings" }, { screen = "memory" })
        }
    }
}
