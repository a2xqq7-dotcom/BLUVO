package com.bluvo.vault.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import com.bluvo.vault.AppConfig
import com.bluvo.vault.R
import com.bluvo.vault.ui.components.AnimatedAmethystBackground
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.5f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(900),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(2200)
        onFinished()
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedAmethystBackground()

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.mipmap.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(180.dp).scale(scale).alpha(alpha)
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "BLUVO",
                color = Color(0xFFF3E4FB),
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 10.sp,
                modifier = Modifier.alpha(alpha)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "خزنة الصور والفيديو",
                color = Color(0xFFD9AEF1).copy(alpha = 0.85f),
                fontSize = 15.sp,
                modifier = Modifier.alpha(alpha)
            )
        }

        Text(
            text = AppConfig.COPYRIGHT,
            color = Color(0xFFD9AEF1).copy(alpha = 0.5f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
        )
    }
}
