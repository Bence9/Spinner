package com.example.wheel

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent,
                    onPrimary = Bg,
                    background = Bg,
                    surface = CardColor,
                    onBackground = TextColor,
                    onSurface = TextColor,
                    onSurfaceVariant = MutedColor,
                    outline = Color(0xFF4A4E50)
                )
            ) {
                App()
            }
        }
    }
}

@Composable
fun App() {
    var screen by remember { mutableStateOf(Screen.Start) }
    var selected by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val wheels = remember {
        mutableStateListOf<Wheel>().apply { addAll(loadWheels(context)) }
    }
    // A pörgetések előzménye: csak a memóriában él (nem kerül mentésre),
    // és egy kerék megnyitásakor újraindul
    val history = remember { mutableStateListOf<Item>() }

    LaunchedEffect(Unit) {
        val snapshot = wheels.toList()
        withContext(Dispatchers.IO) { cleanupImages(context, snapshot) }
    }

    // A telefon Vissza gombja egy lépést lép vissza
    BackHandler(enabled = screen != Screen.Start) {
        screen = when (screen) {
            Screen.EditWheel -> Screen.Spin
            Screen.Spin, Screen.NewWheel -> Screen.Wheels
            else -> Screen.Start
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
        when (screen) {
            Screen.Start -> StartScreen(onStart = { screen = Screen.Wheels })
            Screen.Wheels -> WheelsScreen(
                wheels = wheels,
                onBack = { screen = Screen.Start },
                onAdd = { screen = Screen.NewWheel },
                onOpen = { selected = it; history.clear(); screen = Screen.Spin },
                onDelete = {
                    wheels.removeAt(it)
                    saveWheels(context, wheels)
                },
                onImport = { uri ->
                    scope.launch {
                        val imported = withContext(Dispatchers.IO) { importWheels(context, uri) }
                        if (imported.isNullOrEmpty()) {
                            Toast.makeText(context, "Import failed: not a valid wheel file", Toast.LENGTH_LONG).show()
                        } else {
                            wheels.addAll(imported)
                            saveWheels(context, wheels)
                            Toast.makeText(context, "Imported ${imported.size} wheel(s)", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
            Screen.NewWheel -> NewWheelScreen(
                title = "New wheel",
                initial = null,
                onBack = { screen = Screen.Wheels },
                onSave = {
                    wheels.add(it)
                    saveWheels(context, wheels)
                    screen = Screen.Wheels
                }
            )
            Screen.Spin -> SpinScreen(
                wheel = wheels[selected],
                history = history,
                onBack = { screen = Screen.Wheels },
                onEdit = { screen = Screen.EditWheel }
            )
            Screen.EditWheel -> NewWheelScreen(
                title = "Edit wheel",
                initial = wheels[selected],
                onBack = { screen = Screen.Spin },
                onSave = {
                    wheels[selected] = it
                    saveWheels(context, wheels)
                    screen = Screen.Spin
                },
                onExport = { uri ->
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { exportWheel(context, wheels[selected], uri) }
                        Toast.makeText(
                            context,
                            if (ok) "Wheel exported" else "Export failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }
    }
}