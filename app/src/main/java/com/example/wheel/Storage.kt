package com.example.wheel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.edit
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.random.Random
import org.json.JSONArray
import org.json.JSONObject

private const val PREFS_NAME = "wheel_prefs"

private const val PREFS_KEY = "wheels"

fun wheelsToJson(wheels: List<Wheel>): JSONArray {
    val array = JSONArray()
    wheels.forEach { w ->
        val items = JSONArray()
        w.items.forEach {
            val o = JSONObject()
                .put("text", it.text)
                .put("color", it.color)
                .put("pos", it.textPos)
                .put("textColor", it.textColor)
            if (it.image != null) o.put("image", it.image)
            items.put(o)
        }
        array.put(
            JSONObject()
                .put("name", w.name)
                .put("preset", w.preset)
                .put("spin", w.spinSeconds)
                .put("mystery", w.mystery)
                .put("bg", w.bgColor)
                .put("items", items)
        )
    }
    return array
}

// Hibás adatnál kivételt dob
fun parseWheels(json: String): List<Wheel> {
    val array = JSONArray(json)
    return List(array.length()) { i ->
        val o = array.getJSONObject(i)
        val arr = o.getJSONArray("items")
        Wheel(
            name = o.getString("name"),
            // A régi mentések is betölthetők
            items = List(arr.length()) { j ->
                val v = arr.get(j)
                if (v is JSONObject) Item(
                    v.getString("text"),
                    v.optInt("color", 0),
                    if (v.has("image")) v.getString("image") else null,
                    v.optInt("pos", 1),
                    v.optInt("textColor", 0)
                )
                else Item(v.toString(), j % ItemColors.size)
            },
            preset = o.optBoolean("preset", false),
            spinSeconds = o.optInt("spin", 4),
            mystery = o.optBoolean("mystery", false),
            bgColor = o.optInt("bg", 0)
        )
    }
}

fun saveWheels(context: Context, wheels: List<Wheel>) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit { putString(PREFS_KEY, wheelsToJson(wheels).toString()) }
}

// A régi mentésekben a Yes / No kerék "Yes" eleme lime volt, mostantól kék
private fun migrateWheel(w: Wheel): Wheel {
    val first = w.items.firstOrNull()
    if (w.preset && first != null && first.text == "Yes" && first.color == 0) {
        return w.copy(items = listOf(first.copy(color = 1)) + w.items.drop(1))
    }
    return w
}

fun loadWheels(context: Context): List<Wheel> {
    val json = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(PREFS_KEY, null) ?: return defaultWheels()
    return try {
        parseWheels(json).map { migrateWheel(it) }
    } catch (e: Exception) {
        Log.w("Wheel", "Could not load wheels", e)
        defaultWheels()
    }
}

// Egy kerék exportálása .zip fájlba (wheels.json + images/ mappa)
fun exportWheel(context: Context, wheel: Wheel, uri: Uri): Boolean {
    return try {
        val out = context.contentResolver.openOutputStream(uri) ?: return false
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("wheels.json"))
            zip.write(wheelsToJson(listOf(wheel)).toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            wheel.items.mapNotNull { it.image }.distinct().forEach { name ->
                val f = File(imageDir(context), name)
                if (f.exists()) {
                    zip.putNextEntry(ZipEntry("images/$name"))
                    f.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
        true
    } catch (e: Exception) {
        Log.w("Wheel", "Could not export wheel", e)
        false
    }
}

// Kerekek importálása .zip fájlból. A képek új néven kerülnek az app tárhelyére,
// így nem írhatnak felül meglévő fájlt. Hiba esetén null.
fun importWheels(context: Context, uri: Uri): List<Wheel>? {
    return try {
        var json: String? = null
        val images = mutableMapOf<String, String>()
        val input = context.contentResolver.openInputStream(uri) ?: return null
        ZipInputStream(input).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val n = entry.name
                if (n == "wheels.json") {
                    json = zip.readBytes().toString(Charsets.UTF_8)
                } else if (n.startsWith("images/") && !entry.isDirectory) {
                    val old = n.removePrefix("images/")
                    val ext = if (old.endsWith(".png")) "png" else "jpg"
                    val newName = "img_${System.currentTimeMillis()}_${Random.nextInt(1000000)}.$ext"
                    File(imageDir(context), newName).outputStream().use { zip.copyTo(it) }
                    images[old] = newName
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        val text = json ?: return null
        parseWheels(text).map { w ->
            w.copy(
                preset = false,
                items = w.items.map { it.copy(image = it.image?.let { img -> images[img] }) }
            )
        }
    } catch (e: Exception) {
        Log.w("Wheel", "Could not import wheels", e)
        null
    }
}

// ---------- Képek ----------