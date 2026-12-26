package com.example.wheel

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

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
    var bgColor by remember { mutableIntStateOf(initial?.bgColor ?: 0) }
    val items = remember {
        mutableStateListOf<Item>().apply { initial?.let { addAll(it.items) } }
    }
    // Egyedi azonosító minden elemhez (az ids az items-szel párhuzamos lista):
    // ezek teszik lehetővé a húzással történő átrendezést
    val idCounter = remember { mutableLongStateOf(items.size.toLong()) }
    val ids = remember { mutableStateListOf<Long>().apply { repeat(items.size) { add(it.toLong()) } } }
    var draggedId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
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
                if (editIndex in items.indices) {
                    items[editIndex] = it
                } else {
                    // Az új elem a lista elejére kerül
                    items.add(0, it)
                    ids.add(0, idCounter.longValue++)
                }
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
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("BACKGROUND")
                    Spacer(Modifier.height(10.dp))
                    BackgroundColorPicker(selected = bgColor, onSelect = { bgColor = it })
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
                    Button(
                        onClick = { editIndex = -1; adding = true },
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add item", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(16.dp))
                }
                itemsIndexed(items, key = { index, _ -> ids.getOrNull(index) ?: index.toLong() }) { i, entry ->
                    val thumb = rememberBitmap(entry.image)
                    val myId = ids.getOrNull(i) ?: -1L
                    val dragged = draggedId == myId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (dragged) 1f else 0f)
                            .graphicsLayer { translationY = if (dragged) dragOffset else 0f }
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardColor)
                            .clickable { editIndex = i; adding = true }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Húzófogantyú: nyomva tartva és húzva átrendezhető az elem
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .pointerInput(myId) {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggedId = myId
                                            dragOffset = 0f
                                        },
                                        onDragEnd = {
                                            draggedId = null
                                            dragOffset = 0f
                                        },
                                        onDragCancel = {
                                            draggedId = null
                                            dragOffset = 0f
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            dragOffset += amount.y
                                            val from = ids.indexOf(myId)
                                            val infos = listState.layoutInfo.visibleItemsInfo
                                            val cur = infos.firstOrNull { it.key == myId }
                                            // Csak akkor cserélünk, ha a megjelenített sorrend már friss
                                            // (a fejléc a 0. elem, ezért az i. elem indexe i + 1)
                                            if (from >= 0 && cur != null && cur.index == from + 1) {
                                                val center = cur.offset + cur.size / 2f + dragOffset
                                                val target = infos.firstOrNull {
                                                    it.key is Long && it.key != myId &&
                                                            center >= it.offset && center <= it.offset + it.size
                                                }
                                                if (target != null) {
                                                    val to = ids.indexOf(target.key as Long)
                                                    if (to >= 0) {
                                                        items.add(to, items.removeAt(from))
                                                        ids.add(to, ids.removeAt(from))
                                                        val newOffset = if (to < from) target.offset
                                                        else target.offset + target.size - cur.size
                                                        // Az ujj alatt maradjon az elem
                                                        dragOffset += (cur.offset - newOffset)
                                                    }
                                                }
                                            }
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            MenuIcon(tint = MutedColor, iconSize = 26.dp)
                        }
                        // Koppintásra a következő színre vált
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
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
                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Text(
                            text = entry.text,
                            color = TextColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            items.removeAt(i)
                            ids.removeAt(i)
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove item", tint = MutedColor)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onSave(Wheel(name.trim(), items.toList(), initial?.preset ?: false, spin, mystery, bgColor))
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