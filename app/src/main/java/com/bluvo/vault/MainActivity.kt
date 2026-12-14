package com.bluvo.vault

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.fragment.app.FragmentActivity
import com.bluvo.vault.ui.screens.*
import com.bluvo.vault.ui.theme.BluvoTheme

class MainActivity : FragmentActivity() {
    private val vm: MainViewModel by viewModels()
    private var lastPauseTime: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        setContent {
            BluvoTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF250A33)) {
                    val screen by vm.screen.collectAsState()
                    when (screen) {
                        Screen.SPLASH -> SplashScreen(onFinished = {
                            vm.go(if (vm.prefs.isSetupDone()) Screen.LOCK else Screen.SETUP)
                        })
                        Screen.SETUP -> SetupScreen(vm.prefs) {
                            vm.go(Screen.HOME); vm.refresh()
                        }
                        Screen.LOCK -> LockScreen(vm.prefs) {
                            vm.go(Screen.HOME); vm.refresh()
                        }
                        Screen.HOME -> HomeScreen(vm) { vm.go(Screen.SETTINGS) }
                        Screen.VIEWER -> ViewerScreen(vm)
                        Screen.SETTINGS -> SettingsScreen(vm) { vm.go(Screen.HOME) }
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        lastPauseTime = System.currentTimeMillis()
    }

    override fun onResume() {
        super.onResume()
        val timeoutSec = vm.prefs.getLockTimeoutSeconds()
        val elapsed = System.currentTimeMillis() - lastPauseTime
        if (lastPauseTime > 0 && elapsed > timeoutSec * 1000L && vm.prefs.isSetupDone()) {
            vm.go(Screen.LOCK)
        }
    }
}
