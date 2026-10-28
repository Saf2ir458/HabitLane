package com.habitlane.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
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
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SectionHeaderStyle
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.WarmSunsetOrange

data class RoutineCategoryOption(
    val name: String,
    val iconName: String,
    val colorHex: String
)

private data class RoutineStarterTemplate(
    val title: String,
    val category: RoutineCategoryOption,
    val steps: List<Pair<String, Int>>
)

val ROUTINE_CATEGORY_OPTIONS = listOf(
    RoutineCategoryOption("Morning", "morning", "#FF6B2B"),
    RoutineCategoryOption("Study", "study", "#F59E0B"),
    RoutineCategoryOption("Workout", "workout", "#10B981"),
    RoutineCategoryOption("Night", "night", "#38BDF8"),
    RoutineCategoryOption("Custom", "repeat", "#FF6B2B")
)

private val ROUTINE_STARTER_TEMPLATES = listOf(
    RoutineStarterTemplate(
        title = "Morning Energizer",
        category = ROUTINE_CATEGORY_OPTIONS[0],
        steps = listOf(
            "Drink a full glass of water" to 2,
            "Light stretch & mobility" to 5,
            "Review top 3 priorities" to 5
        )
    ),
    RoutineStarterTemplate(
        title = "Deep Study Block",
        category = ROUTINE_CATEGORY_OPTIONS[1],
        steps = listOf(
            "Clear desk & silence phone" to 2,
            "Focused study sprint" to 25,
            "Active recall summary" to 5
        )
    ),
    RoutineStarterTemplate(
        title = "Quick Home Workout",
        category = ROUTINE_CATEGORY_OPTIONS[2],
        steps = listOf(
            "Dynamic warm-up" to 5,
            "Core & bodyweight circuit" to 15,
            "Cool-down stretch" to 5
        )
    ),
    RoutineStarterTemplate(
        title = "Evening Wind-Down",
        category = ROUTINE_CATEGORY_OPTIONS[3],
        steps = listOf(
            "Tidy workspace for tomorrow" to 5,
            "Digital sunset (screens off)" to 10,
            "Read or reflect" to 15
        )
    )
)

private val QUICK_STEP_SUGGESTIONS = listOf(
    "Drink water" to 2,
    "Stretch & breathe" to 5,
    "Plan top 3 tasks" to 5,
    "Read 10 pages" to 15,
    "Tidy desk" to 5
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
    val stepDurationPresets = listOf(2, 5, 10, 15, 25, 30)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(extendedColors.textTertiary.copy(alpha = 0.4f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 8.dp)
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "New Routine",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        ),
                        color = extendedColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Pick a 1-tap starter template or build your own sequence",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.textSecondary
                    )
                }

                val catColor = Color(android.graphics.Color.parseColor(selectedCategory.colorHex))
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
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
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // 1-Tap Starter Templates
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = WarmSunsetOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "1-TAP STARTER TEMPLATES",
                        style = SectionHeaderStyle
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ROUTINE_STARTER_TEMPLATES.forEach { template ->
                        val isTemplateActive = title == template.title
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isTemplateActive) WarmSunsetOrange.copy(alpha = 0.14f) else extendedColors.pillBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isTemplateActive) WarmSunsetOrange else extendedColors.divider
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    title = template.title
                                    selectedCategory = template.category
                                    steps.clear()
                                    steps.addAll(template.steps)
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = template.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTemplateActive) WarmSunsetOrange else extendedColors.textPrimary
                                )
                                Text(
                                    text = "${template.steps.size} steps • ${template.steps.sumOf { it.second }}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMutedSlate,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Routine Title
            val activeCatColor = Color(android.graphics.Color.parseColor(selectedCategory.colorHex))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Routine Title (e.g. Morning Focus, Evening Wind-Down)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.pillBackground,
                    unfocusedContainerColor = extendedColors.pillBackground,
                    focusedBorderColor = WarmSunsetOrange,
                    unfocusedBorderColor = extendedColors.divider,
                    focusedLabelColor = WarmSunsetOrange,
                    unfocusedLabelColor = extendedColors.textSecondary,
                    focusedTextColor = extendedColors.textPrimary,
                    unfocusedTextColor = extendedColors.textPrimary
                )
            )

            // Category Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CATEGORY",
                    style = SectionHeaderStyle
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ROUTINE_CATEGORY_OPTIONS) { cat ->
                        val isSelected = selectedCategory.name == cat.name
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedCategory = cat },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) WarmSunsetOrange else extendedColors.divider
                            )
                        ) {
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color(0xFF14171E) else extendedColors.textSecondary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Step Builder Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STEPS SEQUENCE (${steps.size})",
                        style = SectionHeaderStyle
                    )
                    Text(
                        text = "${steps.sumOf { it.second }} min total • +40 XP full flow",
                        style = MaterialTheme.typography.labelSmall,
                        color = activeCatColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Existing added steps
                steps.forEachIndexed { index, (stepTitle, stepMins) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extendedColors.pillBackground,
                        border = BorderStroke(1.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${index + 1}. $stepTitle",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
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
                                    border = BorderStroke(0.8.dp, extendedColors.divider)
                                ) {
                                    Text(
                                        text = "${stepMins}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmSunsetOrange,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { steps.removeAt(index) },
                                    modifier = Modifier.size(28.dp)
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

                // Quick-add step suggestion chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QUICK_STEP_SUGGESTIONS.forEach { (sugTitle, sugMins) ->
                        Surface(
                            shape = CircleShape,
                            color = extendedColors.pillBackground,
                            border = BorderStroke(0.8.dp, extendedColors.divider),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    steps.add(sugTitle to sugMins)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = WarmSunsetOrange,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "$sugTitle (${sugMins}m)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Custom Step Input + Duration Chips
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
                                "Custom step (e.g. Meditate)",
                                color = extendedColors.textTertiary,
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = extendedColors.pillBackground,
                            unfocusedContainerColor = extendedColors.pillBackground,
                            focusedBorderColor = WarmSunsetOrange,
                            unfocusedBorderColor = extendedColors.divider,
                            focusedTextColor = extendedColors.textPrimary,
                            unfocusedTextColor = extendedColors.textPrimary
                        )
                    )

                    IconButton(
                        onClick = {
                            if (newStepTitle.isNotBlank()) {
                                steps.add(Pair(newStepTitle.trim(), newStepDuration))
                                newStepTitle = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFE6E8EF), RoundedCornerShape(14.dp))
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Step",
                            tint = Color(0xFF14171E)
                        )
                    }
                }

                // Step Duration Selector Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step time:",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedSlate
                    )
                    stepDurationPresets.forEach { dur ->
                        val isDurSelected = newStepDuration == dur
                        Surface(
                            shape = CircleShape,
                            color = if (isDurSelected) Color(0xFFE6E8EF) else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isDurSelected) Color(0xFFE6E8EF) else extendedColors.divider
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { newStepDuration = dur }
                        ) {
                            Text(
                                text = "${dur}m",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDurSelected) Color(0xFF14171E) else extendedColors.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Primary Save & Cancel Buttons with Comfortable Bottom Clearance
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(
                        "Cancel",
                        color = extendedColors.textSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            if (newStepTitle.isNotBlank()) {
                                steps.add(Pair(newStepTitle.trim(), newStepDuration))
                                newStepTitle = ""
                            }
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
                        containerColor = WarmSunsetOrange,
                        contentColor = Color(0xFF14171E)
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(
                        "Create Routine",
                        color = Color(0xFF14171E),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
