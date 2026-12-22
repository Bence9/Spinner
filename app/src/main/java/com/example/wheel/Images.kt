package com.example.wheel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val imageCache = ConcurrentHashMap<String, Bitmap>()

fun imageDir(context: Context) = File(context.filesDir, "images").apply { mkdirs() }

// A kiválasztott képet lekicsinyítve az app saját tárhelyére másolja, a fájlnevet adja vissza
fun saveImage(context: Context, uri: Uri): String? {
    return try {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= 1280 && bounds.outHeight / (sample * 2) >= 1280) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        var bmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return null

        // Fényképek elforgatása a beépített tájolás szerint
        val orientation = resolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees != 0f) {
            bmp = Bitmap.createBitmap(
                bmp, 0, 0, bmp.width, bmp.height,
                Matrix().apply { postRotate(degrees) }, true
            )
        }

        // Legfeljebb 1280 px a hosszabb oldal
        val scale = 1280f / maxOf(bmp.width, bmp.height)
        if (scale < 1f) {
            bmp = bmp.scale(
                (bmp.width * scale).toInt().coerceAtLeast(1),
                (bmp.height * scale).toInt().coerceAtLeast(1)
            )
        }

        // Átlátszó képek PNG-ben, a többi JPEG-ben (kisebb fájl)
        val png = bmp.hasAlpha()
        val name = "img_${System.currentTimeMillis()}_${Random.nextInt(100000)}." +
                if (png) "png" else "jpg"
        File(imageDir(context), name).outputStream().use {
            if (png) bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            else bmp.compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
        name
    } catch (e: Exception) {
        Log.w("Wheel", "Could not save image", e)
        null
    }
}

fun loadBitmap(context: Context, file: String, maxSide: Int = 384): Bitmap? {
    val key = "$file@$maxSide"
    imageCache[key]?.let { return it }
    val path = File(imageDir(context), file).path
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxSide && bounds.outHeight / (sample * 2) >= maxSide) sample *= 2
    val bmp = BitmapFactory.decodeFile(
        path, BitmapFactory.Options().apply { inSampleSize = sample }
    ) ?: return null
    if (maxSide <= 512) imageCache[key] = bmp
    return bmp
}

// Induláskor törli azokat a képeket, amelyekre már egy kerék sem hivatkozik
fun cleanupImages(context: Context, wheels: List<Wheel>) {
    val used = wheels.flatMap { w -> w.items.mapNotNull { it.image } }.toSet()
    imageDir(context).listFiles()?.forEach { if (it.name !in used) it.delete() }
}

@Composable
fun rememberBitmap(file: String?, maxSide: Int = 384): Bitmap? {
    val context = LocalContext.current
    val state = produceState<Bitmap?>(null, file) {
        value = if (file == null) null
        else withContext(Dispatchers.IO) { loadBitmap(context, file, maxSide) }
    }
    return state.value
}
