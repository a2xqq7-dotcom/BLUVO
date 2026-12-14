package com.bluvo.vault.ui.screens

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.bluvo.vault.data.Prefs
import com.bluvo.vault.ui.components.AnimatedAmethystBackground
import com.bluvo.vault.ui.components.GlassCard
import com.bluvo.vault.ui.theme.*

@Composable
fun LockScreen(prefs: Prefs, onUnlocked: () -> Unit) {
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var showRecovery by remember { mutableStateOf(false) }
    var recoveryQ by remember { mutableStateOf("") }
    var recoveryA by remember { mutableStateOf("") }
    var recoveryIndex by remember { mutableStateOf(0) }
    var recoveryError by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (prefs.isBiometricEnabled()) {
            showBiometric(context) { ok -> if (ok) onUnlocked() }
        }
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedAmethystBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = Amethyst6,
                modifier = Modifier.size(64.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "BLUVO",
                color = Amethyst7,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp
            )

            Spacer(Modifier.height(32.dp))

            if (!showRecovery) {
                GlassCard(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; error = "" },
                        label = { Text("كلمة المرور") },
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

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val now = System.currentTimeMillis()
                            val lockUntil = prefs.getLockoutUntil()
                            if (now < lockUntil) {
                                val remaining = ((lockUntil - now) / 1000).toInt()
                                error = "محاولات كثيرة — انتظر $remaining ثانية"
                            } else if (prefs.verifyPassword(password)) {
                                prefs.resetFailedAttempts()
                                onUnlocked()
                            } else {
                                prefs.incrementFailedAttempts()
                                if (prefs.getFailedAttempts() >= 5) {
                                    prefs.setLockoutUntil(now + 5 * 60 * 1000)
                                    prefs.resetFailedAttempts()
                                    error = "قفل مؤقت 5 دقائق"
                                } else {
                                    error = "كلمة المرور غير صحيحة (${5 - prefs.getFailedAttempts()} محاولات متبقية)"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amethyst4)
                    ) {
                        Text("فتح", color = Amethyst7, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    if (prefs.isBiometricEnabled()) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { showBiometric(context) { ok -> if (ok) onUnlocked() } },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Amethyst5)
                        ) {
                            Icon(Icons.Rounded.Fingerprint, null, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("استخدم البصمة")
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    TextButton(onClick = {
                        recoveryIndex = (0..2).random()
                        recoveryQ = prefs.getSecurityQuestion(recoveryIndex) ?: ""
                        showRecovery = true
                    }) {
                        Text("نسيت كلمة المرور؟", color = Amethyst5, fontSize = 14.sp)
                    }
                }
            } else {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("استعادة الحساب", color = Amethyst7, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(recoveryQ, color = Amethyst6, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = recoveryA,
                        onValueChange = { recoveryA = it; recoveryError = "" },
                        label = { Text("الإجابة") },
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

                    if (recoveryError.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(recoveryError, color = Color(0xFFFF6B6B), fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (prefs.verifySecurityAnswer(recoveryIndex, recoveryA)) {
                                prefs.resetFailedAttempts()
                                onUnlocked()
                            } else {
                                recoveryError = "الإجابة غير صحيحة"
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amethyst4)
                    ) {
                        Text("تحقق", color = Amethyst7, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(8.dp))

                    TextButton(onClick = { showRecovery = false; recoveryA = ""; recoveryError = "" }) {
                        Text("رجوع", color = Amethyst5)
                    }
                }
            }
        }
    }
}

private fun showBiometric(context: Context, callback: (Boolean) -> Unit) {
    val activity = context as? FragmentActivity ?: run { callback(false); return }
    val bm = BiometricManager.from(context)
    val can = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
    if (can != BiometricManager.BIOMETRIC_SUCCESS) {
        callback(false)
        return
    }
    val executor = ContextCompat.getMainExecutor(context)
    val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            callback(true)
        }
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            callback(false)
        }
    })
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("BLUVO")
        .setSubtitle("افتح الخزنة بالبصمة")
        .setNegativeButtonText("إلغاء")
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        .build()
    prompt.authenticate(info)
}
