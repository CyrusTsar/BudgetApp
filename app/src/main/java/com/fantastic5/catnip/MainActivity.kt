package com.fantastic5.catnip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fantastic5.catnip.navigation.AppNav
import com.fantastic5.catnip.prefs.ThemePreferences
import com.fantastic5.catnip.ui.screens.SplashScreen
import com.fantastic5.catnip.ui.theme.CatNipTheme
import com.fantastic5.catnip.ui.viewModel.SettingsViewModel
import com.fantastic5.catnip.ui.viewModel.SettingsViewModelFactory


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsVm: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(ThemePreferences(context))
            )

            val isDarkMode by settingsVm.isDarkMode.collectAsStateWithLifecycle()

            var showSplash by remember { mutableStateOf(true) }

            if (showSplash) {
                SplashScreen {

                    showSplash = false
                }
            } else {
                CatNipTheme(darkTheme = isDarkMode) {
                    AppNav(
                        onExit = { finish() }
                    )
                }
            }
        }
    }
}