package com.habitlane.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.habitlane.app.data.local.DatabaseSeeder
import com.habitlane.app.data.local.HabitLaneDatabase
import com.habitlane.app.data.local.UserPreferencesManager
import com.habitlane.app.data.local.entity.CareProtocol
import com.habitlane.app.data.local.entity.FrequencyType
import com.habitlane.app.data.local.entity.ProtocolType
import com.habitlane.app.service.alarm.AlarmScheduler
import com.habitlane.app.ui.navigation.HabitLaneApp
import com.habitlane.app.ui.screens.onboarding.OnboardingScreen
import com.habitlane.app.ui.screens.onboarding.PostSignInSetupWizard
import com.habitlane.app.ui.screens.onboarding.SetupMedicineDraft
import com.habitlane.app.ui.theme.HabitLaneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private fun hideSystemNavigationBar() {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemNavigationBar()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        hideSystemNavigationBar()

        val prefsManager = UserPreferencesManager.getInstance(applicationContext)
        prefsManager.evaluateDailyStreakAndShields()

        setContent {
            val context = LocalContext.current
            val prefs = remember { UserPreferencesManager.getInstance(context) }
            val hasCompletedOnboarding by prefs.hasCompletedOnboarding.collectAsState()
            val hasCompletedPersonalizationSetup by prefs.hasCompletedPersonalizationSetup.collectAsState()
            val savedUserName by prefs.userName.collectAsState()
            val savedUserEmail by prefs.userEmail.collectAsState()
            val scope = rememberCoroutineScope()

            fun persistSetupAndMedicines(
                finalName: String,
                archetype: String,
                focusDurationMins: Int,
                dailyGoal: Int,
                wakeUp: String,
                includeRoutineTemplates: Boolean,
                initialMedicines: List<SetupMedicineDraft>
            ) {
                prefs.saveSetupWizardPreferences(
                    name = finalName,
                    focusArchetype = archetype,
                    focusDurationMins = focusDurationMins,
                    dailyTaskGoal = dailyGoal,
                    wakeUpTime = wakeUp
                )
                scope.launch(Dispatchers.IO) {
                    val db = HabitLaneDatabase.getDatabase(context)
                    if (includeRoutineTemplates) {
                        DatabaseSeeder.seedMorningAndNightTemplates(db)
                    }
                    if (initialMedicines.isNotEmpty()) {
                        val alarmScheduler = AlarmScheduler(context)
                        initialMedicines.forEach { med ->
                            val protocol = CareProtocol(
                                title = med.name.trim(),
                                dosage = med.dosage.trim().ifBlank { "1 pill" },
                                protocolType = ProtocolType.MEDICATION,
                                frequencyType = FrequencyType.DAILY,
                                timesPerDay = 1,
                                doseTimes = listOf(med.doseTime),
                                intervalDays = null,
                                guidance = med.guidance,
                                timeOfDay = med.doseTime,
                                dosageOrInstructions = "${med.dosage} • ${med.guidance}"
                            )
                            val newId = db.careProtocolDao().insertProtocol(protocol)
                            try {
                                alarmScheduler.scheduleCareProtocolAlarm(protocol.copy(id = newId))
                            } catch (_: Exception) {
                            }
                        }
                    }
                }
            }

            val rootScreenState = when {
                !hasCompletedOnboarding -> 0
                !hasCompletedPersonalizationSetup || savedUserName.isBlank() -> 1
                else -> 2
            }

            HabitLaneTheme(darkTheme = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = HabitLaneTheme.extendedColors.canvas
                ) {
                    androidx.compose.animation.AnimatedContent(
                        targetState = rootScreenState,
                        transitionSpec = {
                            (androidx.compose.animation.fadeIn(
                                animationSpec = androidx.compose.animation.core.tween(240)
                            ) + androidx.compose.animation.scaleIn(
                                initialScale = 0.96f,
                                animationSpec = androidx.compose.animation.core.spring(
                                    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                                    stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                                )
                            ))
                                .togetherWith(
                                    androidx.compose.animation.fadeOut(
                                        animationSpec = androidx.compose.animation.core.tween(160)
                                    )
                                )
                        },
                        label = "rootScreenTransition"
                    ) { stage ->
                        when (stage) {
                            0 -> {
                                OnboardingScreen(
                                    initialUserName = savedUserName,
                                    initialEmail = savedUserEmail,
                                    onCompleteSetupWizard = { finalName, archetype, focusDurationMins, dailyGoal, wakeUp, includeTemplates, initialMedicines ->
                                        persistSetupAndMedicines(
                                            finalName = finalName,
                                            archetype = archetype,
                                            focusDurationMins = focusDurationMins,
                                            dailyGoal = dailyGoal,
                                            wakeUp = wakeUp,
                                            includeRoutineTemplates = includeTemplates,
                                            initialMedicines = initialMedicines
                                        )
                                    },
                                    onCompleteOnboarding = { firstName, _ ->
                                        prefs.completeOnboarding(firstName)
                                    }
                                )
                            }

                            1 -> {
                                PostSignInSetupWizard(
                                    initialName = savedUserName,
                                    onCompleteSetup = { finalName, archetype, focusDurationMins, dailyGoal, wakeUp, includeTemplates, initialMedicines ->
                                        persistSetupAndMedicines(
                                            finalName = finalName,
                                            archetype = archetype,
                                            focusDurationMins = focusDurationMins,
                                            dailyGoal = dailyGoal,
                                            wakeUp = wakeUp,
                                            includeRoutineTemplates = includeTemplates,
                                            initialMedicines = initialMedicines
                                        )
                                    }
                                )
                            }

                            else -> {
                                HabitLaneApp()
                            }
                        }
                    }
                }
            }
        }
    }
}
