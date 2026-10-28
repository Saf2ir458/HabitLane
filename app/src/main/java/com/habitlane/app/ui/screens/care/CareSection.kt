package com.habitlane.app.ui.screens.care

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Medication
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.data.local.entity.FrequencyType
import com.habitlane.app.ui.screens.home.CareStatus
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.HabitLaneTheme
import com.habitlane.app.ui.theme.SoftMintCard
import com.habitlane.app.ui.theme.SoftMintText
import com.habitlane.app.ui.theme.TextMutedSlate
import com.habitlane.app.ui.theme.VividEmerald
import com.habitlane.app.ui.theme.WarmSunsetOrange

/**
 * Compact, editorial horizontal strip on the Home screen showing today's due medications & supplements
 * with pill name, dosage, guidance tag (e.g., "After breakfast"), and instant "Mark Taken" tap.
 */
@Composable
fun MorningMedsStrip(
    careStatuses: List<CareStatus>,
    onToggleMedication: (Long) -> Unit,
    onAddMedicationClick: () -> Unit,
    onDeleteMedication: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = HabitLaneTheme.extendedColors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = "Medications & Care",
                    tint = WarmSunsetOrange,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Medications & Supplements",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = extendedColors.textPrimary
                )
                if (careStatuses.isNotEmpty()) {
                    val completedCount = careStatuses.count { it.isCompletedToday }
                    Text(
                        text = "• $completedCount/${careStatuses.size} taken",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedSlate,
                        fontSize = 11.sp
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = extendedColors.surface,
                border = BorderStroke(0.8.dp, extendedColors.divider),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onAddMedicationClick() }
                    .testTag("add_medication_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Medication",
                        tint = WarmSunsetOrange,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Add Med",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = WarmSunsetOrange,
                        fontSize = 11.sp
                    )
                }
            }
        }

        if (careStatuses.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onAddMedicationClick() },
                shape = RoundedCornerShape(18.dp),
                color = extendedColors.surface,
                border = BorderStroke(0.8.dp, extendedColors.divider)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WarmSunsetOrange.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Medication,
                                contentDescription = null,
                                tint = WarmSunsetOrange,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Track Daily Meds & Supplements",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                ),
                                color = extendedColors.textPrimary
                            )
                            Text(
                                text = "Set dosage, meal guidance & exact dose alarms",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp
                                ),
                                color = TextMutedSlate
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = WarmSunsetOrange.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "+ Add",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmSunsetOrange,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = careStatuses,
                    key = { "med_${it.protocol.id}" }
                ) { status ->
                    MedicationDueCard(
                        status = status,
                        onMarkTaken = { onToggleMedication(status.protocol.id) },
                        onDelete = { onDeleteMedication(status.protocol.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicationDueCard(
    status: CareStatus,
    onMarkTaken: () -> Unit,
    onDelete: () -> Unit
) {
    val extendedColors = HabitLaneTheme.extendedColors
    val protocol = status.protocol
    val isDone = status.isCompletedToday
    val totalDoses = protocol.timesPerDay.coerceAtLeast(1)
    val takenDoses = status.dosesTakenToday.coerceIn(0, totalDoses)

    val cardBg by animateColorAsState(
        targetValue = if (isDone) SoftMintCard else extendedColors.surface,
        animationSpec = tween(220),
        label = "medCardBg"
    )

    val borderColor = if (isDone) VividEmerald.copy(alpha = 0.35f) else extendedColors.divider

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(0.8.dp, borderColor),
        modifier = Modifier
            .width(228.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onMarkTaken() }
            .testTag("medication_card_${protocol.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Guidance Pill Tag (e.g., "After breakfast")
                Surface(
                    shape = CircleShape,
                    color = if (isDone) {
                        VividEmerald.copy(alpha = 0.14f)
                    } else {
                        WarmSunsetOrange.copy(alpha = 0.12f)
                    }
                ) {
                    Text(
                        text = protocol.guidance.ifBlank { "Daily Dose" },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDone) SoftMintText else WarmSunsetOrange,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val nextDoseTime = protocol.doseTimes.getOrElse(takenDoses.coerceAtMost(protocol.doseTimes.lastIndex.coerceAtLeast(0))) {
                        protocol.timeOfDay ?: "08:00"
                    }
                    Text(
                        text = nextDoseTime,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = TextMutedSlate,
                        fontSize = 10.sp
                    )
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove Medication",
                        tint = TextMutedSlate.copy(alpha = 0.6f),
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .clickable { onDelete() }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = protocol.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = extendedColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val subLabel = buildString {
                    if (!protocol.dosage.isNullOrBlank()) {
                        append(protocol.dosage)
                    }
                    val freqText = when (protocol.frequencyType) {
                        FrequencyType.INTERVAL_DAYS -> "Every ${protocol.intervalDays ?: 2}d"
                        FrequencyType.DAILY_MULTIPLE, FrequencyType.DAILY -> "${protocol.timesPerDay}x daily"
                        FrequencyType.SPECIFIC_DAYS, FrequencyType.SPECIFIC_WEEKDAYS -> protocol.specificDaysOfWeek ?: "Scheduled"
                    }
                    if (isNotEmpty()) append(" • ")
                    append(freqText)
                }
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextMutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Instant "Mark Taken" Action Row
            Surface(
                shape = CircleShape,
                color = if (isDone) VividEmerald else DeepInk,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    val buttonText = when {
                        isDone -> if (totalDoses > 1) "All $totalDoses Taken" else "Taken Today"
                        totalDoses > 1 -> "Mark Dose ${takenDoses + 1}/$totalDoses"
                        else -> "Mark Taken"
                    }
                    Text(
                        text = buttonText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

private enum class MedFrequencyOption(val label: String) {
    ONCE_DAILY("1x Daily"),
    TWICE_DAILY("2x Daily"),
    THREE_DAILY("3x Daily"),
    EVERY_TWO_DAYS("Every 2 Days"),
    CUSTOM("Custom")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddMedicationSheet(
    onDismiss: () -> Unit,
    onSaveMedication: (
        name: String,
        dosage: String,
        frequencyType: FrequencyType,
        timesPerDay: Int,
        doseTimes: List<String>,
        intervalDays: Int?,
        guidance: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = HabitLaneTheme.extendedColors

    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var selectedFrequency by remember { mutableStateOf(MedFrequencyOption.ONCE_DAILY) }
    var customTimesPerDay by remember { mutableIntStateOf(4) }
    var customIntervalDays by remember { mutableIntStateOf(3) }
    var selectedGuidance by remember { mutableStateOf("After Breakfast") }

    val doseTimes = remember {
        mutableStateListOf("08:00")
    }

    fun syncDoseTimeCount(targetCount: Int) {
        val defaultSchedule = listOf("08:00", "14:00", "20:00", "22:00")
        while (doseTimes.size < targetCount) {
            doseTimes.add(defaultSchedule.getOrElse(doseTimes.size) { "12:00" })
        }
        while (doseTimes.size > targetCount) {
            doseTimes.removeAt(doseTimes.lastIndex)
        }
    }

    val dosageQuickChips = listOf("1000 IU", "500mg", "250mg", "1 tablet", "2 capsules", "5ml")
    val guidanceOptions = listOf(
        "Before Breakfast",
        "After Breakfast",
        "With Food",
        "Before Bed",
        "Empty Stomach"
    )
    val commonTimePresets = listOf("07:30", "08:00", "09:00", "12:30", "14:00", "18:30", "20:00", "22:00")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extendedColors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(WarmSunsetOrange.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Medication,
                        contentDescription = null,
                        tint = WarmSunsetOrange,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "Add Medication or Supplement",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        ),
                        color = extendedColors.textPrimary
                    )
                    Text(
                        text = "Set schedule, meal guidance & exact dose reminders",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                }
            }

            // 1. Medication Name + Quick Dosage
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medication or Supplement Name") },
                    placeholder = { Text("e.g. Vitamin D3, Amoxicillin, Magnesium") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmSunsetOrange,
                        unfocusedBorderColor = extendedColors.divider,
                        focusedLabelColor = WarmSunsetOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medication_name_input")
                )

                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage (Optional)") },
                    placeholder = { Text("e.g. 1000 IU, 500mg, 1 tablet") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WarmSunsetOrange,
                        unfocusedBorderColor = extendedColors.divider,
                        focusedLabelColor = WarmSunsetOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medication_dosage_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dosageQuickChips.forEach { chip ->
                        val isSelected = dosage == chip
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) WarmSunsetOrange.copy(alpha = 0.15f) else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) WarmSunsetOrange else extendedColors.divider
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { dosage = chip }
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) WarmSunsetOrange else extendedColors.textPrimary,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // 2. Frequency Selector: [1x Daily] [2x Daily] [3x Daily] [Every 2 Days] [Custom]
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Frequency",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = extendedColors.textPrimary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MedFrequencyOption.entries.forEach { option ->
                        val isSelected = selectedFrequency == option
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) WarmSunsetOrange else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) WarmSunsetOrange else extendedColors.divider
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    selectedFrequency = option
                                    val count = when (option) {
                                        MedFrequencyOption.ONCE_DAILY -> 1
                                        MedFrequencyOption.TWICE_DAILY -> 2
                                        MedFrequencyOption.THREE_DAILY -> 3
                                        MedFrequencyOption.EVERY_TWO_DAYS -> 1
                                        MedFrequencyOption.CUSTOM -> customTimesPerDay
                                    }
                                    syncDoseTimeCount(count)
                                }
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else extendedColors.textPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                if (selectedFrequency == MedFrequencyOption.CUSTOM) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(1 to "4x Daily", 2 to "Every 3 Days", 3 to "Every 7 Days").forEach { (idx, label) ->
                            val active = (idx == 1 && customTimesPerDay == 4 && customIntervalDays == 1) ||
                                (idx == 2 && customIntervalDays == 3) ||
                                (idx == 3 && customIntervalDays == 7)
                            Surface(
                                shape = CircleShape,
                                color = if (active) DeepInk else extendedColors.pillBackground,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        when (idx) {
                                            1 -> {
                                                customTimesPerDay = 4
                                                customIntervalDays = 1
                                                syncDoseTimeCount(4)
                                            }
                                            2 -> {
                                                customTimesPerDay = 1
                                                customIntervalDays = 3
                                                syncDoseTimeCount(1)
                                            }
                                            3 -> {
                                                customTimesPerDay = 1
                                                customIntervalDays = 7
                                                syncDoseTimeCount(1)
                                            }
                                        }
                                    }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color.White else extendedColors.textPrimary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Guidance Chips: [Before Breakfast] [After Breakfast] [With Food] [Before Bed] [Empty Stomach]
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Guidance & Instructions",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = extendedColors.textPrimary
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    guidanceOptions.forEach { chip ->
                        val isSelected = selectedGuidance.equals(chip, ignoreCase = true)
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) DeepInk else extendedColors.pillBackground,
                            border = BorderStroke(
                                0.8.dp,
                                if (isSelected) DeepInk else extendedColors.divider
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { selectedGuidance = chip }
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else extendedColors.textPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // 4. Time Selector for Each Dose with Exact Alarm Scheduling
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Dose Reminder Time${if (doseTimes.size > 1) "s" else ""}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = extendedColors.textPrimary
                )

                doseTimes.forEachIndexed { index, currentTime ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extendedColors.pillBackground,
                        border = BorderStroke(0.8.dp, extendedColors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = WarmSunsetOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Dose #${index + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = extendedColors.textPrimary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            doseTimes[index] = stepTimeByMinutes(currentTime, -30)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text("-30m", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMutedSlate)
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = extendedColors.surface,
                                        border = BorderStroke(0.8.dp, WarmSunsetOrange)
                                    ) {
                                        Text(
                                            text = currentTime,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = WarmSunsetOrange,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            doseTimes[index] = stepTimeByMinutes(currentTime, 30)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text("+30m", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = WarmSunsetOrange)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                commonTimePresets.forEach { preset ->
                                    val isPresetSelected = currentTime == preset
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isPresetSelected) WarmSunsetOrange else extendedColors.surface,
                                        border = BorderStroke(
                                            0.6.dp,
                                            if (isPresetSelected) WarmSunsetOrange else extendedColors.divider
                                        ),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { doseTimes[index] = preset }
                                    ) {
                                        Text(
                                            text = preset,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isPresetSelected) Color.White else TextMutedSlate,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isNotEmpty()) {
                        val (freqType, timesPerDay, intervalDays) = when (selectedFrequency) {
                            MedFrequencyOption.ONCE_DAILY -> Triple(FrequencyType.DAILY_MULTIPLE, 1, null)
                            MedFrequencyOption.TWICE_DAILY -> Triple(FrequencyType.DAILY_MULTIPLE, 2, null)
                            MedFrequencyOption.THREE_DAILY -> Triple(FrequencyType.DAILY_MULTIPLE, 3, null)
                            MedFrequencyOption.EVERY_TWO_DAYS -> Triple(FrequencyType.INTERVAL_DAYS, 1, 2)
                            MedFrequencyOption.CUSTOM -> {
                                if (customIntervalDays > 1) {
                                    Triple(FrequencyType.INTERVAL_DAYS, 1, customIntervalDays)
                                } else {
                                    Triple(FrequencyType.DAILY_MULTIPLE, customTimesPerDay, null)
                                }
                            }
                        }
                        onSaveMedication(
                            trimmedName,
                            dosage.trim(),
                            freqType,
                            timesPerDay,
                            doseTimes.toList(),
                            intervalDays,
                            selectedGuidance
                        )
                    }
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmSunsetOrange,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_medication_button")
            ) {
                Text(
                    text = "Save Medication & Schedule Alarms",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(26.dp))
        }
    }
}

private fun stepTimeByMinutes(timeStr: String, deltaMinutes: Int): String {
    val parts = timeStr.split(":")
    val h = parts.getOrNull(0)?.toIntOrNull() ?: 8
    val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val total = ((h * 60 + m + deltaMinutes) % 1440 + 1440) % 1440
    val nh = total / 60
    val nm = total % 60
    return "%02d:%02d".format(nh, nm)
}
