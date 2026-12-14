package com.bluvo.vault.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// الألوان السبعة (أميست)
private val C1 = Color(0xFF250A33)
private val C2 = Color(0xFF451460)
private val C3 = Color(0xFF6C2296)
private val C4 = Color(0xFF9838CE)
private val C5 = Color(0xFFBB74E2)
private val C6 = Color(0xFFD9AEF1)
private val C7 = Color(0xFFF3E4FB)

@Composable
fun AnimatedAmethystBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "bg")
    val t1 by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(18000, easing = LinearEasing)), label = "t1")
    val t2 by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(24000, easing = LinearEasing)), label = "t2")
    val t3 by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(30000, easing = LinearEasing)), label = "t3")

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // الخلفية الأساسية: تدرج عمودي بين اللونين 1 و 2
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(C1, C2, C1)
            )
        )

        // هالة اللون 3 (بنفسجي داكن) — تتحرك قطرياً
        val c3x = w * (0.2f + 0.6f * kotlin.math.sin(t1 * Math.PI * 2).toFloat().let { (it + 1f) / 2f })
        val c3y = h * (0.25f + 0.3f * t1)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(C3.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(c3x, c3y),
                radius = w * 0.7f
            ),
            radius = w * 0.7f,
            center = Offset(c3x, c3y)
        )

        // هالة اللون 4 (بنفسجي) — تتحرك عكسياً
        val c4x = w * (0.7f - 0.4f * t2)
        val c4y = h * (0.55f + 0.15f * kotlin.math.cos(t2 * Math.PI * 2).toFloat())
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(C4.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(c4x, c4y),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(c4x, c4y)
        )

        // هالة اللون 5 (بنفسجي فاتح) — تتحرك علوياً
        val c5x = w * (0.3f + 0.4f * t3)
        val c5y = h * (0.85f - 0.3f * t3)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(C5.copy(alpha = 0.40f), Color.Transparent),
                center = Offset(c5x, c5y),
                radius = w * 0.5f
            ),
            radius = w * 0.5f,
            center = Offset(c5x, c5y)
        )

        // هالة اللون 6 (لافندر) — صغيرة ومتحركة
        val c6x = w * (0.5f + 0.35f * kotlin.math.sin(t1 * Math.PI * 4).toFloat())
        val c6y = h * (0.15f + 0.2f * t2)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(C6.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(c6x, c6y),
                radius = w * 0.35f
            ),
            radius = w * 0.35f,
            center = Offset(c6x, c6y)
        )

        // هالة اللون 7 (فاتح جداً) — لمسة صغيرة جداً
        val c7x = w * (0.85f - 0.1f * t3)
        val c7y = h * (0.4f + 0.2f * t1)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(C7.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(c7x, c7y),
                radius = w * 0.25f
            ),
            radius = w * 0.25f,
            center = Offset(c7x, c7y)
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    tintTop: Color = C6,
    tintBottom: Color = C5,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        tintTop.copy(alpha = 0.20f),
                        tintBottom.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        tintTop.copy(alpha = 0.65f),
                        tintBottom.copy(alpha = 0.15f)
                    )
                ),
                shape = shape
            )
            .padding(padding),
        content = content
    )
}
