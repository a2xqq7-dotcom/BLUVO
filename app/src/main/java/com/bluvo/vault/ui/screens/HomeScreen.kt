package com.bluvo.vault.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluvo.vault.MainViewModel
import com.bluvo.vault.VaultItem
import com.bluvo.vault.ui.components.AnimatedAmethystBackground
import com.bluvo.vault.ui.theme.*

@Composable
fun HomeScreen(vm: MainViewModel, onSettings: () -> Unit) {
    val items by vm.items.collectAsState()
    val loading by vm.loading.collectAsState()

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        uris.forEach { vm.import(it) }
    }

    LaunchedEffect(Unit) { vm.refresh() }

    Box(Modifier.fillMaxSize()) {
        AnimatedAmethystBackground()

        Column(Modifier.fillMaxSize()) {
            // شريط علوي
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BLUVO",
                    color = Amethyst7,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (items.isEmpty() && !loading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("الخزنة فارغة", color = Amethyst6, fontSize = 20.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("اضغط + لإضافة صور أو فيديوهات", color = Amethyst5.copy(alpha = 0.7f), fontSize = 14.sp)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        items(items, key = { it.id }) { item ->
                            VaultThumb(item, onClick = { vm.select(item) })
                        }
                    }
                }
            }
        }

        // شريط التنقل الزجاجي السفلي
        GlassBottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            onHome = { vm.refresh() },
            onAdd = { picker.launch(arrayOf("image/*", "video/*")) },
            onSettings = onSettings
        )

        if (loading) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = Amethyst5) }
        }
    }
}

@Composable
private fun GlassBottomBar(
    modifier: Modifier = Modifier,
    onHome: () -> Unit,
    onAdd: () -> Unit,
    onSettings: () -> Unit
) {
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Amethyst2.copy(alpha = 0.65f),
                        Amethyst1.copy(alpha = 0.85f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Amethyst6.copy(alpha = 0.55f),
                        Amethyst5.copy(alpha = 0.15f)
                    )
                ),
                shape = shape
            )
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BarIcon(Icons.Rounded.Home, "الرئيسية", onClick = onHome)

            // زر الإضافة البارز
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(listOf(Amethyst4, Amethyst3))
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(Amethyst6, Amethyst5)),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { onAdd() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, null, tint = Amethyst7, modifier = Modifier.size(28.dp))
            }

            BarIcon(Icons.Rounded.Settings, "الإعدادات", onClick = onSettings)
        }
    }
}

@Composable
private fun BarIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Icon(icon, label, tint = Amethyst6, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = Amethyst6.copy(alpha = 0.85f), fontSize = 11.sp)
    }
}

@Composable
private fun VaultThumb(item: VaultItem, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    val color = if (item.type == "video") Amethyst4 else Amethyst3
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        color.copy(alpha = 0.8f),
                        Amethyst2.copy(alpha = 0.8f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(Amethyst6.copy(alpha = 0.5f), Color.Transparent)),
                shape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (item.type == "video") "▶" else "🖼",
            fontSize = 28.sp,
            color = Amethyst7.copy(alpha = 0.85f)
        )
        Text(
            text = item.name.take(12),
            fontSize = 10.sp,
            color = Amethyst7.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(4.dp),
            maxLines = 1
        )
    }
}
