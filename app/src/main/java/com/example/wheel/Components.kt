package com.example.wheel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// Kerek play gomb (a kerék közepére)
// Kerek gomb a kerék közepére: play ikon (kezdőképernyő) vagy körbeforgó nyíl (spin = true)
@Composable
fun PlayButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    buttonSize: Dp = 120.dp,
    containerColor: Color = Accent,
    spin: Boolean = false,
    ringColor: Color = Bg
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Bg,
            disabledContainerColor = containerColor,
            disabledContentColor = Bg
        ),
        modifier = Modifier.size(buttonSize).border(4.dp, ringColor, CircleShape)
    ) {
        if (spin) {
            SpinIcon(tint = Bg, modifier = Modifier.size(buttonSize * 0.5f))
        } else {
            Canvas(modifier = Modifier.size(buttonSize * 0.36f)) {
                val play = Path().apply {
                    moveTo(size.width * 0.15f, 0f)
                    lineTo(size.width, size.height / 2)
                    lineTo(size.width * 0.15f, size.height)
                    close()
                }
                drawPath(play, Bg)
            }
        }
    }
}

// Körbeforgó nyíl ikon (a pörgetés gombra), kézzel rajzolva
@Composable
fun SpinIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val c = Offset(w / 2, w / 2)
        val r = w * 0.34f
        val lineW = w * 0.13f
        // Kör, a tetején nyitva, az óramutató járásával megegyező irányban
        drawArc(
            color = tint,
            startAngle = 310f,
            sweepAngle = 280f,
            useCenter = false,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(r * 2, r * 2),
            style = Stroke(width = lineW, cap = StrokeCap.Round)
        )
        // Nyílhegy a kör végén, a nyitott rész felé mutat
        val a = Math.toRadians(230.0)
        val px = c.x + r * cos(a).toFloat()
        val py = c.y + r * sin(a).toFloat()
        val dx = -sin(a).toFloat()
        val dy = cos(a).toFloat()
        val head = w * 0.28f
        val half = w * 0.2f
        val arrow = Path().apply {
            moveTo(px + dx * head * 0.6f, py + dy * head * 0.6f)
            lineTo(px - dx * head * 0.4f - dy * half, py - dy * head * 0.4f + dx * half)
            lineTo(px - dx * head * 0.4f + dy * half, py - dy * head * 0.4f - dx * half)
            close()
        }
        drawPath(arrow, tint)
    }
}

// Előzmény ikon (óra körbefutó nyíllal), kézzel rajzolva, így nem kell hozzá külön ikoncsomag
@Composable
fun HistoryIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val lineW = w * 0.09f
        val c = Offset(w * 0.55f, w * 0.5f)
        val r = w * 0.34f
        // Kör, a bal oldalán nyitva
        drawArc(
            color = tint,
            startAngle = 200f,
            sweepAngle = 320f,
            useCenter = false,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(r * 2, r * 2),
            style = Stroke(width = lineW, cap = StrokeCap.Round)
        )
        // Mutatók
        drawLine(tint, c, Offset(c.x, c.y - r * 0.55f), strokeWidth = lineW, cap = StrokeCap.Round)
        drawLine(tint, c, Offset(c.x + r * 0.4f, c.y + r * 0.28f), strokeWidth = lineW, cap = StrokeCap.Round)
        // Nyílhegy a kör bal felső végén, a nyitott rész felé mutat
        val a = Math.toRadians(200.0)
        val px = c.x + r * cos(a).toFloat()
        val py = c.y + r * sin(a).toFloat()
        val dx = sin(a).toFloat()
        val dy = -cos(a).toFloat()
        val head = w * 0.2f
        val half = w * 0.13f
        val arrow = Path().apply {
            moveTo(px + dx * head, py + dy * head)
            lineTo(px - dy * half, py + dx * half)
            lineTo(px + dy * half, py - dx * half)
            close()
        }
        drawPath(arrow, tint)
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        color = MutedColor,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp
    )
}

@Composable
fun Choice(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        color = if (selected) Bg else TextColor,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Accent else CardColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    )
}

@Composable
fun ColorPicker(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ItemColors.forEachIndexed { c, color ->
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (c == selected) Modifier.border(3.dp, TextColor, CircleShape)
                        else Modifier
                    )
                    .clickable { onSelect(c) }
            )
        }
    }
}

@Composable
fun TextColorPicker(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextColors.forEachIndexed { idx, color ->
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (idx == selected) 3.dp else 1.dp,
                        color = if (idx == selected) TextColor else Color(0xFF4A4E50),
                        shape = CircleShape
                    )
                    .clickable { onSelect(idx) }
            )
        }
    }
}

// Három vonalas menü ikon, kézzel rajzolva
@Composable
fun MenuIcon(tint: Color, modifier: Modifier = Modifier, iconSize: Dp = 28.dp) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val lineW = w * 0.1f
        listOf(0.28f, 0.5f, 0.72f).forEach { y ->
            drawLine(
                color = tint,
                start = Offset(w * 0.15f, w * y),
                end = Offset(w * 0.85f, w * y),
                strokeWidth = lineW,
                cap = StrokeCap.Round
            )
        }
    }
}

// A kerék képernyő háttérszínének választója (a szín mellett halvány keret, hogy a sötétek is látszódjanak)
@Composable
fun BackgroundColorPicker(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        BackgroundColors.forEachIndexed { c, color ->
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (c == selected) 3.dp else 1.dp,
                        color = if (c == selected) TextColor else MutedColor.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(c) }
            )
        }
    }
}
