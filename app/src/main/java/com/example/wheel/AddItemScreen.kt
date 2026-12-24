package com.example.wheel

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Elem hozzáadása: kép (opcionális), szöveg (opcionális), a szöveg helye a képen, szín, szövegszín
@Composable
fun AddItemScreen(
    defaultColor: Int,
    initial: Item? = null,
    onBack: () -> Unit,
    onAdd: (Item) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf(initial?.text ?: "") }
    var color by remember { mutableIntStateOf(initial?.color ?: defaultColor) }
    var textColor by remember { mutableIntStateOf(initial?.textColor ?: 0) }
    var image by remember { mutableStateOf(initial?.image) }
    var pos by remember { mutableIntStateOf(initial?.textPos ?: 1) }
    val bmp = rememberBitmap(image)
    val hasImage = image != null
    val canAdd = text.isNotBlank() || hasImage
    val previewItem = Item(text, color, image, pos, textColor)
    val previewTextColor = resolveItemTextColor(previewItem, hasImage)

    // Rendszer fotóválasztó, engedély nem kell
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch { image = withContext(Dispatchers.IO) { saveImage(context, uri) } }
        }
    }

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
                text = if (initial == null) "Add item" else "Edit item",
                color = TextColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))

            // Előnézet
            val textAlignment = when (pos) {
                0 -> Alignment.TopCenter
                2 -> Alignment.BottomCenter
                else -> Alignment.Center
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(170.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(ItemColors[color % ItemColors.size]),
                contentAlignment = Alignment.Center
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (text.isNotBlank()) {
                        Text(
                            text = text,
                            color = previewTextColor,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(shadow = Shadow(Color.Black, Offset.Zero, 8f)),
                            modifier = Modifier.align(textAlignment).padding(10.dp)
                        )
                    }
                } else {
                    Text(
                        text = text.ifBlank { "Preview" },
                        color = previewTextColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel("IMAGE (OPTIONAL)")
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) {
                    Text(
                        if (image == null) "Choose image" else "Change image",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (image != null) {
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { image = null }) { Text("Remove") }
                }
            }

            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(if (image == null) "Text" else "Text (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (image != null) {
                Spacer(Modifier.height(20.dp))
                SectionLabel("TEXT POSITION")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Choice("Top", selected = pos == 0, onClick = { pos = 0 })
                    Choice("Center", selected = pos == 1, onClick = { pos = 1 })
                    Choice("Bottom", selected = pos == 2, onClick = { pos = 2 })
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel("TEXT COLOR")
            Spacer(Modifier.height(10.dp))
            TextColorPicker(selected = textColor, onSelect = { textColor = it })

            Spacer(Modifier.height(20.dp))
            SectionLabel("COLOR")
            Spacer(Modifier.height(10.dp))
            ColorPicker(selected = color, onSelect = { color = it })
            Spacer(Modifier.height(20.dp))
        }

        Button(
            onClick = { onAdd(Item(text.trim(), color, image, pos, textColor)) },
            enabled = canAdd,
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Text(
                if (initial == null) "ADD" else "SAVE",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}