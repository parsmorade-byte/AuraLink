package com.example.auralink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class Screen { Home, Servers, Settings }
enum class Conn { Disconnected, Connecting, Connected }

data class Server(val flag: String, val city: String, val country: String, val ping: Int)

val servers = listOf(
    Server("🇩🇪", "Frankfurt", "Germany", 28),
    Server("🇳🇱", "Amsterdam", "Netherlands", 34),
    Server("🇬🇧", "London", "United Kingdom", 41),
    Server("🇹🇷", "Istanbul", "Turkey", 66),
    Server("🇺🇸", "New York", "United States", 96),
    Server("🇸🇬", "Singapore", "Singapore", 118),
    Server("🇯🇵", "Tokyo", "Japan", 142),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    tertiary = Color(0xFFFFB86B),
    background = Color(0xFF0B0F1A),
    surface = Color(0xFF151B2B),
    surfaceVariant = Color(0xFF1C2435),
    onBackground = Color(0xFFE6EAF2),
    onSurface = Color(0xFFE6EAF2),
    onSurfaceVariant = Color(0xFF9AA4B8),
    outline = Color(0xFF4A5568),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AuraLinkApp() }
    }
}

@Composable
fun AuraLinkApp() {
    var darkMode by remember { mutableStateOf(true) }
    var screen by remember { mutableStateOf(Screen.Home) }
    var conn by remember { mutableStateOf(Conn.Disconnected) }
    var server by remember { mutableStateOf(servers[0]) }
    var seconds by remember { mutableLongStateOf(0L) }

    // Simulates connection states and the timer. No real VPN is created.
    LaunchedEffect(conn) {
        when (conn) {
            Conn.Connecting -> {
                delay(2500)
                conn = Conn.Connected
            }
            Conn.Connected -> {
                seconds = 0L
                while (true) {
                    delay(1000)
                    seconds++
                }
            }
            Conn.Disconnected -> {
                seconds = 0L
            }
        }
    }

    BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }

    MaterialTheme(
        colorScheme = if (darkMode) DarkScheme else lightColorScheme(),
    ) {
        when (screen) {
            Screen.Home -> HomeScreen(
                conn = conn,
                seconds = seconds,
                server = server,
                onToggle = {
                    conn = if (conn == Conn.Disconnected) Conn.Connecting else Conn.Disconnected
                },
                onServers = { screen = Screen.Servers },
                onSettings = { screen = Screen.Settings },
            )
            Screen.Servers -> ServersScreen(
                selected = server,
                onSelect = {
                    server = it
                    screen = Screen.Home
                },
                onBack = { screen = Screen.Home },
            )
            Screen.Settings -> SettingsScreen(
                darkMode = darkMode,
                onDarkMode = { darkMode = it },
                onBack = { screen = Screen.Home },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    conn: Conn,
    seconds: Long,
    server: Server,
    onToggle: () -> Unit,
    onServers: () -> Unit,
    onSettings: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme
