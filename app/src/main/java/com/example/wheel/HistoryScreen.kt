package com.example.wheel

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// A kerék pörgetéseinek előzménye, sorszámozva 1-től (a legrégebbi felül, a legfrissebb alul).
// A title átírásával az x10 eredménylistához is használjuk.
@Composable
fun HistoryScreen(
    wheelName: String,
    history: List<Item>,
    onBack: () -> Unit,
    title: String = "History"
) {
    val listState = rememberLazyListState()
    // A legfrissebb eredményhez (a lista aljára) görget
    LaunchedEffect(history.size) {
        if (history.isNotEmpty()) listState.scrollToItem(history.size - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            // Elnyeli az érintést, hogy ne érje el a mögötte lévő kereket
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
            .systemBarsPadding()
            .padding(horizontal = 20.dp)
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
        Text(
            text = "$wheelName · ${history.size} spin(s)",
            color = MutedColor,
            fontSize = 15.sp,
            modifier = Modifier.padding(start = 12.dp, bottom = 16.dp)
        )
        if (history.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No spins yet.\nThe results show up here until you leave this wheel.",
                    color = MutedColor,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // A sorok magassága úgy van méretezve, hogy pontosan 10 férjen ki a képernyőre
                // (a 10-es szám átírásával állítható, hány sor látszódjon egyszerre)
                val rowHeight = maxHeight / 10
                LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(history) { index, entry ->
                        HistoryRow(number = index + 1, item = entry, rowHeight = rowHeight)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRow(number: Int, item: Item, rowHeight: Dp) {
    val thumb = rememberBitmap(item.image)
    // A betűméret és a kép a sor magasságához igazodik
    val textSize = (rowHeight.value * 0.38f).coerceIn(14f, 30f).sp
    // Átlátszó sor (nincs kártya), a háttérre kerül
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$number.",
            color = TextColor,
            fontSize = textSize,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.widthIn(min = rowHeight * 0.8f)
        )
        Spacer(Modifier.width(8.dp))
        if (thumb != null) {
            Image(
                bitmap = thumb.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(rowHeight * 0.78f).clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
        }
        // Képes elemnél nincs felirat, csak a kép látszik
        if (item.text.isNotBlank()) {
            Text(
                text = item.text,
                color = TextColor,
                fontSize = textSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}