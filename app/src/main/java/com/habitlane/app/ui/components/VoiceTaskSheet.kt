package com.habitlane.app.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.habitlane.app.domain.usecase.VoiceTaskParser
import com.habitlane.app.ui.theme.DeepInk
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private enum class MicTriggerMode {
    HANDS_FREE_TAP,
    HOLD_TO_TALK
}

/**
 * Monochrome Dictation & Voice Assistant Studio modeled after the user's reference photo
 * in a sleek Black, White & Architectural Grey palette:
 * - Clean alabaster-white canvas (`#FBFBFD`) with a soft radial charcoal/silver mist aura in the center
 * - Top bar: Soft squircle `<` Back button on left, centered pulsing dot + `"Listening..."` status, and soft squircle `⋮` menu button on right
 * - Upper header: `[✦ Your Assistant]` pill badge above `"Hey, what can I do for\nyou today?"`
 * - Centerpiece: Crisp circular ring (`138.dp`) with a 5-bar vertical soundwave icon inside the radial monochrome aura
 * - Dual Mic Interaction on both the center circle AND the bottom black squircle button:
 *   1. **Tap Once (Hands-Free)**: Press once to talk freely without touching the screen; tap again to stop.
 *   2. **Press & Hold (Push-to-Talk)**: Stay pressing while talking; release finger to finish.
 * - Bottom bar matching the reference photo:
 *   Left `[✕]` squircle button • Center `[Jet-Black Rounded Squircle with White 5-Bar Waveform]` • Right `[Paper Plane Send]` squircle button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceTaskSheet(
    userName: String = "Friend",
    onDismiss: () -> Unit,
    onCreateVoiceTask: (
        title: String,
        targetDate: LocalDate,
        scheduledHour: Int,
        scheduledMinute: Int,
        durationMinutes: Int,
        priority: Int,
        category: String,
        startTimerImmediately: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current

    val samplePhrases = remember {
        listOf(
            "Solve math homework tomorrow it will take 1 hour and it is high priority",
            "Design landing page today at 10am for 30 min high priority",
            "Morning workout tomorrow at 7am for 45 minutes medium priority",
            "Read 20 pages tonight at 8pm for 30 min low priority"
        )
    }
    var sampleIndex by remember { mutableIntStateOf(0) }

    var transcript by remember {
        mutableStateOf(samplePhrases[0])
    }
    var isListening by remember { mutableStateOf(false) }
    var isHoldingMic by remember { mutableStateOf(false) }
    var preferredMicMode by remember { mutableStateOf(MicTriggerMode.HANDS_FREE_TAP) }
    var showKeyboardInput by remember { mutableStateOf(false) }
    var rmsDb by remember { mutableFloatStateOf(0f) }
    var statusCaption by remember {
        mutableStateOf("Tap once for hands-free • or Hold down while talking")
    }

    // Manual override states when tapping parsed chips
    var manualDurationOverride by remember { mutableStateOf<Int?>(null) }
    var manualPriorityOverride by remember { mutableStateOf<Int?>(null) }
    var manualDateOffsetDays by remember { mutableStateOf<Long?>(null) }
    var manualCategoryOverride by remember { mutableStateOf<String?>(null) }

    val baseParsed = remember(transcript) {
        VoiceTaskParser.parse(transcript, LocalDate.now())
    }

    val effectiveDuration = manualDurationOverride ?: baseParsed.durationMinutes
    val effectivePriority = manualPriorityOverride ?: baseParsed.priority
    val effectiveDate = manualDateOffsetDays?.let { LocalDate.now().plusDays(it) } ?: baseParsed.targetDate
    val effectiveCategory = manualCategoryOverride ?: baseParsed.category

    val effectiveDateLabel = remember(effectiveDate) {
        val today = LocalDate.now()
        when (effectiveDate) {
            today -> "Today"
            today.plusDays(1) -> "Tomorrow"
            else -> effectiveDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
        }
    }

    val effectivePriorityLabel = when (effectivePriority) {
        3 -> "High Priority"
        1 -> "Low Priority"
        else -> "Medium Priority"
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(speechRecognizer) {
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                statusCaption = if (isHoldingMic) {
                    "Holding to talk — release finger when finished"
                } else {
                    "Hands-free listening — speak naturally without touching"
                }
            }

            override fun onBeginningOfSpeech() {
                isListening = true
            }

            override fun onRmsChanged(rmsdB: Float) {
                rmsDb = rmsdB.coerceIn(0f, 12f)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
                isHoldingMic = false
                rmsDb = 0f
                statusCaption = "Dictation captured — tap Send or Start Timer below"
            }

            override fun onError(error: Int) {
                isListening = false
                isHoldingMic = false
                rmsDb = 0f
                statusCaption = "Tap once for hands-free • or Hold down while talking"
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    transcript = matches[0]
                    manualDurationOverride = null
                    manualPriorityOverride = null
                    manualDateOffsetDays = null
                    manualCategoryOverride = null
                }
                isListening = false
                isHoldingMic = false
                rmsDb = 0f
                statusCaption = "Dictation captured — tap Send or Start Timer below"
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!partial.isNullOrEmpty() && partial[0].isNotBlank()) {
                    transcript = partial[0]
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }

        speechRecognizer?.setRecognitionListener(listener)
        onDispose {
            runCatching {
                speechRecognizer?.destroy()
            }
        }
    }

    fun startVoiceRecognition(fromHold: Boolean) {
        isHoldingMic = fromHold
        if (speechRecognizer == null) {
            isListening = true
            statusCaption = if (fromHold) {
                "Holding to talk — release finger when finished"
            } else {
                "Hands-free listening active — tap once to stop"
            }
            return
        }
        runCatching {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer.startListening(intent)
            isListening = true
            statusCaption = if (fromHold) {
                "Holding to talk — release finger when finished"
            } else {
                "Hands-free listening — speak without touching the screen"
            }
        }.onFailure {
            isListening = false
            isHoldingMic = false
            statusCaption = "Use keyboard or tap a sample prompt below"
        }
    }

    fun stopVoiceRecognition() {
        runCatching {
            speechRecognizer?.stopListening()
        }
        if (speechRecognizer == null && isListening) {
            sampleIndex = (sampleIndex + 1) % samplePhrases.size
            transcript = samplePhrases[sampleIndex]
        }
        isListening = false
        isHoldingMic = false
        rmsDb = 0f
        statusCaption = "Tap once for hands-free • or Hold down while talking"
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVoiceRecognition(fromHold = false)
        } else {
            showKeyboardInput = true
            statusCaption = "Microphone permission declined — type or tap a prompt below"
        }
    }

    fun ensurePermissionAndStart(fromHold: Boolean) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            startVoiceRecognition(fromHold = fromHold)
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun handleTapOnceToggle() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        preferredMicMode = MicTriggerMode.HANDS_FREE_TAP
        if (isListening) {
            stopVoiceRecognition()
        } else {
            ensurePermissionAndStart(fromHold = false)
        }
    }

    fun submitDictatedTask(startTimerImmediately: Boolean) {
        stopVoiceRecognition()
        onCreateVoiceTask(
            baseParsed.cleanTitle.ifBlank { "Focus Task" },
            effectiveDate,
            baseParsed.scheduledHour,
            baseParsed.scheduledMinute,
            effectiveDuration,
            effectivePriority,
            effectiveCategory,
            startTimerImmediately
        )
    }

    Dialog(
        onDismissRequest = {
            stopVoiceRecognition()
            onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF6F7FA))
                .drawWithCache {
                    val centerAura = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isListening) 0.95f else 0.75f),
                            Color(0xFFECEFF6).copy(alpha = 0.65f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.42f),
                        radius = size.minDimension * 0.62f
                    )
                    onDrawBehind {
                        drawRect(color = Color(0xFFF6F7FA))
                        drawRect(brush = centerAura)
                    }
                }
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // ── 1. Top Header Bar: [ < Squircle ]  • Listening...  [ ⋮ Squircle ] ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Soft Squircle Back Button
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE2E6EF)),
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable {
                                stopVoiceRecognition()
                                onDismiss()
                            }
                            .testTag("voice_close_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Back",
                                tint = DeepInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Center Status Indicator: • Listening...
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isListening) DeepInk else Color(0xFF98A0B0)
                                )
                        )
                        Text(
                            text = when {
                                isHoldingMic -> "Listening (Hold)..."
                                isListening -> "Listening..."
                                else -> "Ready to listen"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            ),
                            color = DeepInk
                        )
                    }

                    // Right Soft Squircle Menu / Keyboard Toggle Button
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = if (showKeyboardInput) DeepInk else Color.White,
                        border = BorderStroke(1.dp, if (showKeyboardInput) DeepInk else Color(0xFFE2E6EF)),
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable {
                                showKeyboardInput = !showKeyboardInput
                            }
                            .testTag("voice_keyboard_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showKeyboardInput) Icons.Default.Keyboard else Icons.Default.MoreVert,
                                contentDescription = "Toggle Keyboard or Options",
                                tint = if (showKeyboardInput) Color.White else DeepInk,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ── 2. Upper-Center Badge `[✦ Your Assistant]` + Headline `"Hey, what can I do for\nyou today?"` ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE2E6EF)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                sampleIndex = (sampleIndex + 1) % samplePhrases.size
                                transcript = samplePhrases[sampleIndex]
                                manualDurationOverride = null
                                manualPriorityOverride = null
                                manualDateOffsetDays = null
                                manualCategoryOverride = null
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = DeepInk,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Your Assistant",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = DeepInk
                            )
                        }
                    }

                    Text(
                        text = when {
                            isHoldingMic -> "Keep holding while\nyou speak..."
                            isListening -> "Speak freely, I'm\nlistening to you..."
                            else -> "Hey, what can I do for\nyou today?"
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            lineHeight = 31.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = DeepInk,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ── 3. Centerpiece Pure White Circle with 5-Bar Soundwave (No Green) ──
                MonochromeSoundwaveAuraCircle(
                    isListening = isListening,
                    isHolding = isHoldingMic,
                    rmsLevel = rmsDb,
                    onTapOnce = { handleTapOnceToggle() },
                    onHoldStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        preferredMicMode = MicTriggerMode.HOLD_TO_TALK
                        ensurePermissionAndStart(fromHold = true)
                    },
                    onHoldRelease = {
                        if (isHoldingMic || isListening) {
                            stopVoiceRecognition()
                        }
                    },
                    modifier = Modifier.testTag("voice_orb_button")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ── 4. Clean White Dictation Preview & Interactive `#Tag` Card ──
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, Color(0xFFE2E6EF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 15.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        // Spoken Transcript Sentence
                        Text(
                            text = if (transcript.isBlank()) {
                                "“Solve math homework tomorrow it will take 1 hour and it is high priority.”"
                            } else {
                                transcript
                            },
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp
                            ),
                            color = DeepInk
                        )

                        // Parsed Clean Task Title + Time Summary
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(DeepInk)
                            )
                            Text(
                                text = "${baseParsed.cleanTitle.ifBlank { "Focus Task" }} • ${baseParsed.timeLabel}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = Color(0xFF6E7687),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Interactive Monochrome `#Hashtag` Metadata Pills
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            MonochromeHashtagChip(
                                tag = "#${effectivePriorityLabel.replace(" ", "")}",
                                isDark = effectivePriority == 3,
                                onClick = {
                                    manualPriorityOverride = when (effectivePriority) {
                                        3 -> 2
                                        2 -> 1
                                        else -> 3
                                    }
                                }
                            )

                            MonochromeHashtagChip(
                                tag = "#$effectiveCategory",
                                isDark = false,
                                onClick = {
                                    val cats = listOf("Study", "Work", "Health", "Personal")
                                    val idx = cats.indexOf(effectiveCategory)
                                    manualCategoryOverride = cats[(idx + 1) % cats.size]
                                }
                            )

                            MonochromeHashtagChip(
                                tag = "#${effectiveDateLabel.replace(" ", "")}",
                                isDark = false,
                                onClick = {
                                    val nextOffset = when (manualDateOffsetDays) {
                                        null -> 1L
                                        1L -> 2L
                                        2L -> 0L
                                        else -> 1L
                                    }
                                    manualDateOffsetDays = nextOffset
                                }
                            )

                            val durationTag = if (effectiveDuration >= 60 && effectiveDuration % 60 == 0) {
                                "#${effectiveDuration / 60}Hour"
                            } else {
                                "#${effectiveDuration}Min"
                            }
                            MonochromeHashtagChip(
                                tag = durationTag,
                                isDark = false,
                                onClick = {
                                    val presets = listOf(15, 30, 45, 60, 90, 120)
                                    val idx = presets.indexOf(effectiveDuration)
                                    manualDurationOverride = presets[(idx + 1) % presets.size]
                                }
                            )
                        }

                        // Optional Keyboard Input Field
                        AnimatedVisibility(
                            visible = showKeyboardInput,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            OutlinedTextField(
                                value = transcript,
                                onValueChange = {
                                    transcript = it
                                    manualDurationOverride = null
                                    manualPriorityOverride = null
                                    manualDateOffsetDays = null
                                    manualCategoryOverride = null
                                },
                                placeholder = {
                                    Text(
                                        "Type or edit your task...",
                                        color = Color(0xFF8C929E),
                                        fontSize = 13.sp
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                singleLine = false,
                                maxLines = 2,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = DeepInk,
                                    unfocusedTextColor = DeepInk,
                                    focusedBorderColor = DeepInk,
                                    unfocusedBorderColor = Color(0xFFE1E5EE),
                                    focusedContainerColor = Color(0xFFF6F7FB),
                                    unfocusedContainerColor = Color(0xFFF6F7FB)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("voice_text_input")
                            )
                        }

                        // Dual Action Row inside Card: Save Task & Start Focus Timer (White + Charcoal, No Green)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { submitDictatedTask(startTimerImmediately = false) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF3F5F9),
                                    contentColor = DeepInk
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("voice_schedule_task_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = DeepInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Save Task",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = DeepInk
                                )
                            }

                            Button(
                                onClick = { submitDictatedTask(startTimerImmediately = true) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepInk,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(42.dp)
                                    .testTag("voice_start_timer_now_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Start ${effectiveDuration}m Timer",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ── 5. Compact Dual-Mode Switcher Pill (`Tap Once Hands-Free` vs `Hold to Talk`) ──
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFECEFF6))
                        .border(1.dp, Color(0xFFE0E4EE), RoundedCornerShape(50))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isTapMode = preferredMicMode == MicTriggerMode.HANDS_FREE_TAP
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isTapMode) Color.White else Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                preferredMicMode = MicTriggerMode.HANDS_FREE_TAP
                                statusCaption = "Hands-free mode: Tap once to talk without touching"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = if (isTapMode) DeepInk else Color(0xFF7B8394),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Tap Once (Hands-Free)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = if (isTapMode) DeepInk else Color(0xFF7B8394)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (!isTapMode) Color.White else Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                preferredMicMode = MicTriggerMode.HOLD_TO_TALK
                                statusCaption = "Push-to-talk: Stay pressing on the mic while talking"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = if (!isTapMode) DeepInk else Color(0xFF7B8394),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Hold to Talk",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = if (!isTapMode) DeepInk else Color(0xFF7B8394)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ── 6. Bottom Bar: [ ✕ Squircle ]  [ White Soundwave Squircle ]  [ Send Paper-Plane Squircle ] ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Soft Squircle `✕` Button
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE2E6EF)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .clickable {
                                stopVoiceRecognition()
                                if (transcript.isNotBlank()) {
                                    transcript = ""
                                    manualDurationOverride = null
                                    manualPriorityOverride = null
                                    manualDateOffsetDays = null
                                    manualCategoryOverride = null
                                    showKeyboardInput = true
                                } else {
                                    onDismiss()
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear or Cancel",
                                tint = DeepInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Center Crisp White Squircle Mic Button (No Green)
                    DualModeBlackSquircleMicButton(
                        isListening = isListening,
                        isHolding = isHoldingMic,
                        rmsLevel = rmsDb,
                        onTapOnce = { handleTapOnceToggle() },
                        onHoldStart = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            preferredMicMode = MicTriggerMode.HOLD_TO_TALK
                            ensurePermissionAndStart(fromHold = true)
                        },
                        onHoldRelease = {
                            if (isHoldingMic || isListening) {
                                stopVoiceRecognition()
                            }
                        }
                    )

                    // Right Soft Squircle Paper-Plane Send Button
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE2E6EF)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .clickable {
                                submitDictatedTask(startTimerImmediately = false)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send Dictated Task",
                                tint = DeepInk,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dual-Mode Gesture Modifier:
 * - Quick tap (< 260ms): triggers `onTapOnce()` (Hands-Free toggle — talk without touching screen)
 * - Press & Hold (>= 260ms): triggers `onHoldStart()` immediately on hold threshold and `onHoldRelease()` when finger lifts!
 */
@Composable
private fun Modifier.dualMicGesture(
    onTapOnce: () -> Unit,
    onHoldStart: () -> Unit,
    onHoldRelease: () -> Unit
): Modifier {
    val currentOnTapOnce by rememberUpdatedState(onTapOnce)
    val currentOnHoldStart by rememberUpdatedState(onHoldStart)
    val currentOnHoldRelease by rememberUpdatedState(onHoldRelease)

    return this.pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            val downTime = System.currentTimeMillis()
            var holdStarted = false

            val upBeforeTimeout = withTimeoutOrNull(260L) {
                waitForUpOrCancellation()
            }

            if (upBeforeTimeout != null) {
                currentOnTapOnce()
            } else {
                holdStarted = true
                currentOnHoldStart()
                waitForUpOrCancellation()
                if (holdStarted && (System.currentTimeMillis() - downTime) >= 260L) {
                    currentOnHoldRelease()
                }
            }
        }
    }
}

/**
 * Centerpiece Pure White Circular Ring with 5-Bar Vertical Soundwave (Zero Green).
 */
@Composable
private fun MonochromeSoundwaveAuraCircle(
    isListening: Boolean,
    isHolding: Boolean,
    rmsLevel: Float,
    onTapOnce: () -> Unit,
    onHoldStart: () -> Unit,
    onHoldRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "monochromeAuraTransition")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 950 else 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "monochromeWavePhase"
    )

    val circleScale by animateFloatAsState(
        targetValue = when {
            isHolding -> 1.07f
            isListening -> 1.03f
            else -> 1f
        },
        animationSpec = tween(200),
        label = "circleScale"
    )

    Box(
        modifier = modifier
            .size(188.dp)
            .scale(circleScale)
            .dualMicGesture(
                onTapOnce = onTapOnce,
                onHoldStart = onHoldStart,
                onHoldRelease = onHoldRelease
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = size.minDimension / 2f
            val ringRadius = maxRadius * 0.70f

            // 1. Soft Outer Alabaster & Silver Halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFDDE2EE).copy(alpha = if (isListening) 0.55f else 0.30f),
                        Color(0xFFECEFF6).copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = center
            )

            // 2. Inner Pure White Disc inside the Ring
            drawCircle(
                color = Color.White,
                radius = ringRadius,
                center = center
            )

            // 3. Crisp Slate Outer Ring Border
            drawCircle(
                color = if (isListening) DeepInk else Color(0xFFDADFE9),
                radius = ringRadius,
                center = center,
                style = Stroke(width = if (isListening) 2.2.dp.toPx() else 1.5.dp.toPx())
            )
        }

        // 4. Center 5-Bar Vertical Soundwave Icon (`· | || | ·`)
        FiveBarSoundwaveIcon(
            color = DeepInk,
            isListening = isListening,
            rmsLevel = rmsLevel,
            phase = wavePhase,
            barWidth = 3.2.dp,
            barSpacing = 4.5.dp,
            maxBarHeight = 26.dp
        )
    }
}

/**
 * Bottom Center Crisp White Rounded Squircle Voice Button with DeepInk 5-Bar Soundwave Icon (No Green).
 */
@Composable
private fun DualModeBlackSquircleMicButton(
    isListening: Boolean,
    isHolding: Boolean,
    rmsLevel: Float,
    onTapOnce: () -> Unit,
    onHoldStart: () -> Unit,
    onHoldRelease: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bottomSquircleWave")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bottomSquirclePhase"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isHolding -> 1.10f
            isListening -> 1.04f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 180),
        label = "bottomMicScale"
    )

    Box(
        modifier = Modifier
            .size(60.dp)
            .scale(scale)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(18.dp),
                spotColor = Color.Black.copy(alpha = 0.14f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(
                width = 1.4.dp,
                color = if (isListening || isHolding) DeepInk else Color(0xFFDADFE9),
                shape = RoundedCornerShape(18.dp)
            )
            .dualMicGesture(
                onTapOnce = onTapOnce,
                onHoldStart = onHoldStart,
                onHoldRelease = onHoldRelease
            ),
        contentAlignment = Alignment.Center
    ) {
        FiveBarSoundwaveIcon(
            color = DeepInk,
            isListening = isListening || isHolding,
            rmsLevel = rmsLevel,
            phase = phase,
            barWidth = 2.6.dp,
            barSpacing = 3.6.dp,
            maxBarHeight = 20.dp
        )
    }
}

/**
 * 5-Bar Vertical Soundwave Mark (`· | || | ·`)
 */
@Composable
private fun FiveBarSoundwaveIcon(
    color: Color,
    isListening: Boolean,
    rmsLevel: Float,
    phase: Float,
    barWidth: Dp,
    barSpacing: Dp,
    maxBarHeight: Dp
) {
    val baseFractions = remember { listOf(0.28f, 0.62f, 1.0f, 0.62f, 0.28f) }
    val boost = if (isListening) (0.22f + (rmsLevel / 28f)).coerceIn(0.18f, 0.55f) else 0f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(barSpacing)
    ) {
        baseFractions.forEachIndexed { idx, baseFrac ->
            val dynamicFrac = if (isListening) {
                val wave = abs(sin(phase + idx * 0.85f)) * boost
                (baseFrac * 0.75f + wave).coerceIn(0.22f, 1.0f)
            } else {
                baseFrac
            }
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(maxBarHeight * dynamicFrac)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
private fun MonochromeHashtagChip(
    tag: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isDark) DeepInk else Color(0xFFF3F5F9),
        border = BorderStroke(1.dp, if (isDark) DeepInk else Color(0xFFE1E5EE)),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
    ) {
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            ),
            color = if (isDark) Color.White else DeepInk,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
        )
    }
}

