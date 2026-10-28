package com.habitlane.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.AmberGold
import com.habitlane.app.ui.theme.CleanCyan
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.PinchCoralAccent
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddMenuSheet(
    onDismiss: () -> Unit,
    onSelectTask: () -> Unit,
    onSelectTimeBlock: () -> Unit,
    onSelectRoutine: () -> Unit,
    onSelectHabit: (() -> Unit)? = null,
    onSelectMedication: (() -> Unit)? = null,
    onSelectVoiceTask: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD6DBE6))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Quick Create",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            letterSpacing = (-0.4).sp
                        ),
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Add to your daily timeline, routines, or care log",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF3F5F9),
                    border = BorderStroke(1.dp, Color(0xFFE5E8F0)),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onDismiss() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = DeepInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // 1. Featured Voice AI Task Hero Card — Crisp White Button & Surface (Zero Green)
            if (onSelectVoiceTask != null) {
                val voiceInteractionSource = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.2.dp, Color(0xFFE2E6EF)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .springPressScale(interactionSource = voiceInteractionSource, pressedScale = 0.97f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(
                            interactionSource = voiceInteractionSource,
                            indication = ripple(color = DeepInk)
                        ) {
                            onDismiss()
                            onSelectVoiceTask()
                        }
                        .testTag("quick_add_voice_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Pure White Circular Voice Mic Button with Crisp Border (No Green)
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .shadow(
                                        elevation = 3.dp,
                                        shape = CircleShape,
                                        ambientColor = DeepInk.copy(alpha = 0.10f),
                                        spotColor = DeepInk.copy(alpha = 0.14f)
                                    )
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(BorderStroke(1.dp, Color(0xFFDCE1EC)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice AI Task",
                                    tint = DeepInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Voice AI Task",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        ),
                                        color = DeepInk
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFF3F5F9),
                                        border = BorderStroke(1.dp, Color(0xFFE3E7F0))
                                    ) {
                                        Text(
                                            text = "FASTEST",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 9.5.sp
                                            ),
                                            color = DeepInk,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Say \"Study calculus tomorrow 45m high priority\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMutedSlate,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = DeepInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. 2x2 Tactile Grid for Core Actions (New Task, New Routine, Time Block, Daily Habit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAddGridTile(
                    title = "New Task",
                    subtitle = "Checklist + timer & XP",
                    icon = Icons.Default.Checklist,
                    accentColor = PinchCoralAccent,
                    onClick = {
                        onDismiss()
                        onSelectTask()
                    },
                    modifier = Modifier.weight(1f)
                )

                QuickAddGridTile(
                    title = "New Routine",
                    subtitle = "Multi-step guided flow",
                    icon = Icons.Default.Repeat,
                    accentColor = VividEmerald,
                    onClick = {
                        onDismiss()
                        onSelectRoutine()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAddGridTile(
                    title = "Time Block",
                    subtitle = "Lock calendar window",
                    icon = Icons.Default.Schedule,
                    accentColor = CleanCyan,
                    onClick = {
                        onDismiss()
                        onSelectTimeBlock()
                    },
                    modifier = Modifier.weight(1f)
                )

                if (onSelectHabit != null) {
                    QuickAddGridTile(
                        title = "Daily Habit",
                        subtitle = "Build daily streak",
                        icon = Icons.Default.LocalFireDepartment,
                        accentColor = AmberGold,
                        onClick = {
                            onDismiss()
                            onSelectHabit()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Full-width Medication or Supplement Card
            if (onSelectMedication != null) {
                QuickAddOptionCard(
                    title = "Medication or Supplement",
                    subtitle = "Dosage, meal guidance (e.g. After breakfast) & exact dose alarms",
                    icon = Icons.Default.Medication,
                    accentColor = PinchCoralAccent,
                    onClick = {
                        onDismiss()
                        onSelectMedication()
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickAddGridTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileInteractionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .springPressScale(interactionSource = tileInteractionSource, pressedScale = 0.96f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = tileInteractionSource,
                indication = ripple(color = accentColor)
            ) { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFF6F7FB),
        border = BorderStroke(1.dp, Color(0xFFE5E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Crisp White Circular '+' Badge (fixes the solid black circle bug)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(BorderStroke(1.dp, Color(0xFFE1E5EE)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add $title",
                        tint = DeepInk,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp
                    ),
                    color = DeepInk
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = TextMutedSlate,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun QuickAddOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    val cardInteractionSource = remember { MutableInteractionSource() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .springPressScale(interactionSource = cardInteractionSource, pressedScale = 0.97f)
            .clickable(
                interactionSource = cardInteractionSource,
                indication = ripple(color = accentColor)
            ) { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F7FB)),
        border = BorderStroke(1.dp, Color(0xFFE5E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        ),
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextMutedSlate,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private data class HabitQuickTemplate(
    val title: String,
    val frequency: String,
    val colorHex: String,
    val timeWindow: String
)

private val defaultHabitTemplates = listOf(
    HabitQuickTemplate("10m Meditation", "DAILY", "#F07855", "Morning"),
    HabitQuickTemplate("Drink 2L Water", "DAILY", "#38BDF8", "Anytime"),
    HabitQuickTemplate("Read 15 Pages", "DAILY", "#10B981", "Evening"),
    HabitQuickTemplate("Morning Walk", "DAILY", "#F59E0B", "Morning"),
    HabitQuickTemplate("Evening Stretch", "DAILY", "#8B5CF6", "Evening"),
    HabitQuickTemplate("Zero Sugar Day", "WEEKDAYS", "#F43F5E", "Anytime")
)

/**
 * Editorial Light-Mode Bottom Sheet for creating a new Habit, replacing the basic AlertDialog.
 * Includes 1-tap starter templates, interactive Frequency cards, Time-of-Day pills,
 * and curated accent color swatches.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateHabitSheet(
    onDismiss: () -> Unit,
    onConfirm: (title: String, frequency: String, colorHex: String, iconName: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var selectedFrequency by remember { mutableStateOf("DAILY") }
    var selectedTimeWindow by remember { mutableStateOf("Morning") }
    var selectedColor by remember { mutableStateOf("#F07855") }

    val frequencies = listOf(
        Triple("DAILY", "Every Day", "Build an unbreakable daily streak"),
        Triple("WEEKDAYS", "Weekdays", "Mon – Fri focused consistency"),
        Triple("WEEKLY", "Weekly", "Flexible weekly milestone")
    )
    val timeWindows = listOf("Morning", "Afternoon", "Evening", "Anytime")
    val colors = listOf(
        "#F07855" to "Coral",
        "#10B981" to "Emerald",
        "#38BDF8" to "Sky",
        "#F59E0B" to "Amber",
        "#8B5CF6" to "Violet",
        "#F43F5E" to "Rose",
        "#1F2229" to "Obsidian"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD6DBE6))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val parsedAccent = remember(selectedColor) {
                        runCatching { Color(android.graphics.Color.parseColor(selectedColor)) }
                            .getOrDefault(PinchCoralAccent)
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(parsedAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = parsedAccent,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "New Daily Habit",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                letterSpacing = (-0.35).sp
                            ),
                            color = DeepInk
                        )
                        Text(
                            text = "Small rituals compounded every day",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF3F5F9),
                    border = BorderStroke(1.dp, Color(0xFFE5E8F0)),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onDismiss() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = DeepInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. Quick-Pick Starter Templates Strip
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PinchCoralAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "POPULAR HABIT TEMPLATES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = TextMutedSlate
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    defaultHabitTemplates.forEach { template ->
                        val isTemplateSelected = title.equals(template.title, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isTemplateSelected) DeepInk else Color(0xFFF4F6FA),
                            border = BorderStroke(
                                1.dp,
                                if (isTemplateSelected) DeepInk else Color(0xFFE3E7F0)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    title = template.title
                                    selectedFrequency = template.frequency
                                    selectedColor = template.colorHex
                                    selectedTimeWindow = template.timeWindow
                                }
                        ) {
                            Text(
                                text = template.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = if (isTemplateSelected) Color.White else DeepInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // 3. Habit Name Input Field
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "HABIT NAME",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = TextMutedSlate
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = {
                        Text(
                            "e.g. 10m Mindfulness or Drink 2L Water",
                            color = TextMutedSlate
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = DeepInk,
                        unfocusedTextColor = DeepInk,
                        focusedBorderColor = DeepInk,
                        unfocusedBorderColor = Color(0xFFE1E5EE),
                        focusedContainerColor = Color(0xFFF8F9FC),
                        unfocusedContainerColor = Color(0xFFF8F9FC)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_title_input")
                )
            }

            // 4. Cadence / Frequency Cards
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "REPEAT CADENCE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = TextMutedSlate
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    frequencies.forEach { (freqKey, freqLabel, _) ->
                        val isSelected = selectedFrequency == freqKey
                        val bg by animateColorAsState(
                            targetValue = if (isSelected) DeepInk else Color(0xFFF5F7FB),
                            animationSpec = tween(160, easing = FastOutSlowInEasing),
                            label = "freqBg"
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) DeepInk else Color(0xFFE2E6EF)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedFrequency = freqKey }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = freqLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = if (isSelected) Color.White else DeepInk
                                )
                                Text(
                                    text = freqKey,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (isSelected) Color.White.copy(alpha = 0.72f) else TextMutedSlate
                                )
                            }
                        }
                    }
                }
            }

            // 5. Time of Day Preference Pills
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = TextMutedSlate,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "PREFERRED TIME OF DAY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = TextMutedSlate
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    timeWindows.forEach { window ->
                        val isSelected = selectedTimeWindow == window
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) Color(0xFFECEFF6) else Color(0xFFF7F8FC),
                            border = BorderStroke(
                                1.2.dp,
                                if (isSelected) DeepInk else Color(0xFFE4E7F0)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedTimeWindow = window }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = window,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (isSelected) DeepInk else TextMutedSlate
                                )
                            }
                        }
                    }
                }
            }

            // 6. Curated Accent Color Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ACCENT COLOR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = TextMutedSlate
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colors.forEach { (hex, label) ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = selectedColor == hex
                        val swatchScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.12f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "swatchScale"
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .graphicsLayer {
                                    scaleX = swatchScale
                                    scaleY = swatchScale
                                }
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    BorderStroke(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) DeepInk else Color.Black.copy(alpha = 0.08f)
                                    ),
                                    CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = label,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 7. Primary Submit Button with Explicit White Text
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isNotEmpty()) {
                        onConfirm(cleanTitle, selectedFrequency, selectedColor, "check")
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepInk,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFE3E6EE),
                    disabledContentColor = TextMutedSlate
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_create_habit_button")
            ) {
                Text(
                    text = "Create Daily Habit",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = if (title.isNotBlank()) Color.White else TextMutedSlate
                )
            }
        }
    }
}
