package com.bluvo.vault.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.bluvo.vault.MainViewModel
import com.bluvo.vault.Screen
import com.bluvo.vault.ui.components.AnimatedAmethystBackground
import com.bluvo.vault.ui.components.GlassCard
import com.bluvo.vault.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ViewerScreen(vm: MainViewModel) {
    val item by vm.selected.collectAsState()
    val current = item ?: return
    var bmp by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(current.id) {
        loading = true
        bmp = withContext(Dispatchers.IO) {
            try {
                val f = vm.repo.createTempDecrypted(current)
                BitmapFactory.decodeFile(f.absolutePath)
            } catch (e: Exception) { null }
        }
        loading = false
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedAmethystBackground()

        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.select(null); vm.go(Screen.HOME) }) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = Amethyst7)
                }
                Text(current.name, color = Amethyst7, maxLines = 1)
            }

            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (loading) CircularProgressIndicator(color = Amethyst5)
                else if (bmp != null) Image(
                    bitmap = bmp!!.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                else Text("لا يمكن عرض الملف", color = Amethyst6)
            }

            GlassCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(
                        onClick = { vm.restore(current); vm.select(null); vm.go(Screen.HOME) },
                        colors = ButtonDefaults.buttonColors(containerColor = Amethyst4)
                    ) {
                        Icon(Icons.Rounded.Restore, null, tint = Amethyst7)
                        Spacer(Modifier.width(6.dp))
                        Text("استرجاع", color = Amethyst7)
                    }
                    OutlinedButton(
                        onClick = { vm.delete(current); vm.select(null); vm.go(Screen.HOME) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF6B6B))
                    ) {
                        Icon(Icons.Rounded.Delete, null)
                        Spacer(Modifier.width(6.dp))
                        Text("حذف")
                    }
                }
            }
        }
    }
}
