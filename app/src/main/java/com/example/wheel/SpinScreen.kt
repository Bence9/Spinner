package com.example.wheel

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import kotlinx.coroutines.launch

@Composable
fun SpinScreen(
    wheel: Wheel,
    history: MutableList<Item>,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val rotation = remember(wheel) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var spinning by remember(wheel) { mutableStateOf(false) }
    var result by remember(wheel) { mutableStateOf<Item?>(null) }
    var multi by remember(wheel) { mutableStateOf<List<Item>?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val bgColor = BackgroundColors[wheel.bgColor % BackgroundColors.size]

    // A Vissza gomb a nyertes, az x10 lista és az előzmények oldalt zárja be
    BackHandler(enabled = result != null) { result = null }
    BackHandler(enabled = multi != null) { multi = null }
    BackHandler(enabled = showHistory) { showHistory = false }

    // multiple = false: egy pörgetés, true: 10 pörgetés egyszerre (ugyanaz az elem többször is kijöhet)
    fun startSpin(multiple: Boolean) {
        scope.launch {
            spinning = true
            result = null
            val n = wheel.items.size
            val sweep = 360f / n
            val turns = if (wheel.spinSeconds == 1) Random.nextInt(2, 4) else Random.nextInt(4, 8)
            // x10: tíz egymástól független sorsolás, a kerék az elsőn áll meg
            val picks = if (multiple) List(10) { Random.nextInt(n) } else emptyList()
            val extra = if (picks.isNotEmpty()) {
                val a = picks.first() * sweep + sweep * (0.15f + Random.nextFloat() * 0.7f)
                (((-a - rotation.value) % 360f) + 360f) % 360f
            } else {
                Random.nextFloat() * 360f
            }
            rotation.animateTo(
                rotation.value + 360f * turns + extra,
                tween(wheel.spinSeconds * 1000, easing = FastOutSlowInEasing)
            )
            if (multiple) {
                val picked = picks.map { wheel.items[it] }
                history.addAll(picked)
                multi = picked
            } else {
                // A mutató alatti szelet kiszámítása
                val angle = ((-rotation.value % 360f) + 360f) % 360f
                val picked = wheel.items[(angle / sweep).toInt().coerceIn(0, n - 1)]
                result = picked
                history.add(picked)
            }
            spinning = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
        Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            // A kerék pontosan a terület közepén van, a név a kerék fölötti sáv aljára igazodik
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val wheelOffsetY = 30.dp
                val wheelSize = minOf(maxWidth, maxHeight)
                val spaceAboveWheel = (maxHeight - wheelSize) / 2 + wheelOffsetY

                // Kerék, a közepén a gombbal
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = wheelOffsetY)
                        .size(wheelSize),
                    contentAlignment = Alignment.Center
                ) {
                    WheelPreview(
                        items = wheel.items,
                        modifier = Modifier.fillMaxSize(),
                        rotation = rotation.value,
                        mystery = wheel.mystery,
                        hub = false,
                        springPointer = spinning,
                        edgeMargin = 6.dp
                    )
                    PlayButton(
                        enabled = !spinning,
                        spin = true,
                        ringColor = bgColor,
                        onClick = { startSpin(false) }
                    )
                }

                // A kerék neve: a kerék fölötti sáv alján, állandó távolságra a keréktől
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(spaceAboveWheel),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        text = wheel.name,
                        color = TextColor,
                        fontSize = 40.sp, // betűméret
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        // bottom: a név és a kerék közti távolság
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 70.dp)
                    )
                }
            }

            // Vissza nyíl bal fent
            IconButton(
                onClick = onBack,
                enabled = !spinning,
                modifier = Modifier.align(Alignment.TopStart).padding(horizontal = 20.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextColor)
            }

            if (!spinning) {
                // x10: tíz különböző elem egyszerre
                FloatingActionButton(
                    onClick = { startSpin(true) },
                    shape = CircleShape,
                    containerColor = Accent,
                    contentColor = Bg,
                    modifier = Modifier.align(Alignment.BottomStart).padding(24.dp)
                ) {
                    Text("x10", fontWeight = FontWeight.Bold)
                }

                // Három vonalas menü: szerkesztés, előzmények
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)) {
                    IconButton(
                        onClick = { menuOpen = true },
                        modifier = Modifier.size(56.dp)
                    ) {
                        MenuIcon(tint = TextColor, iconSize = 34.dp)
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        containerColor = CardColor
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit", color = TextColor) },
                            leadingIcon = {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = TextColor)
                            },
                            onClick = {
                                menuOpen = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("History", color = TextColor) },
                            leadingIcon = { HistoryIcon(tint = TextColor) },
                            onClick = {
                                menuOpen = false
                                showHistory = true
                            }
                        )
                    }
                }
            }
        }

        // Nyertes: teljes képernyő, koppintásra bezárul
        result?.let { winner ->
            WinnerScreen(winner = winner, onDismiss = { result = null })
        }

        // x10 eredmények: a tíz kisorsolt elem sorszámozva
        multi?.let { picked ->
            HistoryScreen(
                wheelName = wheel.name,
                history = picked,
                onBack = { multi = null },
                title = "x10 results"
            )
        }

        // Előzmények: külön oldal a kerék fölött
        if (showHistory) {
            HistoryScreen(
                wheelName = wheel.name,
                history = history,
                onBack = { showHistory = false }
            )
        }
    }
}

// Képes nyertesnél a kép körüli rész áttetsző, így látszik, hogy még az appban vagyunk
@Composable
fun WinnerScreen(winner: Item, onDismiss: () -> Unit) {
    val img = rememberBitmap(winner.image, 1600)
    val hasImage = winner.image != null
    val resolvedTextColor = resolveItemTextColor(winner, hasImage)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (hasImage) Color.Black.copy(alpha = 0.72f) else ItemColors[winner.color % ItemColors.size])
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        if (img != null) {
            Image(
                bitmap = img.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (winner.text.isNotBlank()) {
            val textAlignment = if (!hasImage) Alignment.Center else when (winner.textPos) {
                0 -> Alignment.TopCenter
                2 -> Alignment.BottomCenter
                else -> Alignment.Center
            }
            Text(
                text = winner.text,
                color = resolvedTextColor,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    shadow = if (hasImage) Shadow(Color.Black, Offset.Zero, 16f) else null
                ),
                modifier = Modifier
                    .align(textAlignment)
                    .systemBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 72.dp)
            )
        }
        Text(
            text = "Tap to continue",
            color = if (hasImage) Color.White.copy(alpha = 0.8f) else Bg.copy(alpha = 0.7f),
            fontSize = 13.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .systemBarsPadding()
                .padding(bottom = 16.dp)
        )
    }
}