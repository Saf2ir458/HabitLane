package com.habitlane.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.habitlane.app.data.local.DatabaseSeeder
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.UserPreferencesManager
import com.habitlane.app.ui.navigation.HabitLaneApp
import com.habitlane.app.ui.screens.onboarding.OnboardingScreen
import com.habitlane.app.ui.theme.HabitLaneTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefsManager = UserPreferencesManager.getInstance(applicationContext)
        prefsManager.evaluateDailyStreakAndShields()

        setContent {
            val context = LocalContext.current
            val prefs = remember { UserPreferencesManager.getInstance(context) }
            val hasCompletedOnboarding by prefs.hasCompletedOnboarding.collectAsState()
            val scope = rememberCoroutineScope()

            HabitLaneTheme(darkTheme = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = HabitLaneTheme.extendedColors.canvas
                ) {
                    if (!hasCompletedOnboarding) {
                        OnboardingScreen(
                            onCompleteOnboarding = { firstName, includeRoutineTemplates ->
                                scope.launch {
                                    if (includeRoutineTemplates) {
                                        val db = HabitLaneDatabase.getDatabase(context)
                                        DatabaseSeeder.seedMorningAndNightTemplates(db)
                                    }
                                    prefs.completeOnboarding(firstName)
                                }
                            }
                        )
                    } else {
                        HabitLaneApp()
                    }
                }
            }
        }
    }
}
