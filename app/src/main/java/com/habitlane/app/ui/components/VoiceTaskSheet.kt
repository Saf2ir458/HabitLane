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
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.habitlane.app.domain.usecase.VoiceTaskParser
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.CoralRose
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Full-Screen Voice Recorder & Natural Language Task Studio modeled directly after `image_f0be4d39.png`:
 * - Clean light-mode airy canvas with `<` Back, `"Voice Recorder"` title, and `✕` Close buttons
 * - Centered bold headline: `"Record your thoughts\nin one tap"`
 * - 3D Glossy Luminous Sphere Orb with multi-layered glowing fluid sine-wave ribbons inside
 * - Live centered spoken transcript + automatic natural-language translation into a structured task
 *   (e.g. "Solve math homework tomorrow it will take 1 hour and it is high priority")
 * - Bottom control bar with Left (`⇄` Switch/Keyboard), Center Halo Mic Button, and Right (`🗑️` Clear)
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
    var showKeyboardInput by remember { mutableStateOf(false) }
    var rmsDb by remember { mutableFloatStateOf(0f) }
    var statusCaption by remember {
        mutableStateOf("Tap the orb or microphone to speak your task")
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

    // Android SpeechRecognizer setup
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
                statusCaption = "Listening... speak naturally"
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
                rmsDb = 0f
                statusCaption = "Translated into a structured task"
            }

            override fun onError(error: Int) {
                isListening = false
                rmsDb = 0f
                statusCaption = "Tap mic to try again or edit below"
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
                rmsDb = 0f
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

    fun startVoiceRecognition() {
        if (speechRecognizer == null) {
            // Fallback cycle sample if device lacks speech engine
            sampleIndex = (sampleIndex + 1) % samplePhrases.size
            transcript = samplePhrases[sampleIndex]
            statusCaption = "Voice simulated (Device speech service unavailable)"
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
        }.onFailure {
            isListening = false
            statusCaption = "Use keyboard or sample phrase below"
        }
    }

    fun stopVoiceRecognition() {
        runCatching {
            speechRecognizer?.stopListening()
        }
        isListening = false
        rmsDb = 0f
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVoiceRecognition()
        } else {
            showKeyboardInput = true
            statusCaption = "Microphone permission declined — type or tap a phrase below"
        }
    }

    fun toggleListening() {
        if (isListening) {
            stopVoiceRecognition()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                startVoiceRecognition()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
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
                .drawWithCache {
                    // Clean pastel-alabaster gradient matching image_f0be4d39.png with warm orange top aura
                    val bgBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFEFE6),
                            Color(0xFFF7F6FA),
                            Color(0xFFF3F4F8)
                        )
                    )
                    onDrawBehind {
                        drawRect(brush = bgBrush)
                    }
                }
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // ── 1. Top Header Bar (`<` Back | "Voice Recorder" | `✕` Close — Exact match to image_f0be4d39.png) ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable {
                                stopVoiceRecognition()
                                onDismiss()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Back",
                                tint = DeepInk,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Text(
                        text = "Voice Recorder",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        ),
                        color = DeepInk
                    )

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable {
                                stopVoiceRecognition()
                                onDismiss()
                            }
                            .testTag("voice_close_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = DeepInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ── 2. Centered Headline ("Record your thoughts in one tap" — Exact match to image_f0be4d39.png) ──
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isListening) "Listening to your\ntask in real time..." else "Record your thoughts\nin one tap",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            lineHeight = 31.sp,
                            letterSpacing = (-0.4).sp
                        ),
                        color = DeepInk,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = statusCaption,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp
                        ),
                        color = TextMutedSlate,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // ── 3. Centerpiece 3D Luminous Sphere Orb with Fluid Wave Ribbons (Exact match to image_f0be4d39.png) ──
                LuminousWaveSphereOrb(
                    isListening = isListening,
                    rmsLevel = rmsDb,
                    onClick = { toggleListening() },
                    modifier = Modifier.testTag("voice_orb_button")
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ── 4. Live Spoken Transcript Text + Optional Keyboard Input ──
                Text(
                    text = if (transcript.isBlank()) {
                        "“Say e.g. Solve math homework tomorrow it will take 1 hour and it is high priority”"
                    } else {
                        transcript
                    },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 27.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    color = if (transcript.isBlank()) TextMutedSlate else DeepInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )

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
                                "e.g. Solve math homework tomorrow it will take 1 hour high priority",
                                color = TextMutedSlate,
                                fontSize = 13.sp
                            )
                        },
                        shape = RoundedCornerShape(18.dp),
                        singleLine = false,
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DeepInk,
                            unfocusedTextColor = DeepInk,
                            focusedBorderColor = WarmSunsetOrange,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .testTag("voice_text_input")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ── 5. Auto-Translated Task Preview Card + One-Tap Action Buttons ──
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(0.8.dp, Color(0xFFECEFF5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AUTO-TRANSLATED TASK",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 0.8.sp
                                ),
                                color = WarmSunsetOrange
                            )
                            Text(
                                text = "Tap any chip to adjust",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = TextMutedSlate
                            )
                        }

                        Text(
                            text = baseParsed.cleanTitle.ifBlank { "New Focus Task" },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            ),
                            color = DeepInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Interactive Extracted Attribute Pills
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Date Pill
                            VoiceParsedChip(
                                icon = Icons.Default.CalendarToday,
                                label = effectiveDateLabel,
                                tint = WarmSunsetOrange,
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

                            // Time Pill
                            VoiceParsedChip(
                                icon = Icons.Default.Schedule,
                                label = baseParsed.timeLabel,
                                tint = Color(0xFF2563EB),
                                onClick = {}
                            )

                            // Duration Pill
                            val durationDisplay = if (effectiveDuration >= 60 && effectiveDuration % 60 == 0) {
                                "${effectiveDuration / 60} hr (${effectiveDuration}m)"
                            } else {
                                "$effectiveDuration min"
                            }
                            VoiceParsedChip(
                                icon = Icons.Default.Timer,
                                label = durationDisplay,
                                tint = VividEmerald,
                                onClick = {
                                    val presets = listOf(15, 30, 45, 60, 90, 120)
                                    val idx = presets.indexOf(effectiveDuration)
                                    manualDurationOverride = presets[(idx + 1) % presets.size]
                                }
                            )

                            // Priority Pill
                            val priorityColor = when (effectivePriority) {
                                3 -> CoralRose
                                1 -> VividEmerald
                                else -> AmberGold
                            }
                            VoiceParsedChip(
                                icon = Icons.Default.Flag,
                                label = effectivePriorityLabel,
                                tint = priorityColor,
                                onClick = {
                                    manualPriorityOverride = when (effectivePriority) {
                                        3 -> 2
                                        2 -> 1
                                        else -> 3
                                    }
                                }
                            )

                            // Category Pill
                            VoiceParsedChip(
                                icon = Icons.Default.FolderSpecial,
                                label = effectiveCategory,
                                tint = WarmSunsetOrange,
                                onClick = {
                                    val cats = listOf("Study", "Work", "Health", "Personal")
                                    val idx = cats.indexOf(effectiveCategory)
                                    manualCategoryOverride = cats[(idx + 1) % cats.size]
                                }
                            )
                        }

                        // Dual Action Buttons: [Save Task] and [▷ Start Timer]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    stopVoiceRecognition()
                                    onCreateVoiceTask(
                                        baseParsed.cleanTitle.ifBlank { "Focus Task" },
                                        effectiveDate,
                                        baseParsed.scheduledHour,
                                        baseParsed.scheduledMinute,
                                        effectiveDuration,
                                        effectivePriority,
                                        effectiveCategory,
                                        false
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepInk,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("voice_schedule_task_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Save Task",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Button(
                                onClick = {
                                    stopVoiceRecognition()
                                    onCreateVoiceTask(
                                        baseParsed.cleanTitle.ifBlank { "Focus Task" },
                                        effectiveDate,
                                        baseParsed.scheduledHour,
                                        baseParsed.scheduledMinute,
                                        effectiveDuration,
                                        effectivePriority,
                                        effectiveCategory,
                                        true
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmSunsetOrange,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(46.dp)
                                    .testTag("voice_start_timer_now_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Start ${effectiveDuration}m Timer",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── 6. Bottom Control Bar (Exact match to `image_f0be4d39.png`: [⇄]  [( 🎙️ )]  [🗑️]) ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left White Circle Button: Cycle Sample / Toggle Keyboard (`⇄`)
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (!showKeyboardInput) {
                                    showKeyboardInput = true
                                } else {
                                    sampleIndex = (sampleIndex + 1) % samplePhrases.size
                                    transcript = samplePhrases[sampleIndex]
                                    manualDurationOverride = null
                                    manualPriorityOverride = null
                                    manualDateOffsetDays = null
                                    manualCategoryOverride = null
                                }
                            }
                            .testTag("voice_keyboard_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Switch Phrase or Keyboard",
                                tint = DeepInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Center Halo + Gradient Mic Button (Exact match to image_f0be4d39.png)
                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .clip(CircleShape)
                            .background(WarmSunsetOrange.copy(alpha = if (isListening) 0.26f else 0.16f))
                            .clickable { toggleListening() },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .shadow(8.dp, CircleShape, spotColor = WarmSunsetOrange)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = if (isListening) {
                                            listOf(CoralRose, WarmSunsetOrange)
                                        } else {
                                            listOf( Color(0xFFFF854D), WarmSunsetOrange)
                                        }
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Record Voice Task",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Right White Circle Button: Clear / Reset (`🗑️`)
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable {
                                stopVoiceRecognition()
                                transcript = ""
                                manualDurationOverride = null
                                manualPriorityOverride = null
                                manualDateOffsetDays = null
                                manualCategoryOverride = null
                                showKeyboardInput = true
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Clear Transcript",
                                tint = DeepInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3D Glossy Sphere Orb with Multi-Layered Fluid Glowing Sine-Wave Ribbons inside
 * (Modeled directly after the central sphere in `image_f0be4d39.png`, styled with
 * luminous Sunset Orange, Coral Rose, Amber Gold, and a bright white glowing core).
 */
@Composable
private fun LuminousWaveSphereOrb(
    isListening: Boolean,
    rmsLevel: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sphereWaveAnimation")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 1400 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val secondaryPhase by infiniteTransition.animateFloat(
        initialValue = (2f * PI).toFloat(),
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 1900 else 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "secondaryWavePhase"
    )

    val amplitudeBoost = if (isListening) {
        (1.15f + (rmsLevel / 10f)).coerceIn(1.1f, 2.1f)
    } else {
        0.85f
    }

    Box(
        modifier = modifier
            .size(216.dp)
            .shadow(
                elevation = 24.dp,
                shape = CircleShape,
                ambientColor = WarmSunsetOrange.copy(alpha = 0.45f),
                spotColor = WarmSunsetOrange.copy(alpha = 0.55f)
            )
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            val sphereClip = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
            }

            clipPath(sphereClip) {
                // 1. Deep 3D Sphere Base Gradient
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF8F52),
                            WarmSunsetOrange,
                            Color(0xFFD9460F),
                            Color(0xFF9A2B05)
                        ),
                        center = Offset(size.width * 0.45f, size.height * 0.38f),
                        radius = radius * 1.15f
                    ),
                    radius = radius,
                    center = center
                )

                // 2. Soft Center Horizontal Glow Aura behind the wave ribbons
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                             Color(0xFFFFC299).copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 0.78f
                    ),
                    radius = radius * 0.8f,
                    center = center
                )

                // 3. Multi-layered Fluid Sine-Wave Ribbons across the equator of the sphere
                val steps = 80
                val midY = size.height / 2f

                val ribbonConfigs = listOf(
                    // (freq, ampFraction, phaseOffset, color, fillAlpha)
                    RibbonWaveSpec(2.2f, 0.24f * amplitudeBoost, phase, Color(0xFFFFD1B3), 0.34f),
                    RibbonWaveSpec(3.0f, 0.20f * amplitudeBoost, secondaryPhase + 0.8f, Color(0xFFFFA375), 0.42f),
                    RibbonWaveSpec(1.8f, 0.16f * amplitudeBoost, phase * 1.3f + 1.7f, Color.White, 0.55f),
                    RibbonWaveSpec(3.6f, 0.12f * amplitudeBoost, secondaryPhase * 1.2f, Color.White, 0.85f)
                )

                ribbonConfigs.forEach { spec ->
                    val wavePath = Path()
                    val mirrorPath = Path()

                    for (i in 0..steps) {
                        val t = i.toFloat() / steps.toFloat()
                        val x = t * size.width
                        // Gaussian envelope so the wave tapers smoothly at the left and right edges of the sphere
                        val normX = (t - 0.5f) * 2f
                        val envelope = exp(-2.6f * normX.pow(2))
                        val angle = t * spec.frequency * (2f * PI).toFloat() + spec.phaseOffset
                        val dy = sin(angle) * (radius * spec.amplitudeFraction) * envelope

                        val yTop = midY + dy
                        val yBot = midY - dy * 0.65f

                        if (i == 0) {
                            wavePath.moveTo(x, midY)
                            wavePath.lineTo(x, yTop)
                            mirrorPath.moveTo(x, yTop)
                        } else {
                            wavePath.lineTo(x, yTop)
                            mirrorPath.lineTo(x, yTop)
                        }
                        if (i == steps) {
                            // Close ribbon back along the mirrored lower curve
                            for (j in steps downTo 0) {
                                val tj = j.toFloat() / steps.toFloat()
                                val xj = tj * size.width
                                val normXj = (tj - 0.5f) * 2f
                                val envJ = exp(-2.6f * normXj.pow(2))
                                val angJ = tj * spec.frequency * (2f * PI).toFloat() + spec.phaseOffset
                                val dyJ = sin(angJ + 0.6f) * (radius * spec.amplitudeFraction * 0.7f) * envJ
                                wavePath.lineTo(xj, midY - dyJ)
                            }
                            wavePath.close()
                        }
                    }

                    drawPath(
                        path = wavePath,
                        color = spec.color.copy(alpha = spec.fillAlpha)
                    )
                    drawPath(
                        path = mirrorPath,
                        color = Color.White.copy(alpha = (spec.fillAlpha + 0.25f).coerceAtMost(0.95f)),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // 4. Bright White Core Glow in the very center of the wave
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.92f),
                            Color.White.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 0.42f
                    ),
                    radius = radius * 0.42f,
                    center = center
                )

                // 5. 3D Glassy Top Specular Highlight & Outer Rim Shine
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.38f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.36f, size.height * 0.2f),
                        radius = radius * 0.6f
                    ),
                    radius = radius * 0.6f,
                    center = Offset(size.width * 0.36f, size.height * 0.2f)
                )

                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.28f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    radius = radius - 1.5.dp.toPx(),
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }
    }
}

private data class RibbonWaveSpec(
    val frequency: Float,
    val amplitudeFraction: Float,
    val phaseOffset: Float,
    val color: Color,
    val fillAlpha: Float
)

@Composable
private fun VoiceParsedChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.1f),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.32f)),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                ),
                color = DeepInk
            )
        }
    }
}
