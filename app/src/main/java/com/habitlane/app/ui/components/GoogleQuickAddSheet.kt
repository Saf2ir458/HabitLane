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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.WarmSunsetOrange
import kotlinx.coroutines.delay

/**
 * Google-Grade "Quick Add" Bottom Sheet (Google Tasks Style):
 * - Soft input field with automatic keyboard focus: "New task or block..."
 * - Row of compact horizontal pill chips: [⏱️ 15m/30m/60m/90m] [⭐ Priority]
 * - Circular Indigo Save button that lights up when text is entered.
 * - Adapts seamlessly to both Dark Mode and Light Mode.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleQuickAddSheet(
    onDismiss: () -> Unit,
    onSaveTask: (title: String, durationMinutes: Int, priority: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var title by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableIntStateOf(15) }
    var selectedPriority by remember { mutableIntStateOf(2) } // Medium default

    val durationPresets = listOf(15, 30, 60, 90)
    val priorityPresets = listOf(
        1 to "Low",
        2 to "Medium",
        3 to "High"
    )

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
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Full-width Soft Input Field (Google Tasks Style - Zero-Friction Scribble)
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
                cursorBrush = SolidColor(WarmSunsetOrange),
                singleLine = true,
                maxLines = 1,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        if (title.isNotBlank()) {
                            onSaveTask(title.trim(), selectedDuration, selectedPriority)
                            onDismiss()
                        }
                    }
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (title.isEmpty()) {
                            Text(
                                text = "Quick scribble a task (e.g. Buy milk)...",
                                color = extendedColors.textTertiary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                        innerTextField()
                    }
                }
            )

            // Horizontal Pill Chips (Google Tasks Style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                Text(
                    text = "Today • Auto-scheduled",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.textSecondary,
                    fontSize = 12.sp
                )

                // Clean Circular Sunset-Orange Save Button
                val isEnabled = title.isNotBlank()
                val saveBgColor by animateColorAsState(
                    targetValue = if (isEnabled) WarmSunsetOrange else extendedColors.pillBackground,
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
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(saveBgColor)
                        .clickable(
                            enabled = isEnabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 24.dp, color = Color.White)
                        ) {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            if (isEnabled) {
                                onSaveTask(title.trim(), selectedDuration, selectedPriority)
                                onDismiss()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Save Task",
                        tint = iconColor,
                        modifier = Modifier.size(22.dp)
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
    val chipBg = if (isSelected) WarmSunsetOrange.copy(alpha = 0.16f) else extendedColors.pillBackground
    val textColor = if (isSelected) WarmSunsetOrange else extendedColors.textSecondary

    Surface(
        shape = CircleShape,
        color = chipBg,
        border = BorderStroke(
            0.8.dp,
            if (isSelected) WarmSunsetOrange.copy(alpha = 0.45f) else extendedColors.divider
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = WarmSunsetOrange)
            ) { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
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
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                fontSize = 11.5.sp
            )
        }
    }
}
