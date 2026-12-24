package com.example.wheel

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.withClip
import androidx.core.graphics.withRotation
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Kerék rajzolása. rotation: elforgatás fokban (a pörgetéshez),
// mini = true: kicsi változat a listához, felirat és mutató nélkül,
// mystery = true: fekete szeletek ? felirattal,
// hub = false: nincs rajzolt középpont (oda kerül a play gomb),
// springPointer = true: a mutató meglódul, amikor egy szeletelválasztó vonal elhalad alatta,
// edgeMargin: a kerék és a rajzterület széle közti hely (kisebb = nagyobb kerék)
@Composable
fun WheelPreview(
    items: List<Item>,
    modifier: Modifier = Modifier,
    mini: Boolean = false,
    rotation: Float = 0f,
    mystery: Boolean = false,
    hub: Boolean = true,
    springPointer: Boolean = false,
    edgeMargin: Dp = 16.dp
) {
    val context = LocalContext.current
    // A kerék képeinek betöltése a háttérben
    val bitmaps by produceState(emptyMap(), items, mystery) {
        value = if (mystery) emptyMap() else withContext(Dispatchers.IO) {
            items.mapNotNull { it.image }.distinct()
                .mapNotNull { f -> loadBitmap(context, f)?.let { f to it } }
                .toMap()
        }
    }

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2 - (if (mini) 2.dp else edgeMargin).toPx()
        val n = items.size
        val sweep = 360f / n
        // A szeletek közti vonal (mystery módban kicsit világosabb); sok elemnél vékonyabb
        val separator = if (mystery) Color(0xFF2C2C2C) else Bg
        val lineWidth = (if (mini) 1.5.dp else 3.dp).toPx() * (if (n > 30) 0.4f else 1f)
        // Egy szelet szélessége a kerék közepe táján
        val arcHeight = 2f * PI.toFloat() * radius * 0.55f / n
        // A szelet fél nyílásszöge
        val halfRad = Math.toRadians((minOf(sweep, 180f) / 2f).toDouble())

        val paint = Paint().apply {
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
        val imagePaint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
        }
        // A képre írt szöveg: körvonallal az olvashatóságért
        val overlayFill = Paint().apply {
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
        val overlayStroke = Paint().apply {
            color = android.graphics.Color.BLACK
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
        }
        val canvas = drawContext.canvas.nativeCanvas

        items.forEachIndexed { i, item ->
            val start = -90f + i * sweep + rotation
            val mid = start + sweep / 2
            drawArc(
                color = if (mystery) Color.Black else ItemColors[item.color % ItemColors.size],
                startAngle = start,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )

            // Kép: a szelet formájára vágva, a teljes szeletet kitölti
            val bmp = item.image?.let { bitmaps[it] }
            if (bmp != null) {
                val sector = android.graphics.Path().apply {
                    moveTo(center.x, center.y)
                    arcTo(
                        RectF(center.x - radius, center.y - radius, center.x + radius, center.y + radius),
                        start, sweep
                    )
                    close()
                }
                val halfW = (radius * sin(halfRad)).toFloat()
                val dstAspect = (halfW * 2f) / radius
                val srcAspect = bmp.width.toFloat() / bmp.height
                val src = if (srcAspect > dstAspect) {
                    val w = (bmp.height * dstAspect).toInt().coerceAtLeast(1)
                    Rect((bmp.width - w) / 2, 0, (bmp.width + w) / 2, bmp.height)
                } else {
                    val h = (bmp.width / dstAspect).toInt().coerceAtLeast(1)
                    Rect(0, (bmp.height - h) / 2, bmp.width, (bmp.height + h) / 2)
                }
                val dst = RectF(center.x - halfW, center.y - radius, center.x + halfW, center.y)
                // A szelet formájára vágva; a kép teteje a kerék széle felé néz
                canvas.withClip(sector) {
                    withRotation(mid + 90f, center.x, center.y) {
                        drawBitmap(bmp, src, dst, imagePaint)
                    }
                }
            }

            drawArc(
                color = separator,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = lineWidth)
            )

            if (!mini) {
                if (bmp != null) {
                    // A képre írt szöveg a kiválasztott helyen (fent / középen / lent)
                    if (item.text.isNotBlank()) {
                        val d = when (item.textPos) {
                            0 -> radius * 0.88f
                            2 -> radius * 0.4f
                            else -> radius * 0.64f
                        }
                        val tanHalf = tan(minOf(halfRad, Math.toRadians(80.0))).toFloat()
                        val avail = minOf(2f * d * tanHalf * 0.85f, radius * 1.4f)
                        var ts = minOf(16.sp.toPx(), radius * 0.13f)
                        overlayFill.textSize = ts
                        val w = overlayFill.measureText(item.text)
                        if (w > avail) ts = ts * avail / w
                        if (ts >= 5.dp.toPx()) {
                            val resolved = resolveItemTextColor(item, hasImage = true)
                            val isDarkText = resolved == Color(0xFF000000) || resolved == Bg
                            overlayFill.color = resolved.toArgb()
                            overlayStroke.color = if (isDarkText) android.graphics.Color.WHITE else android.graphics.Color.BLACK
                            overlayFill.textSize = ts
                            overlayStroke.textSize = ts
                            overlayStroke.strokeWidth = ts * 0.2f
                            val y = center.y - d + ts / 3
                            canvas.withRotation(mid + 90f, center.x, center.y) {
                                drawText(item.text, center.x, y, overlayStroke)
                                drawText(item.text, center.x, y, overlayFill)
                            }
                        }
                    }
                } else {
                    // Felirat: a szelet és a rendelkezésre álló hely méretéhez igazítva
                    val label = if (mystery) "?" else item.text
                    paint.color = if (mystery) android.graphics.Color.WHITE
                    else resolveItemTextColor(item, hasImage = false).toArgb()
                    paint.textSize = (if (mystery) 24.sp else 17.sp).toPx()
                    if (paint.textSize > arcHeight * 0.8f) paint.textSize = arcHeight * 0.8f
                    if (!mystery && label.isNotEmpty()) {
                        val w = paint.measureText(label)
                        val maxW = radius * 0.62f
                        if (w > maxW) paint.textSize = paint.textSize * maxW / w
                    }
                    if (label.isNotEmpty() && paint.textSize >= 6.dp.toPx()) {
                        canvas.withRotation(mid, center.x, center.y) {
                            drawText(label, center.x + radius * 0.64f, center.y + paint.textSize / 3, paint)
                        }
                    }
                }
            }
        }

        if (!mini) {
            if (hub) {
                // Középpont
                drawCircle(Bg, radius = radius * 0.13f, center = center)
                drawCircle(TextColor, radius = radius * 0.13f, center = center, style = Stroke(3.dp.toPx()))
            }

            // Mutató felül (nem forog)
            val pointer = Path().apply {
                moveTo(center.x - 15.dp.toPx(), 0f)
                lineTo(center.x + 15.dp.toPx(), 0f)
                lineTo(center.x, 34.dp.toPx())
                close()
            }
            // Forgás közben a mutatót meglöki a pont, ami elhalad alatta, majd visszarugózik
            var tilt = 0f
            if (springPointer && n <= 40) {
                val o = ((rotation % sweep) + sweep) % sweep
                val d = sweep - o // az érkező pont távolsága a mutatótól
                val window = minOf(sweep * 0.6f, 12f)
                if (d < window) tilt = -28f * (1f - d / window)
            }
            rotate(degrees = tilt, pivot = Offset(center.x, 2.dp.toPx())) {
                drawPath(pointer, Accent)
                // Fekete körvonal, hogy a mutató minden színű szeleten kitűnjön
                drawPath(
                    path = pointer,
                    color = Color.Black,
                    style = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Round)
                )
            }
        }
    }
}