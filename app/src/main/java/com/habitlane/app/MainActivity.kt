package com.habitlane.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.habitlane.app.data.local.AppThemeMode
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
        setContent {
            val userPrefs = remember { UserPreferencesManager.getInstance(applicationContext) }
            val db = remember { HabitLaneDatabase.getDatabase(applicationContext) }
            val scope = rememberCoroutineScope()

            val themeMode by userPrefs.themeMode.collectAsState()
            val hasCompletedOnboarding by userPrefs.hasCompletedOnboarding.collectAsState()

            val isDark = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            HabitLaneTheme(darkTheme = isDark) {
                if (!hasCompletedOnboarding) {
                    OnboardingScreen(
                        onCompleteOnboarding = { firstName, includeTemplates ->
                            scope.launch {
                                DatabaseSeeder.wipeAllData(db)
                                if (includeTemplates) {
                                    DatabaseSeeder.seedMorningAndNightTemplates(db)
                                }
                                userPrefs.completeOnboarding(firstName)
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
