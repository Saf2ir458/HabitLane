package com.habitlane.app.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange

data class SetupMedicineDraft(
    val name: String,
    val dosage: String,
    val doseTime: String,
    val timeLabel: String,
    val guidance: String
)

private data class SetupGoalItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

/**
 * 3-Step Pre-App Personalization & Medication Setup Wizard dressed in the exact clean white surface,
 * slim top horizontal progress bar, circular avatar well with bottom camera badge, and glowing
 * amber-orange pill input/CTA aesthetic of `image_e4884e11.png`:
 *  - Step 1: Real Name & Daily Rhythm
 *  - Step 2: "Do you use any medicine regularly?" (Senior-friendly pre-app medication setup)
 *  - Step 3: "What are your goals?" (Multi-select goal cards + +XP Multiplier preview)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostSignInSetupWizard(
    initialName: String,
    onCompleteSetup: (
        finalName: String,
        archetype: String,
        focusDurationMinutes: Int,
        dailyTaskGoal: Int,
        wakeUpTime: String,
        includeRoutineTemplates: Boolean,
        initialMedicines: List<SetupMedicineDraft>
    ) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var stepIndex by remember { mutableIntStateOf(0) }

    val sanitizedInitialName = remember(initialName) {
        val cleaned = initialName.trim()
        if (cleaned.equals("Andhika", ignoreCase = true) ||
            cleaned.equals("Friend", ignoreCase = true) ||
            cleaned.equals("Ahmed", ignoreCase = true)
        ) {
            ""
        } else {
            cleaned
        }
    }

    var userNameInput by remember { mutableStateOf(sanitizedInitialName) }
    var nameError by remember { mutableStateOf(false) }

    val focusOptions = remember { listOf(15, 25, 30, 45, 60) }
    var selectedFocusIndex by remember { mutableIntStateOf(1) } // 25m default

    val dailyGoalOptions = remember { listOf(3, 4, 5, 6) }
    var selectedGoalIndex by remember { mutableIntStateOf(1) } // 4 tasks/day default

    val wakeUpOptions = remember { listOf("06:30 AM", "07:00 AM", "07:30 AM", "08:00 AM", "09:00 AM") }
    var selectedWakeUpIndex by remember { mutableIntStateOf(2) } // 07:30 AM default

    var includeRoutineTemplates by remember { mutableStateOf(true) }

    // Step 2: Regular Medicine Setup State
    var takesRegularMedicine by remember { mutableStateOf<Boolean?>(null) }
    val addedMedicines = remember { mutableStateListOf<SetupMedicineDraft>() }
    var medNameInput by remember { mutableStateOf("") }
    var medDosageInput by remember { mutableStateOf("1 pill") }
    var selectedMedTimeIndex by remember { mutableIntStateOf(0) }
    var selectedMedGuidanceIndex by remember { mutableIntStateOf(0) }

    val medTimeSlots = remember {
        listOf(
            "08:00" to "Morning (8:00 AM)",
            "13:00" to "Afternoon (1:00 PM)",
            "20:00" to "Evening (8:00 PM)",
            "22:00" to "Bedtime (10:00 PM)"
        )
    }
    val medGuidanceOptions = remember {
        listOf("With meal", "Before meal", "After meal", "With water")
    }

    // Step 3: Goals State
    val goalItems = remember {
        listOf(
            SetupGoalItem(
                id = "xp_combo",
                title = "Complete 2–3+ tasks daily for +XP Multipliers",
                subtitle = "Unlock x1.5, x2.0 & x3.0 XP surges as you finish tasks",
                icon = Icons.Default.Bolt
            ),
            SetupGoalItem(
                id = "focus_timers",
                title = "Use Focus Timers for deep work & study",
                subtitle = "Start timed sessions directly from any task card",
                icon = Icons.Default.Timer
            ),
            SetupGoalItem(
                id = "medicine_care",
                title = "Track daily medicines & health reminders",
                subtitle = "Clear one-tap daily dose checklist on your Home screen",
                icon = Icons.Default.Medication
            ),
            SetupGoalItem(
                id = "daily_routines",
                title = "Follow structured morning & night routines",
                subtitle = "Step-by-step guided habits to start and end your day",
                icon = Icons.Default.WbSunny
            ),
            SetupGoalItem(
                id = "daily_quotes",
                title = "Read one inspiring quote every morning",
                subtitle = "Curated daily wisdom from your 365-day collection",
                icon = Icons.Default.FormatQuote
            )
        )
    }
    var selectedGoalIds by remember {
        mutableStateOf(setOf("xp_combo", "focus_timers", "daily_routines", "daily_quotes"))
    }

    fun finishSetup() {
        focusManager.clearFocus()
        if (takesRegularMedicine == true && medNameInput.trim().isNotEmpty()) {
            val (doseTime, timeLabel) = medTimeSlots[selectedMedTimeIndex]
            val draft = SetupMedicineDraft(
                name = medNameInput.trim(),
                dosage = medDosageInput.trim().ifBlank { "1 pill" },
                doseTime = doseTime,
                timeLabel = timeLabel,
                guidance = medGuidanceOptions[selectedMedGuidanceIndex]
            )
            if (addedMedicines.none { it.name.equals(draft.name, ignoreCase = true) }) {
                addedMedicines.add(draft)
            }
            medNameInput = ""
        }

        val finalName = userNameInput.trim().ifBlank { "Alex" }
        val primaryGoalLabel = when {
            "medicine_care" in selectedGoalIds || addedMedicines.isNotEmpty() -> "Daily Care & Focus"
            "focus_timers" in selectedGoalIds -> "Deep Work Architect"
            else -> "Daily Momentum"
        }

        onCompleteSetup(
            finalName,
            primaryGoalLabel,
            focusOptions[selectedFocusIndex],
            dailyGoalOptions[selectedGoalIndex],
            wakeUpOptions[selectedWakeUpIndex],
            includeRoutineTemplates,
            addedMedicines.toList()
        )
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (stepIndex + 1) / 3f,
        animationSpec = tween(durationMillis = 320),
        label = "setupProgressBar"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .drawWithCache {
                val topWarmAura = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF4EC).copy(alpha = 0.7f),
                        Color(0xFFFFFAF6).copy(alpha = 0.3f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.maxDimension * 0.55f
                )
                onDrawBehind {
                    drawRect(brush = topWarmAura)
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ── Top Navigation & Slim Progress Bar (Sampled from `image_e4884e11.png`) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (stepIndex > 0) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF5F6F8),
                        border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable { stepIndex -= 1 }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous Step",
                                tint = DeepInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(38.dp))
                }

                // Slim Horizontal Progress Track (`#F0F2F5` track + warm amber-orange fill)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFF0F2F5))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(WarmSunsetOrange, Color(0xFFFF9B42))
                                )
                            )
                    )
                }

                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = TextMutedSlate,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            if (stepIndex < 2) {
                                stepIndex += 1
                            } else {
                                finishSetup()
                            }
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            // ── Center Animated Step Content ─────────────────────────────────
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = stepIndex,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                    },
                    label = "setupWizardStepContent"
                ) { step ->
                    when (step) {
                        // ═══════════════════════════════════════════════════════
                        // STEP 1: PROFILE SETUP (Visual Skin of `image_e4884e11.png`)
                        // ═══════════════════════════════════════════════════════
                        0 -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = "Profile Setup",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 26.sp,
                                            letterSpacing = (-0.6).sp
                                        ),
                                        color = DeepInk
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Let's set up your profile so we can personalize your daily timeline and focus rhythm.",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp
                                        ),
                                        color = TextMutedSlate
                                    )
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                // Soft Light-Gray Circular Avatar Well with Bottom Camera Badge (`image_e4884e11.png`)
                                Box(
                                    modifier = Modifier
                                        .size(104.dp)
                                        .padding(bottom = 8.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFFF3F4F6),
                                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                        modifier = Modifier
                                            .size(92.dp)
                                            .align(Alignment.TopCenter)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            val initialLetter = userNameInput.trim().firstOrNull()?.uppercaseChar()?.toString()
                                            if (initialLetter != null) {
                                                Text(
                                                    text = initialLetter,
                                                    style = MaterialTheme.typography.headlineLarge.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 34.sp
                                                    ),
                                                    color = DeepInk
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = Color(0xFF9CA3AF),
                                                    modifier = Modifier.size(40.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Floating White Circular Camera Badge at Bottom-Center
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        shadowElevation = 3.dp,
                                        border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                                        modifier = Modifier
                                            .size(30.dp)
                                            .offset(y = 6.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CameraAlt,
                                                contentDescription = null,
                                                tint = DeepInk,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Field Label + Glowing Pill-Shaped Input (`image_e4884e11.png`)
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Your Name",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = DeepInk
                                    )

                                    // Outer Soft Golden Halo + Inner Pill Input
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = if (nameError) {
                                                    Color(0xFFFEE2E2)
                                                } else {
                                                    Color(0xFFFFF3E2)
                                                },
                                                shape = RoundedCornerShape(50)
                                            )
                                            .padding(3.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.White,
                                            border = BorderStroke(
                                                width = 1.5.dp,
                                                color = if (nameError) Color(0xFFEF4444) else Color(0xFFFF8C3B)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 20.dp, vertical = 15.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                BasicTextField(
                                                    value = userNameInput,
                                                    onValueChange = {
                                                        userNameInput = it
                                                        if (it.isNotBlank()) nameError = false
                                                    },
                                                    singleLine = true,
                                                    textStyle = TextStyle(
                                                        color = DeepInk,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 16.sp
                                                    ),
                                                    cursorBrush = SolidColor(WarmSunsetOrange),
                                                    keyboardOptions = KeyboardOptions(
                                                        capitalization = KeyboardCapitalization.Words,
                                                        imeAction = ImeAction.Done
                                                    ),
                                                    keyboardActions = KeyboardActions(
                                                        onDone = { focusManager.clearFocus() }
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("setup_name_input"),
                                                    decorationBox = { innerTextField ->
                                                        Box(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            contentAlignment = Alignment.CenterStart
                                                        ) {
                                                            if (userNameInput.isEmpty()) {
                                                                Text(
                                                                    text = "Enter your first name (e.g. Sarah, Omar)",
                                                                    style = TextStyle(
                                                                        color = TextMutedSlate.copy(alpha = 0.65f),
                                                                        fontWeight = FontWeight.Medium,
                                                                        fontSize = 15.sp
                                                                    )
                                                                )
                                                            }
                                                            innerTextField()
                                                        }
                                                    }
                                                )

                                                if (userNameInput.trim().isNotEmpty()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(22.dp)
                                                            .clip(CircleShape)
                                                            .background(WarmSunsetOrange.copy(alpha = 0.14f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = WarmSunsetOrange,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (nameError) {
                                        Text(
                                            text = "Please enter your name so we can personalize your Home screen",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFEF4444),
                                            modifier = Modifier.padding(start = 12.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Clean White Rounded Rhythm Card (`22.dp` corners, `1.dp` `#ECEEF3` hairline border)
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                                    shadowElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        SetupTableRow(
                                            label = "Focus Timer Length",
                                            value = "${focusOptions[selectedFocusIndex]} mins",
                                            badgeText = "Default timer per task",
                                            onClick = {
                                                selectedFocusIndex = (selectedFocusIndex + 1) % focusOptions.size
                                            }
                                        )

                                        HorizontalDivider(thickness = 1.dp, color = Color(0xFFF1F3F6))

                                        SetupTableRow(
                                            label = "Daily Task Target",
                                            value = "${dailyGoalOptions[selectedGoalIndex]} tasks / day",
                                            badgeText = "2–3 tasks = +XP Multiplier",
                                            onClick = {
                                                selectedGoalIndex = (selectedGoalIndex + 1) % dailyGoalOptions.size
                                            }
                                        )

                                        HorizontalDivider(thickness = 1.dp, color = Color(0xFFF1F3F6))

                                        SetupTableRow(
                                            label = "Morning Start Time",
                                            value = wakeUpOptions[selectedWakeUpIndex],
                                            badgeText = "Tap to adjust wake-up time",
                                            onClick = {
                                                selectedWakeUpIndex = (selectedWakeUpIndex + 1) % wakeUpOptions.size
                                            }
                                        )

                                        HorizontalDivider(thickness = 1.dp, color = Color(0xFFF1F3F6))

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { includeRoutineTemplates = !includeRoutineTemplates }
                                                .padding(horizontal = 18.dp, vertical = 14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Starter Morning & Night Routines",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.5.sp
                                                    ),
                                                    color = DeepInk
                                                )
                                                Text(
                                                    text = "Pre-load helpful daily habits you can customize",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMutedSlate
                                                )
                                            }
                                            Switch(
                                                checked = includeRoutineTemplates,
                                                onCheckedChange = { includeRoutineTemplates = it },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = WarmSunsetOrange,
                                                    uncheckedThumbColor = Color.White,
                                                    uncheckedTrackColor = Color(0xFFE2E6EC)
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ═══════════════════════════════════════════════════════
                        // STEP 2: "DO YOU USE ANY MEDICINE REGULARLY?"
                        // (Senior-Friendly Pre-App Medication Setup in Clean Pill Skin)
                        // ═══════════════════════════════════════════════════════
                        1 -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = WarmSunsetOrange.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, WarmSunsetOrange.copy(alpha = 0.35f)),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Medication,
                                            contentDescription = null,
                                            tint = WarmSunsetOrange,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "Do you use any\nmedicine regularly?",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        lineHeight = 32.sp,
                                        letterSpacing = (-0.6).sp
                                    ),
                                    color = DeepInk,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "Add your daily medicines or vitamins right now so they are ready on your Home screen automatically.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    ),
                                    color = TextMutedSlate,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                // Yes / No Choice Cards
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val yesSelected = takesRegularMedicine == true
                                    val noSelected = takesRegularMedicine == false

                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = if (yesSelected) WarmSunsetOrange else Color.White,
                                        border = BorderStroke(
                                            width = if (yesSelected) 1.5.dp else 1.dp,
                                            color = if (yesSelected) WarmSunsetOrange else Color(0xFFECEEF3)
                                        ),
                                        shadowElevation = if (yesSelected) 4.dp else 1.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(22.dp))
                                            .clickable { takesRegularMedicine = true }
                                            .testTag("setup_medicine_yes_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (yesSelected) Color.White.copy(alpha = 0.22f)
                                                        else WarmSunsetOrange.copy(alpha = 0.12f)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Medication,
                                                    contentDescription = null,
                                                    tint = if (yesSelected) Color.White else WarmSunsetOrange,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = "Yes, Add Now",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp
                                                ),
                                                color = if (yesSelected) Color.White else DeepInk
                                            )
                                            Text(
                                                text = "Set up my pills",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (yesSelected) Color.White.copy(alpha = 0.9f) else TextMutedSlate
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = if (noSelected) DeepInk else Color.White,
                                        border = BorderStroke(
                                            width = if (noSelected) 1.5.dp else 1.dp,
                                            color = if (noSelected) DeepInk else Color(0xFFECEEF3)
                                        ),
                                        shadowElevation = if (noSelected) 4.dp else 1.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(22.dp))
                                            .clickable { takesRegularMedicine = false }
                                            .testTag("setup_medicine_no_card")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (noSelected) Color.White.copy(alpha = 0.15f)
                                                        else Color(0xFFF3F4F6)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = if (noSelected) WarmSunsetOrange else TextMutedSlate,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = "No, Skip This",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp
                                                ),
                                                color = if (noSelected) Color.White else DeepInk
                                            )
                                            Text(
                                                text = "No daily meds",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (noSelected) Color.White.copy(alpha = 0.8f) else TextMutedSlate
                                            )
                                        }
                                    }
                                }

                                // Expanded Medicine Builder when user selects "Yes, Add Now"
                                AnimatedVisibility(
                                    visible = takesRegularMedicine == true,
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "QUICK 1-TAP ADD:",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.7.sp
                                            ),
                                            color = TextMutedSlate
                                        )

                                        val quickPresets = listOf(
                                            SetupMedicineDraft("Morning Vitamin D", "1 capsule", "08:00", "Morning (8:00 AM)", "With meal"),
                                            SetupMedicineDraft("Blood Pressure Pill", "1 tablet", "08:00", "Morning (8:00 AM)", "With water"),
                                            SetupMedicineDraft("Evening Supplement", "1 tablet", "20:00", "Evening (8:00 PM)", "After meal")
                                        )

                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            quickPresets.forEach { preset ->
                                                val alreadyAdded = addedMedicines.any { it.name.equals(preset.name, ignoreCase = true) }
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = if (alreadyAdded) Color(0xFFFFF4EC) else Color.White,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (alreadyAdded) WarmSunsetOrange else Color(0xFFECEEF3)
                                                    ),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .clickable {
                                                            if (alreadyAdded) {
                                                                addedMedicines.removeAll { it.name.equals(preset.name, ignoreCase = true) }
                                                            } else {
                                                                addedMedicines.add(preset)
                                                            }
                                                        }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (alreadyAdded) Icons.Default.Check else Icons.Default.Add,
                                                            contentDescription = null,
                                                            tint = WarmSunsetOrange,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Text(
                                                            text = preset.name,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 12.5.sp
                                                            ),
                                                            color = if (alreadyAdded) WarmSunsetOrange else DeepInk
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Custom Medicine Entry Card
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                                            shadowElevation = 1.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Text(
                                                    text = "Add Your Own Medicine",
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp
                                                    ),
                                                    color = DeepInk
                                                )

                                                OutlinedTextField(
                                                    value = medNameInput,
                                                    onValueChange = { medNameInput = it },
                                                    placeholder = {
                                                        Text(
                                                            "Medicine name (e.g. Aspirin, Metformin)",
                                                            color = TextMutedSlate
                                                        )
                                                    },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(50),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = WarmSunsetOrange,
                                                        unfocusedBorderColor = Color(0xFFE5E7EB),
                                                        focusedTextColor = DeepInk,
                                                        unfocusedTextColor = DeepInk
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                )

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    OutlinedTextField(
                                                        value = medDosageInput,
                                                        onValueChange = { medDosageInput = it },
                                                        placeholder = { Text("Dose (e.g. 1 pill)", color = TextMutedSlate) },
                                                        singleLine = true,
                                                        shape = RoundedCornerShape(50),
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            focusedBorderColor = WarmSunsetOrange,
                                                            unfocusedBorderColor = Color(0xFFE5E7EB),
                                                            focusedTextColor = DeepInk,
                                                            unfocusedTextColor = DeepInk
                                                        ),
                                                        modifier = Modifier.weight(1f)
                                                    )

                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = Color(0xFFFFF5EE),
                                                        border = BorderStroke(1.dp, WarmSunsetOrange.copy(alpha = 0.5f)),
                                                        modifier = Modifier
                                                            .weight(1.2f)
                                                            .height(56.dp)
                                                            .clip(RoundedCornerShape(50))
                                                            .clickable {
                                                                selectedMedTimeIndex = (selectedMedTimeIndex + 1) % medTimeSlots.size
                                                            }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 14.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Schedule,
                                                                contentDescription = null,
                                                                tint = WarmSunsetOrange,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Column {
                                                                Text(
                                                                    text = "Time (Tap)",
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                                    color = TextMutedSlate
                                                                )
                                                                Text(
                                                                    text = medTimeSlots[selectedMedTimeIndex].second,
                                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontSize = 11.5.sp
                                                                    ),
                                                                    color = DeepInk,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                Button(
                                                    onClick = {
                                                        if (medNameInput.trim().isNotEmpty()) {
                                                            val (doseTime, timeLabel) = medTimeSlots[selectedMedTimeIndex]
                                                            addedMedicines.add(
                                                                SetupMedicineDraft(
                                                                    name = medNameInput.trim(),
                                                                    dosage = medDosageInput.trim().ifBlank { "1 pill" },
                                                                    doseTime = doseTime,
                                                                    timeLabel = timeLabel,
                                                                    guidance = medGuidanceOptions[selectedMedGuidanceIndex]
                                                                )
                                                            )
                                                            medNameInput = ""
                                                            focusManager.clearFocus()
                                                        }
                                                    },
                                                    enabled = medNameInput.trim().isNotEmpty(),
                                                    shape = RoundedCornerShape(50),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = DeepInk,
                                                        contentColor = Color.White
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Add,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Add Medicine to My Daily List",
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        if (addedMedicines.isNotEmpty()) {
                                            Text(
                                                text = "YOUR ADDED MEDICINES (${addedMedicines.size}):",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 0.7.sp
                                                ),
                                                color = WarmSunsetOrange
                                            )

                                            addedMedicines.forEach { med ->
                                                Surface(
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = Color(0xFFFFF4EC),
                                                    border = BorderStroke(1.dp, WarmSunsetOrange.copy(alpha = 0.5f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Medication,
                                                                contentDescription = null,
                                                                tint = WarmSunsetOrange,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                            Column {
                                                                Text(
                                                                    text = med.name,
                                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                                        fontWeight = FontWeight.Bold
                                                                    ),
                                                                    color = DeepInk
                                                                )
                                                                Text(
                                                                    text = "${med.dosage} • ${med.timeLabel} • ${med.guidance}",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = TextMutedSlate
                                                                )
                                                            }
                                                        }

                                                        IconButton(
                                                            onClick = { addedMedicines.remove(med) },
                                                            modifier = Modifier.size(30.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Close,
                                                                contentDescription = "Remove medicine",
                                                                tint = TextMutedSlate,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ═══════════════════════════════════════════════════════
                        // STEP 3: "WHAT ARE YOUR GOALS?"
                        // ═══════════════════════════════════════════════════════
                        else -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = "What are your goals?",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 26.sp,
                                            letterSpacing = (-0.6).sp
                                        ),
                                        color = DeepInk
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Select everything you want your personalized plan to focus on.",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp
                                        ),
                                        color = TextMutedSlate
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    goalItems.forEach { goal ->
                                        val isSelected = goal.id in selectedGoalIds
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = if (isSelected) Color(0xFFFFF8F3) else Color.White,
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) WarmSunsetOrange else Color(0xFFECEEF3)
                                            ),
                                            shadowElevation = 1.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(22.dp))
                                                .clickable {
                                                    selectedGoalIds = if (isSelected && selectedGoalIds.size > 1) {
                                                        selectedGoalIds - goal.id
                                                    } else {
                                                        selectedGoalIds + goal.id
                                                    }
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = if (isSelected) WarmSunsetOrange.copy(alpha = 0.14f) else Color(0xFFF3F4F6),
                                                        modifier = Modifier.size(40.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = goal.icon,
                                                                contentDescription = null,
                                                                tint = if (isSelected) WarmSunsetOrange else DeepInk,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }

                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Text(
                                                            text = goal.title,
                                                            style = MaterialTheme.typography.titleSmall.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 14.5.sp
                                                            ),
                                                            color = DeepInk
                                                        )
                                                        Text(
                                                            text = goal.subtitle,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 11.5.sp
                                                            ),
                                                            color = TextMutedSlate
                                                        )
                                                    }
                                                }

                                                Switch(
                                                    checked = isSelected,
                                                    onCheckedChange = { checked ->
                                                        selectedGoalIds = if (!checked && selectedGoalIds.size > 1) {
                                                            selectedGoalIds - goal.id
                                                        } else {
                                                            selectedGoalIds + goal.id
                                                        }
                                                    },
                                                    colors = SwitchDefaults.colors(
                                                        checkedThumbColor = Color.White,
                                                        checkedTrackColor = WarmSunsetOrange,
                                                        uncheckedThumbColor = Color.White,
                                                        uncheckedTrackColor = Color(0xFFE2E6EC)
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── Bottom Primary Pill CTA Button (`image_e4884e11.png` Warm Amber-Orange Pill) ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp)
            ) {
                Button(
                    onClick = {
                        if (stepIndex == 0) {
                            if (userNameInput.trim().isEmpty()) {
                                nameError = true
                                return@Button
                            }
                            focusManager.clearFocus()
                            stepIndex = 1
                        } else if (stepIndex == 1) {
                            if (takesRegularMedicine == true && medNameInput.trim().isNotEmpty()) {
                                val (doseTime, timeLabel) = medTimeSlots[selectedMedTimeIndex]
                                addedMedicines.add(
                                    SetupMedicineDraft(
                                        name = medNameInput.trim(),
                                        dosage = medDosageInput.trim().ifBlank { "1 pill" },
                                        doseTime = doseTime,
                                        timeLabel = timeLabel,
                                        guidance = medGuidanceOptions[selectedMedGuidanceIndex]
                                    )
                                )
                                medNameInput = ""
                            }
                            focusManager.clearFocus()
                            stepIndex = 2
                        } else {
                            finishSetup()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmSunsetOrange,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 1.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("setup_wizard_continue_button")
                ) {
                    Text(
                        text = when (stepIndex) {
                            0 -> "Continue"
                            1 -> "Continue"
                            else -> "Finish Setup & Open App"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupTableRow(
    label: String,
    value: String,
    badgeText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp
                ),
                color = DeepInk
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                ),
                color = TextMutedSlate
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF121418)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
