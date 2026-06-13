package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.data.DarkModeOption

@Composable
fun MyApplicationTheme(
  alarmTheme: AlarmTheme = AlarmTheme.LAVENDER,
  darkModeOption: DarkModeOption = DarkModeOption.SYSTEM,
  content: @Composable () -> Unit,
) {
  val darkTheme = when (darkModeOption) {
    DarkModeOption.SYSTEM -> isSystemInDarkTheme()
    DarkModeOption.LIGHT -> false
    DarkModeOption.DARK -> true
  }

  val colorScheme = if (darkTheme) {
    alarmTheme.darkScheme
  } else {
    alarmTheme.lightScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
