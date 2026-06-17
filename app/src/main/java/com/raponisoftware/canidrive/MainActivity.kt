package com.raponisoftware.canidrive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raponisoftware.canidrive.ui.navigation.AppNavGraph
import com.raponisoftware.canidrive.ui.theme.CanIDriveTheme
import com.raponisoftware.canidrive.ui.theme.ThemeMode
import com.raponisoftware.canidrive.ui.theme.ThemeViewModel

class MainActivity : ComponentActivity() {
    /** Inizializza l'Activity, applica il tema salvato e imposta il grafo di navigazione Compose. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModel.Factory)
            val themeMode by themeViewModel.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            CanIDriveTheme(darkTheme = darkTheme) {
                AppNavGraph(
                    themeMode = themeMode,
                    onToggleTheme = { themeViewModel.toggleTheme(themeMode) }
                )
            }
        }
    }
}

