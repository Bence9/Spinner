package com.example.wheel

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Kerék létrehozása / szerkesztése (az elemek hozzáadása külön oldalon történik)
@Composable
fun NewWheelScreen(
    title: String,
    initial: Wheel?,
    onBack: () -> Unit,
    onSave: (Wheel) -> Unit,
    onExport: ((Uri) -> Unit)? = null
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var spin by remember { mutableIntStateOf(initial?.spinSeconds ?: 4) }
    var mystery by remember { mutableStateOf(initial?.mystery ?: false) }
    val items = remember {
        mutableStateListOf<Item>().apply { initial?.let { addAll(it.items) } }
    }
    var adding by remember { mutableStateOf(false) }
    var editIndex by remember { mutableIntStateOf(-1) }
    val listState = rememberLazyListState()

    // Fájlmentő az exporthoz
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> if (uri != null) onExport?.invoke(uri) }

    if (adding) {
        // A Vissza gomb az "Add item" oldalról ide, az űrlapra lép vissza
        BackHandler { adding = false }
        AddItemScreen(
            defaultColor = items.size % ItemColors.size,
            initial = items.getOrNull(editIndex),
            onBack = { adding = false },
            onAdd = {
                if (editIndex in items.indices) items[editIndex] = it else items.add(it)
                adding = false
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextColor)
                }
                Text(
                    text = title,
                    color = TextColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            LazyColumn(modifier = Modifier.weight(1f), state = listState) {
                item {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("SPIN TIME")
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(1, 2, 4).forEach { s ->
                            Choice("$s s", selected = spin == s, onClick = { spin = s })
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { mystery = !mystery },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = mystery, onCheckedChange = { mystery = it })
                        Column {
                            Text("Mystery mode", color = TextColor, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Slices turn black and show ?. The winner is revealed after the spin.",
                                color = MutedColor,
                                fontSize = 13.sp
                            )
                        }
                    }
                    if (onExport != null && initial != null) {
                        Spacer(Modifier.height(24.dp))
                        SectionLabel("EXPORT")
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val safe = initial.name.replace(Regex("[^A-Za-z0-9_-]"), "_")
                                exportLauncher.launch("wheel-$safe.zip")
                            },
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text("Export wheel", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Saves the last saved version of this wheel, with its images, to a .zip file.",
                            color = MutedColor,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("ITEMS (${items.size})")
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { editIndex = -1; adding = true },
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add item", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(16.dp))
                }
                itemsIndexed(items) { i, entry ->
                    val thumb = rememberBitmap(entry.image)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardColor)
                            .clickable { editIndex = i; adding = true }
                            .padding(start = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Koppintásra a következő színre vált
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ItemColors[entry.color % ItemColors.size])
                                .clickable {
                                    items[i] = entry.copy(color = (entry.color + 1) % ItemColors.size)
                                }
                        )
                        Spacer(Modifier.width(12.dp))
                        if (thumb != null) {
                            Image(
                                bitmap = thumb.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Text(
                            text = entry.text.ifBlank { "Image" },
                            color = if (entry.text.isBlank()) MutedColor else TextColor,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { items.removeAt(i) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove item", tint = MutedColor)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onSave(Wheel(name.trim(), items.toList(), initial?.preset ?: false, spin, mystery))
                },
                enabled = name.isNotBlank() && items.size >= 2,
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier.fillMaxWidth().height(64.dp)
            ) {
                Text("SAVE WHEEL", fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}
