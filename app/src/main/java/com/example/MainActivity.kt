package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemePreferences
import com.example.ui.CalculatorScreen
import com.example.ui.CalculatorViewModel
import com.example.ui.theme.RupeeGrowTheme

class MainActivity : ComponentActivity() {

  private val viewModel: CalculatorViewModel by viewModels {
    CalculatorViewModel.Factory(ThemePreferences(applicationContext))
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val darkModePref by viewModel.darkModePreference.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val isDark = darkModePref ?: systemDark

      LaunchedEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle =
            if (isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
          navigationBarStyle =
            if (isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
      }

      RupeeGrowTheme(darkTheme = isDark) {
        CalculatorScreen(
          viewModel = viewModel,
          isDarkMode = isDark,
          onToggleDarkMode = { viewModel.toggleDarkMode(isDark) },
        )
      }
    }
  }
}
