package com.habitlane.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Google-Grade "Quick Add" Bottom Sheet:
 * - Enter task description with auto-focus
 * - Pick date (Today, Tomorrow, or any day!)
 * - Pick time preset (9am, 12pm, 3pm, 6pm, or anytime)
 * - Duration & Priority chips
 * - Save button
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleQuickAddSheet(
    onDismiss: () -> Unit,
    initialDate: LocalDate = LocalDate.now(),
    onSaveTask: (title: String, durationMinutes: Int, priority: Int) -> Unit = { _, _, _ -> },
    onSaveTaskWithDateTime: ((title: String, durationMinutes: Int, priority: Int, date: LocalDate, hour: Int?, minute: Int?) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var title by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(initialDate) }
    var selectedHour by remember { mutableStateOf<Int?>(9) }
    var selectedMinute by remember { mutableStateOf<Int?>(0) }
    var selectedDuration by remember { mutableIntStateOf(15) }
    var selectedPriority by remember { mutableIntStateOf(2) } // Medium default

    val durationPresets = listOf(15, 30, 60, 90)
    val priorityPresets = listOf(
        1 to "Low",
        2 to "Medium",
        3 to "High"
    )

    fun submit() {
        keyboardController?.hide()
        focusManager.clearFocus()
        if (title.isNotBlank()) {
            if (onSaveTaskWithDateTime != null) {
                onSaveTaskWithDateTime(title.trim(), selectedDuration, selectedPriority, selectedDate, selectedHour, selectedMinute)
            } else {
                onSaveTask(title.trim(), selectedDuration, selectedPriority)
            }
            onDismiss()
        }
    }

    LaunchedEffect(Unit) {
        delay(150)
        focusRequester.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(extendedColors.textTertiary.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Task text input
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                textStyle = TextStyle(
                    color = extendedColors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 24.sp
                ),
                cursorBrush = SolidColor(ElectricIndigo),
                singleLine = true,
                maxLines = 1,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                decorationBox = { innerTextField ->
                    Box {
                        if (title.isEmpty()) {
                            Text(
                                text = "What do you want to accomplish?",
                                color = extendedColors.textTertiary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                        innerTextField()
                    }
                }
            )

            // Date Selection Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isToday = selectedDate == LocalDate.now()
                val isTomorrow = selectedDate == LocalDate.now().plusDays(1)

                GooglePillChip(
                    text = "Today",
                    icon = Icons.Default.CalendarMonth,
                    isSelected = isToday,
                    onClick = { selectedDate = LocalDate.now() }
                )

                GooglePillChip(
                    text = "Tomorrow",
                    icon = Icons.Default.CalendarMonth,
                    isSelected = isTomorrow,
                    onClick = { selectedDate = LocalDate.now().plusDays(1) }
                )

                // Date Stepper Pill
                Surface(
                    shape = CircleShape,
                    color = if (!isToday && !isTomorrow) ElectricIndigo.copy(alpha = 0.16f) else extendedColors.pillBackground,
                    border = BorderStroke(0.5.dp, if (!isToday && !isTomorrow) ElectricIndigo else extendedColors.divider)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { selectedDate = selectedDate.minusDays(1) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Prev Day", tint = extendedColors.textSecondary, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d")),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (!isToday && !isTomorrow) ElectricIndigo else extendedColors.textPrimary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = { selectedDate = selectedDate.plusDays(1) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Next Day", tint = extendedColors.textSecondary, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                // Time Presets
                val isMorning = selectedHour == 9 && selectedMinute == 0
                GooglePillChip(
                    text = "9:00 AM",
                    icon = Icons.Default.Schedule,
                    isSelected = isMorning,
                    onClick = { selectedHour = 9; selectedMinute = 0 }
                )

                val isNoon = selectedHour == 12 && selectedMinute == 0
                GooglePillChip(
                    text = "12:00 PM",
                    icon = Icons.Default.Schedule,
                    isSelected = isNoon,
                    onClick = { selectedHour = 12; selectedMinute = 0 }
                )

                val isAfternoon = selectedHour == 15 && selectedMinute == 0
                GooglePillChip(
                    text = "3:00 PM",
                    icon = Icons.Default.Schedule,
                    isSelected = isAfternoon,
                    onClick = { selectedHour = 15; selectedMinute = 0 }
                )

                val isEvening = selectedHour == 18 && selectedMinute == 0
                GooglePillChip(
                    text = "6:00 PM",
                    icon = Icons.Default.Schedule,
                    isSelected = isEvening,
                    onClick = { selectedHour = 18; selectedMinute = 0 }
                )

                // Duration Chips
                durationPresets.forEach { dur ->
                    val isSelected = selectedDuration == dur
                    GooglePillChip(
                        text = "${dur}m",
                        icon = Icons.Default.Schedule,
                        isSelected = isSelected,
                        onClick = { selectedDuration = dur }
                    )
                }

                // Priority Chips
                priorityPresets.forEach { (prio, label) ->
                    val isSelected = selectedPriority == prio
                    GooglePillChip(
                        text = label,
                        icon = Icons.Default.Star,
                        isSelected = isSelected,
                        onClick = { selectedPriority = prio }
                    )
                }
            }

            // Bottom Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val formattedDate = when (selectedDate) {
                    LocalDate.now() -> "Today"
                    LocalDate.now().plusDays(1) -> "Tomorrow"
                    else -> selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))
                }
                val timeStr = if (selectedHour != null) {
                    val hour12 = if (selectedHour!! % 12 == 0) 12 else selectedHour!! % 12
                    val ampm = if (selectedHour!! < 12) "AM" else "PM"
                    String.format(" at %d:%02d %s", hour12, selectedMinute ?: 0, ampm)
                } else ""

                Text(
                    text = "$formattedDate$timeStr • ${selectedDuration}m",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.textSecondary,
                    fontSize = 12.sp
                )

                // Clean Circular Save Button
                val isEnabled = title.isNotBlank()
                val saveBgColor by animateColorAsState(
                    targetValue = if (isEnabled) ElectricIndigo else extendedColors.pillBackground,
                    animationSpec = tween(durationMillis = 150),
                    label = "saveBtnBg"
                )
                val iconColor by animateColorAsState(
                    targetValue = if (isEnabled) Color.White else extendedColors.textTertiary,
                    animationSpec = tween(durationMillis = 150),
                    label = "saveBtnIcon"
                )

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(saveBgColor)
                        .clickable(
                            enabled = isEnabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 22.dp, color = Color.White)
                        ) {
                            submit()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Save Task",
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GooglePillChip(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val chipBg = if (isSelected) ElectricIndigo.copy(alpha = 0.16f) else extendedColors.pillBackground
    val textColor = if (isSelected) ElectricIndigo else extendedColors.textSecondary

    Surface(
        shape = CircleShape,
        color = chipBg,
        border = BorderStroke(
            0.5.dp,
            if (isSelected) ElectricIndigo.copy(alpha = 0.4f) else extendedColors.divider
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = ElectricIndigo)
            ) { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = textColor,
                fontSize = 11.sp
            )
        }
    }
}
