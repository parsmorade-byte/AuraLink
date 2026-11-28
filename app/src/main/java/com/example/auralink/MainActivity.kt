package com.example.auralink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

enum class Screen { HOME, SERVERS, SETTINGS }
enum class Conn { OFF, CONNECTING, ON }

data class Server(val flag: String, val city: String, val country: String, val ping: Int)

val serverList = listOf(
    Server("🇩🇪", "Frankfurt", "Germany", 28),
    Server("🇳🇱", "Amsterdam", "Netherlands", 34),
    Server("🇬🇧", "London", "United Kingdom", 41),
    Server("🇹🇷", "Istanbul", "Turkey", 66),
    Server("🇺🇸", "New York", "United States", 96),
    Server("🇸🇬", "Singapore", "Singapore", 118),
    Server("🇯🇵", "Tokyo", "Japan", 142),
)

val DarkScheme = darkColorScheme(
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
    var screen by remember { mutableStateOf(Screen.HOME) }
    var conn by remember { mutableStateOf(Conn.OFF) }
    var server by remember { mutableStateOf(serverList[0]) }
    var seconds by remember { mutableLongStateOf(0L) }

    // Simulates connection states and the timer. No real VPN is created.
    LaunchedEffect(conn) {
        if (conn == Conn.CONNECTING) {
            delay(2500)
            conn = Conn.ON
        }
        if (conn == Conn.ON) {
            seconds = 0L
            while (true) {
                delay(1000)
                seconds++
            }
        }
        if (conn == Conn.OFF) {
            seconds = 0L
        }
    }

    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }

    MaterialTheme(colorScheme = if (darkMode) DarkScheme else lightColorScheme()) {
        when (screen) {
            Screen.HOME -> HomeScreen(
                conn = conn,
                seconds = seconds,
                server = server,
                onToggle = { conn = if (conn == Conn.OFF) Conn.CONNECTING else Conn.OFF },
                onServers = { screen = Screen.SERVERS },
                onSettings = { screen = Screen.SETTINGS },
            )
            Screen.SERVERS -> ServersScreen(
                selected = server,
                onSelect = { chosen ->
                    server = chosen
                    screen = Screen.HOME
                },
                onBack = { screen = Screen.HOME },
            )
            Screen.SETTINGS -> SettingsScreen(
                darkMode = darkMode,
                onDarkMode = { darkMode = it },
                onBack = { screen = Screen.HOME },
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("AuraLink", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                onClick = onServers,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(server.flag, fontSize = 28.sp)
                    Spacer(Modifier.
