package com.habitlane.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SectionHeaderStyle

data class RoutineCategoryOption(
    val name: String,
    val iconName: String,
    val colorHex: String
)

val ROUTINE_CATEGORY_OPTIONS = listOf(
    RoutineCategoryOption("Morning", "morning", "#F59E0B"),
    RoutineCategoryOption("Study", "study", "#4F46E5"),
    RoutineCategoryOption("Workout", "workout", "#10B981"),
    RoutineCategoryOption("Night", "night", "#38BDF8"),
    RoutineCategoryOption("Custom", "repeat", "#4F46E5")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoutineSheet(
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, iconName: String, colorHex: String, steps: List<Pair<String, Int>>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors

    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ROUTINE_CATEGORY_OPTIONS[0]) }

    val steps = remember { mutableStateListOf<Pair<String, Int>>() }
    var newStepTitle by remember { mutableStateOf("") }
    var newStepDuration by remember { mutableIntStateOf(5) }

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
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .imePadding()
                .navigationBarsPadding(),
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
                        text = "New Routine",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = extendedColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Build a multi-step sequence that sets up your flow",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.textSecondary
                    )
                }

                val catColor = Color(android.graphics.Color.parseColor(selectedCategory.colorHex))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(catColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (selectedCategory.iconName) {
                            "morning" -> Icons.Default.WbSunny
                            "study" -> Icons.AutoMirrored.Filled.MenuBook
                            "workout" -> Icons.Default.FitnessCenter
                            "night" -> Icons.Default.NightsStay
                            else -> Icons.Default.Repeat
                        },
                        contentDescription = null,
                        tint = catColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Routine Title
            val activeCatColor = Color(android.graphics.Color.parseColor(selectedCategory.colorHex))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Routine Title (e.g. Morning Focus, Evening Wind-Down)", color = extendedColors.textSecondary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = ElectricIndigo,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedLabelColor = ElectricIndigo,
                    unfocusedLabelColor = extendedColors.textSecondary,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                )
            )

            // Category Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Category",
                    style = SectionHeaderStyle
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ROUTINE_CATEGORY_OPTIONS) { cat ->
                        val isSelected = selectedCategory.name == cat.name
                        val cColor = Color(android.graphics.Color.parseColor(cat.colorHex))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedCategory = cat },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) ElectricIndigo else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.5.dp,
                                if (isSelected) ElectricIndigo else extendedColors.divider
                            )
                        ) {
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) Color.White else extendedColors.textSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Step Builder Section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Steps sequence (${steps.size})",
                        style = SectionHeaderStyle
                    )
                    Text(
                        text = "${steps.sumOf { it.second }} min total",
                        style = MaterialTheme.typography.labelSmall,
                        color = activeCatColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Existing added steps
                steps.forEachIndexed { index, (stepTitle, stepMins) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.pillBackground,
                        border = BorderStroke(0.5.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${index + 1}. $stepTitle",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extendedColors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = extendedColors.surface,
                                    border = BorderStroke(0.5.dp, extendedColors.divider)
                                ) {
                                    Text(
                                        text = "${stepMins}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extendedColors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { steps.removeAt(index) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = extendedColors.textTertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Add step row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newStepTitle,
                        onValueChange = { newStepTitle = it },
                        placeholder = {
                            Text(
                                "Add step (e.g. Drink water)",
                                color = extendedColors.textTertiary,
                                fontSize = 12.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = extendedColors.pillBackground,
                            unfocusedContainerColor = extendedColors.pillBackground,
                            focusedBorderColor = ElectricIndigo,
                            unfocusedBorderColor = extendedColors.divider,
                            focusedTextColor = extendedColors.textPrimary,
                            unfocusedTextColor = extendedColors.textPrimary
                        )
                    )

                    // Quick duration stepper
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extendedColors.pillBackground,
                        border = BorderStroke(0.5.dp, extendedColors.divider),
                        modifier = Modifier.clickable {
                            newStepDuration = when (newStepDuration) {
                                2 -> 5
                                5 -> 10
                                10 -> 15
                                15 -> 30
                                else -> 2
                            }
                        }
                    ) {
                        Text(
                            text = "${newStepDuration}m",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ElectricIndigo,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (newStepTitle.isNotBlank()) {
                                steps.add(Pair(newStepTitle.trim(), newStepDuration))
                                newStepTitle = ""
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(ElectricIndigo, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Step",
                            tint = Color.White
                        )
                    }
                }
            }

            // Save Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = extendedColors.textSecondary)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSave(
                                title.trim(),
                                selectedCategory.name,
                                selectedCategory.iconName,
                                selectedCategory.colorHex,
                                steps.toList()
                            )
                        }
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricIndigo,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        "Create Routine",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
