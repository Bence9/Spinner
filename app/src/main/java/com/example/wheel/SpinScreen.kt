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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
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
    var showHistory by remember { mutableStateOf(false) }

    // A Vissza gomb a nyertes képernyőt zárja be
    BackHandler(enabled = result != null) { result = null }
    // ... az előzmények oldalról pedig visszalép a kerékhez
    BackHandler(enabled = showHistory) { showHistory = false }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, enabled = !spinning) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextColor)
                    }
                    Text(
                        text = wheel.name,
                        color = TextColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    YellowCircleButton(enabled = !spinning, onClick = onEdit) { tint ->
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = "Edit wheel",
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    YellowCircleButton(enabled = !spinning, onClick = { showHistory = true }) { tint ->
                        HistoryIcon(tint = tint)
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        WheelPreview(
                            items = wheel.items,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                            rotation = rotation.value,
                            mystery = wheel.mystery,
                            hub = false
                        )
                        PlayButton(
                            enabled = !spinning,
                            spin = true,
                            onClick = {
                                scope.launch {
                                    spinning = true
                                    result = null
                                    val turns = if (wheel.spinSeconds == 1) Random.nextInt(2, 4) else Random.nextInt(4, 8)
                                    val target = rotation.value + 360f * turns + Random.nextFloat() * 360f
                                    rotation.animateTo(
                                        target,
                                        tween(wheel.spinSeconds * 1000, easing = FastOutSlowInEasing)
                                    )
                                    // A mutató alatti szelet kiszámítása
                                    val sweep = 360f / wheel.items.size
                                    val angle = ((-rotation.value % 360f) + 360f) % 360f
                                    val picked = wheel.items[(angle / sweep).toInt().coerceIn(0, wheel.items.size - 1)]
                                    result = picked
                                    history.add(picked)
                                    spinning = false
                                }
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

@Composable
fun WinnerScreen(winner: Item, onDismiss: () -> Unit) {
    val img = rememberBitmap(winner.image, 1600)
    val hasImage = winner.image != null
    val resolvedTextColor = resolveItemTextColor(winner, hasImage)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (hasImage) Color.Black else ItemColors[winner.color % ItemColors.size])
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
