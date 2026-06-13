package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.AlarmViewModel
import com.example.ui.screens.AlarmClockApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AlarmViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val selectedTheme by viewModel.currentTheme.collectAsState()
            val darkModeOption by viewModel.darkModeOption.collectAsState()

            MyApplicationTheme(
                alarmTheme = selectedTheme,
                darkModeOption = darkModeOption
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AlarmClockApp(viewModel = viewModel)
                }
            }
        }
    }
}
