package com.pomodoro.timer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.pomodoro.timer.ui.PomodoroScreen
import com.pomodoro.timer.ui.theme.PomodoroTheme
import com.pomodoro.timer.viewmodel.PomodoroViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PomodoroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            PomodoroTheme {
                Surface(modifier = Modifier) {
                    PomodoroScreen(viewModel = viewModel)
                }
            }
        }
    }
}
