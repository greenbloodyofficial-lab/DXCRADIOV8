package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppThemeMode
import com.example.ui.HelaWaveRoot
import com.example.ui.RadioPlayerViewModel
import com.example.ui.theme.AnimationPolicy
import com.example.ui.theme.HelaWaveTheme
import com.example.ui.theme.isSystemReducedMotion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val radioViewModel: RadioPlayerViewModel = viewModel()
            val uiState by radioViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val lifecycleOwner = LocalLifecycleOwner.current
            var systemReducedMotion by remember {
                mutableStateOf(isSystemReducedMotion(this@MainActivity))
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        systemReducedMotion = isSystemReducedMotion(this@MainActivity)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val animationPolicy = remember(uiState.preferences.animationLimitMode, systemReducedMotion) {
                AnimationPolicy.resolve(
                    userMode = uiState.preferences.animationLimitMode,
                    systemReducedMotion = systemReducedMotion
                )
            }

            val isLightEffective = when (uiState.preferences.appThemeMode) {
                AppThemeMode.LIGHT -> true
                AppThemeMode.SYSTEM -> !systemDark
                AppThemeMode.DARK, AppThemeMode.AMOLED -> false
            }

            LaunchedEffect(isLightEffective) {
                val barStyle = if (isLightEffective) {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                } else {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                    onResult = { }
                )
                LaunchedEffect(Unit) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            HelaWaveTheme(
                themeMode = uiState.preferences.appThemeMode,
                preset = uiState.preferences.neonTheme,
                language = uiState.preferences.appLanguage,
                lowDataMode = uiState.preferences.lowDataMode,
                animationPolicy = animationPolicy
            ) {
                HelaWaveRoot(viewModel = radioViewModel)
            }
        }
    }
}
