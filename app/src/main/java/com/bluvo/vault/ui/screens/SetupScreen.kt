package com.bluvo.vault.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bluvo.vault.data.Prefs
import com.bluvo.vault.ui.components.AnimatedAmethystBackground
import com.bluvo.vault.ui.components.GlassCard
import com.bluvo.vault.ui.theme.*

@Composable
fun SetupScreen(prefs: Prefs, onDone: () -> Unit) {
    var step by remember { mutableStateOf(1) } // 1=password, 2=questions, 3=warning
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var q1 by remember { mutableStateOf("") }
    var a1 by remember { mutableStateOf("") }
    var q2 by remember { mutableStateOf("") }
    var a2 by remember { mutableStateOf("") }
    var q3 by remember { mutableStateOf("") }
    var a3 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize()) {
        AnimatedAmethystBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))

            Text(
                text = "BLUVO",
                color = Amethyst7,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "إعداد الخزنة",
                color = Amethyst6,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(32.dp))

            if (step == 1) {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("إنشاء كلمة المرور", color = Amethyst7, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; error = "" },
                        label = { Text("كلمة المرور (8 أحرف على الأقل)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Amethyst5,
                            unfocusedBorderColor = Amethyst6.copy(alpha = 0.5f),
                            focusedLabelColor = Amethyst5,
                            unfocusedLabelColor = Amethyst6,
                            focusedTextColor = Amethyst7,
                            unfocusedTextColor = Amethyst7
                        )
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { confirm = it; error = "" },
                        label = { Text("تأكيد كلمة المرور") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Amethyst5,
                            unfocusedBorderColor = Amethyst6.copy(alpha = 0.5f),
                            focusedLabelColor = Amethyst5,
                            unfocusedLabelColor = Amethyst6,
                            focusedTextColor = Amethyst7,
                            unfocusedTextColor = Amethyst7
                        )
                    )

                    if (error.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(error, color = Color(0xFFFF6B6B), fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            when {
                                password.length < 8 -> error = "كلمة المرور قصيرة جداً"
                                password != confirm -> error = "كلمتا المرور غير متطابقتين"
                                else -> { prefs.setPassword(password); step = 2 }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amethyst4)
                    ) {
                        Text("التالي", color = Amethyst7, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (step == 2) {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("أسئلة الأمان", color = Amethyst7, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("ستحتاجها إذا نسيت كلمة المرور", color = Amethyst6, fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))

                    QuestionInput(1, q1, { q1 = it }, a1, { a1 = it })
                    Spacer(Modifier.height(12.dp))
                    QuestionInput(2, q2, { q2 = it }, a2, { a2 = it })
                    Spacer(Modifier.height(12.dp))
                    QuestionInput(3, q3, { q3 = it }, a3, { a3 = it })

                    if (error.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(error, color = Color(0xFFFF6B6B), fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (q1.isBlank() || a1.isBlank() || q2.isBlank() || a2.isBlank() || q3.isBlank() || a3.isBlank()) {
                                error = "جميع الحقول مطلوبة"
                            } else {
                                prefs.setSecurityQuestions(listOf(q1 to a1, q2 to a2, q3 to a3))
                                step = 3
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amethyst4)
                    ) {
                        Text("التالي", color = Amethyst7, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("⚠️ تنبيه مهم", color = Color(0xFFFFB347), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "إذا نسيت كلمة المرور وإجابات أسئلة الأمان، لن تتمكن من استرجاع صورك نهائياً — لأن الخزنة محلية ومشفّرة بالكامل.\n\nاحتفظ بكلمة المرور وإجاباتك في مكان آمن.",
                        color = Amethyst7,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Start
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            prefs.setSetupDone(true)
                            onDone()
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amethyst4)
                    ) {
                        Text("فهمت، ابدأ", color = Amethyst7, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun QuestionInput(
    index: Int,
    q: String, onQ: (String) -> Unit,
    a: String, onA: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = q,
            onValueChange = onQ,
            label = { Text("السؤال $index") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Amethyst5,
                unfocusedBorderColor = Amethyst6.copy(alpha = 0.5f),
                focusedLabelColor = Amethyst5,
                unfocusedLabelColor = Amethyst6,
                focusedTextColor = Amethyst7,
                unfocusedTextColor = Amethyst7
            )
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = a,
            onValueChange = onA,
            label = { Text("الإجابة $index") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Amethyst5,
                unfocusedBorderColor = Amethyst6.copy(alpha = 0.5f),
                focusedLabelColor = Amethyst5,
                unfocusedLabelColor = Amethyst6,
                focusedTextColor = Amethyst7,
                unfocusedTextColor = Amethyst7
            )
        )
    }
}
