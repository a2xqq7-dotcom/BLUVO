package com.bluvo.vault.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import com.bluvo.vault.AppConfig
import com.bluvo.vault.MainViewModel
import com.bluvo.vault.ui.components.AnimatedAmethystBackground
import com.bluvo.vault.ui.components.GlassCard
import com.bluvo.vault.ui.theme.*

@Composable
fun SettingsScreen(vm: MainViewModel, onBack: () -> Unit) {
    var oldPwd by remember { mutableStateOf("") }
    var newPwd by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    var bioEnabled by remember { mutableStateOf(vm.prefs.isBiometricEnabled()) }
    var lockTimeout by remember { mutableStateOf(vm.prefs.getLockTimeoutSeconds()) }
    var showTimeoutMenu by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        AnimatedAmethystBackground()

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, null, tint = Amethyst7)
                }
                Text("الإعدادات", color = Amethyst7, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))

            GlassCard(Modifier.fillMaxWidth()) {
                Text("تغيير كلمة المرور", color = Amethyst7, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = oldPwd, onValueChange = { oldPwd = it; msg = "" },
                    label = { Text("كلمة المرور الحالية") },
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
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = newPwd, onValueChange = { newPwd = it; msg = "" },
                    label = { Text("كلمة المرور الجديدة") },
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
                if (msg.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(msg, color = if (msg.startsWith("✅")) Color(0xFF6BCB77) else Color(0xFFFF6B6B), fontSize = 13.sp)
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (!vm.prefs.verifyPassword(oldPwd)) msg = "كلمة المرور الحالية خاطئة"
                        else if (newPwd.length < 8) msg = "كلمة المرور الجديدة قصيرة"
                        else {
                            vm.prefs.setPassword(newPwd)
                            oldPwd = ""; newPwd = ""
                            msg = "✅ تم تغيير كلمة المرور"
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Amethyst4)
                ) { Text("تحديث", color = Amethyst7, fontWeight = FontWeight.Bold) }
            }

            Spacer(Modifier.height(14.dp))

            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("فتح بالبصمة", color = Amethyst7, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("استخدم بصمتك بدلاً من كلمة المرور", color = Amethyst6.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Switch(
                        checked = bioEnabled,
                        onCheckedChange = { bioEnabled = it; vm.prefs.setBiometricEnabled(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Amethyst7, checkedTrackColor = Amethyst4)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("مدة القفل التلقائي", color = Amethyst7, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("متى يُقفل التطبيق بعد الخروج منه؟", color = Amethyst6.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Box {
                        OutlinedButton(
                            onClick = { showTimeoutMenu = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Amethyst5)
                        ) {
                            Text(
                                when (lockTimeout) {
                                    0 -> "فوراً"
                                    60 -> "دقيقة"
                                    600 -> "10 دقائق"
                                    else -> "فوراً"
                                }
                            )
                            Icon(Icons.Rounded.KeyboardArrowDown, null, modifier = Modifier.size(18.dp))
                        }
                        DropdownMenu(
                            expanded = showTimeoutMenu,
                            onDismissRequest = { showTimeoutMenu = false }
                        ) {
                            DropdownMenuItem(text = { Text("فوراً") }, onClick = {
                                lockTimeout = 0; vm.prefs.setLockTimeoutSeconds(0); showTimeoutMenu = false
                            })
                            DropdownMenuItem(text = { Text("بعد دقيقة") }, onClick = {
                                lockTimeout = 60; vm.prefs.setLockTimeoutSeconds(60); showTimeoutMenu = false
                            })
                            DropdownMenuItem(text = { Text("بعد 10 دقائق") }, onClick = {
                                lockTimeout = 600; vm.prefs.setLockTimeoutSeconds(600); showTimeoutMenu = false
                            })
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = AppConfig.COPYRIGHT,
                color = Amethyst6.copy(alpha = 0.7f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "الإصدار ${AppConfig.VERSION}",
                color = Amethyst6.copy(alpha = 0.5f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
