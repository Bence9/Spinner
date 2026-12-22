package com.example.wheel

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WheelsScreen(
    wheels: List<Wheel>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onImport: (Uri) -> Unit
) {
    var toDelete by remember { mutableStateOf<Int?>(null) }

    // Fájlválasztó az importhoz
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImport(uri) }

    Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextColor)
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { importLauncher.launch(arrayOf("*/*")) },
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text("Import", fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = "My wheels",
                color = TextColor,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = "${wheels.size} wheels", color = MutedColor, fontSize = 15.sp)
            Spacer(Modifier.height(20.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 110.dp)
            ) {
                itemsIndexed(wheels) { i, wheel ->
                    WheelCard(wheel, onClick = { onOpen(i) }, onDelete = { toDelete = i })
                }
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            shape = CircleShape,
            containerColor = Accent,
            contentColor = Bg,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "New wheel")
        }
    }

    toDelete?.let { idx ->
        if (idx in wheels.indices) {
            AlertDialog(
                onDismissRequest = { toDelete = null },
                containerColor = CardColor,
                titleContentColor = TextColor,
                textContentColor = MutedColor,
                title = { Text("Delete wheel?") },
                text = { Text("\"${wheels[idx].name}\" will be deleted permanently.") },
                confirmButton = {
                    TextButton(onClick = { onDelete(idx); toDelete = null }) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { toDelete = null }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun WheelCard(wheel: Wheel, onClick: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardColor)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WheelPreview(
            items = wheel.items,
            modifier = Modifier.size(64.dp),
            mini = true,
            mystery = wheel.mystery
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = wheel.name,
                    color = TextColor,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                if (wheel.preset) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Preset",
                        color = Bg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Accent)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "${wheel.items.size} items · ${wheel.spinSeconds} s" +
                        if (wheel.mystery) " · Mystery" else "",
                color = MutedColor,
                fontSize = 14.sp
            )
        }
        if (!wheel.preset) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete wheel", tint = MutedColor)
            }
        }
    }
}
