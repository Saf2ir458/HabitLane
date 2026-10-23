package com.habitlane.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.habitlane.app.ui.navigation.HabitLaneApp
import com.habitlane.app.ui.theme.HabitLaneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitLaneTheme {
                HabitLaneApp()
            }
        }
    }
}
