package com.habitlane.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.SectionHeaderStyle
import com.habitlane.app.ui.theme.TextPrimary
import com.habitlane.app.ui.theme.TextSecondary
import com.habitlane.app.ui.theme.TextTertiary
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val M3SurfaceContainer = Color(0xFF13151B)
private val M3SurfaceSheet = Color(0xFF13151B)
private val M3SurfaceContainerHighest = Color(0xFF1A1D24)
private val M3TextPrimary = Color(0xFFF8FAFC)
private val M3TextSecondary = Color(0xFF94A3B8)
private val M3TextTertiary = Color(0xFF64748B)

data class TimeBlockCategoryOption(
    val label: String,
    val colorHex: String,
    val icon: ImageVector
)

val TIME_BLOCK_CATEGORIES = listOf(
    TimeBlockCategoryOption("Leisure / Family", "#C58AF9", Icons.Default.Movie),
    TimeBlockCategoryOption("Personal", "#78D9EC", Icons.Default.Person),
    TimeBlockCategoryOption("Health / Fitness", "#81C995", Icons.Default.FitnessCenter),
    TimeBlockCategoryOption("Study / Work", "#FDD663", Icons.Default.Work)
)

private val DURATION_PRESETS = listOf(
    30 to "30m",
    60 to "1h",
    90 to "1.5h",
    120 to "2h",
    180 to "3h"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTimeBlockSheet(
    onDismiss: () -> Unit,
    onSave: (title: String, startHour: Int, startMinute: Int, durationMinutes: Int, colorHex: String, category: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val currentNow = remember { LocalTime.now() }
    val initialHour = remember {
        if (currentNow.minute == 0) currentNow.hour else (currentNow.hour + 1) % 24
    }

    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TIME_BLOCK_CATEGORIES[1]) } // Default Personal (Cyan)
    var startHour by remember { mutableIntStateOf(initialHour) }
    var startMinute by remember { mutableIntStateOf(0) }
    var durationMinutes by remember { mutableIntStateOf(60) } // Default 1 hour

    val startTime = remember(startHour, startMinute) {
        LocalTime.of(startHour, startMinute)
    }
    val endTime = remember(startTime, durationMinutes) {
        startTime.plusMinutes(durationMinutes.toLong())
    }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = M3SurfaceSheet,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(M3TextTertiary)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "New Time Block",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = M3TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Lock in a dedicated window on your timeline",
                        style = MaterialTheme.typography.bodySmall,
                        color = M3TextSecondary
                    )
                }

                val accentColor = Color(android.graphics.Color.parseColor(selectedCategory.colorHex))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = selectedCategory.icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Title Input
            val activeAccent = Color(android.graphics.Color.parseColor(selectedCategory.colorHex))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Block Title (e.g. Gym session, Movie)", color = M3TextSecondary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = M3SurfaceContainer,
                    unfocusedContainerColor = M3SurfaceContainer,
                    focusedBorderColor = activeAccent,
                    unfocusedBorderColor = M3SurfaceContainerHighest,
                    focusedLabelColor = activeAccent,
                    unfocusedLabelColor = M3TextSecondary,
                    focusedTextColor = M3TextPrimary,
                    unfocusedTextColor = M3TextPrimary
                )
            )

            // Category Selector Pills
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category & Accent",
                    style = SectionHeaderStyle
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(TIME_BLOCK_CATEGORIES) { cat ->
                        val isSelected = selectedCategory.label == cat.label
                        val catColor = Color(android.graphics.Color.parseColor(cat.colorHex))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedCategory = cat },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) catColor.copy(alpha = 0.20f) else M3SurfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) catColor else M3TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (isSelected) M3TextPrimary else M3TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Start Time Stepper
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Start Time",
                    style = SectionHeaderStyle
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = M3SurfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = activeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = startTime.format(timeFormatter),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = M3TextPrimary
                            )
                        }

                        // Steppers
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = {
                                    startHour = if (startHour == 0) 23 else startHour - 1
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Hour minus", tint = M3TextSecondary, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "Hour",
                                style = MaterialTheme.typography.labelSmall,
                                color = M3TextTertiary
                            )
                            IconButton(
                                onClick = {
                                    startHour = (startHour + 1) % 24
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Hour plus", tint = M3TextSecondary, modifier = Modifier.size(16.dp))
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    startMinute = if (startMinute == 0) 45 else startMinute - 15
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Min minus", tint = M3TextSecondary, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "Min",
                                style = MaterialTheme.typography.labelSmall,
                                color = M3TextTertiary
                            )
                            IconButton(
                                onClick = {
                                    startMinute = (startMinute + 15) % 60
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Min plus", tint = M3TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Duration Selector Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Duration",
                        style = SectionHeaderStyle
                    )
                    Text(
                        text = "Window: ${startTime.format(timeFormatter)} – ${endTime.format(timeFormatter)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = activeAccent
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(DURATION_PRESETS) { (mins, label) ->
                        val isSelected = durationMinutes == mins
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { durationMinutes = mins },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) activeAccent else M3SurfaceContainer
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) Color(0xFF101214) else M3TextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = M3TextSecondary)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        if (title.isNotBlank()) {
                            onSave(
                                title.trim(),
                                startHour,
                                startMinute,
                                durationMinutes,
                                selectedCategory.colorHex,
                                selectedCategory.label
                            )
                        }
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeAccent,
                        contentColor = Color(0xFF101214)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        "Save to Timeline",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
