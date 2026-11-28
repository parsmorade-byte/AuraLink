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

val darkScheme = darkColorScheme(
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
            delay(2500L)
            conn = Conn.ON
        }
        if (conn == Conn.ON) {
            seconds = 0L
            while (true) {
                delay(1000L)
                seconds++
            }
        }
        if (conn == Conn.OFF) {
            seconds = 0L
        }
    }

    BackHandler(enabled = screen != Screen.HOME) {
        screen = Screen.HOME
    }

    MaterialTheme(colorScheme = if (darkMode) darkScheme else lightColorScheme()) {
        when (screen) {
            Screen.HOME -> HomeScreen(
                conn = conn,
                seconds = seconds,
                server = server,
                onToggle = {
                    conn = if (conn == Conn.OFF) Conn.CONNECTING else Conn.OFF
                },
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                onClick = onServers,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(server.flag, fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Selected server",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(server.city, style = MaterialTheme.typography.titleMedium)
                    }
                    Text("›", style = MaterialTheme.typography.titleLarge)
                }
            }

            Spacer(Modifier.weight(1f))
            ConnectButton(conn = conn, onClick = onToggle)
            Spacer(Modifier.height(32.dp))

            val label = when (conn) {
                Conn.ON -> "Connected"
                Conn.CONNECTING -> "Connecting…"
                Conn.OFF -> "Disconnected"
            }
            Text(label, style = MaterialTheme.typography.headlineSmall)
            Text(formatDuration(seconds), style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
fun ConnectButton(conn: Conn, onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "connect")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse",
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
        label = "sweep",
    )
    val accent by animateColorAsState(
        targetValue = when (conn) {
            Conn.ON -> MaterialTheme.colorScheme.primary
            Conn.CONNECTING -> MaterialTheme.colorScheme.tertiary
            Conn.OFF -> MaterialTheme.colorScheme.outline
        },
        label = "accent",
    )
    val scaleValue = if (conn == Conn.CONNECTING) pulse else 1f

    Box(
        modifier = Modifier
            .size(220.dp)
            .scale(scaleValue)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawCircle(
                color = accent,
                radius = size.minDimension / 2 - stroke / 2,
                style = Stroke(width = stroke),
            )
            if (conn == Conn.CONNECTING) {
                drawArc(
                    color = accent,
                    startAngle = sweep,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.PowerSettingsNew,
            contentDescription = "Connect",
            tint = accent,
            modifier = Modifier.size(72.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServersScreen(
    selected: Server,
    onSelect: (Server) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Choose server") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(serverList) { s ->
                Card(
                    onClick = { onSelect(s) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(s.flag, fontSize = 28.sp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.city, style = MaterialTheme.typography.titleMedium)
                            Text(s.country, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${s.ping} ms", style = MaterialTheme.typography.labelLarge)
                        if (s == selected) {
                            Spacer(Modifier.width(12.dp))
                            Icon(Icons.Filled.Check, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    darkMode: Boolean,
    onDarkMode: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    var notifications by remember { mutableStateOf(true) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingRow("Dark mode", darkMode, onDarkMode)
            SettingRow("Notifications", notifications) { notifications = it }
            Text("Version 1.0 · UI prototype, no real VPN is created")
        }
    }
}

@Composable
fun SettingRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

fun formatDuration(totalSeconds: Long): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return "%02d:%02d:%02d".format(h, m, s)
}
