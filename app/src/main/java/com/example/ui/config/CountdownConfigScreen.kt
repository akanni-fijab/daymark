package com.example.ui.config

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CountdownCalculator
import com.example.model.PastDateBehavior
import com.example.model.WidgetPreviewSize
import com.example.ui.components.WidgetPreviewCard

/**
 * Minimal, Material 3 configuration screen used both when placing/tapping a home screen widget
 * and when creating or editing a countdown from the companion app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountdownConfigScreen(
    isWidgetMode: Boolean,
    isEditingExisting: Boolean,
    initialTargetEpochDay: Long,
    initialLabel: String,
    initialPastBehavior: PastDateBehavior,
    isSaving: Boolean,
    onCancel: () -> Unit,
    onSave: (targetEpochDay: Long, label: String, pastBehavior: PastDateBehavior) -> Unit,
) {
    val todayEpochDay = remember { CountdownCalculator.todayEpochDay() }
    var selectedEpochDay by rememberSaveable { mutableLongStateOf(initialTargetEpochDay) }
    var eventLabel by rememberSaveable { mutableStateOf(initialLabel) }
    var pastBehavior by rememberSaveable { mutableStateOf(initialPastBehavior) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = CountdownCalculator.epochDayToUtcMillis(selectedEpochDay),
    )

    // Keep selectedEpochDay synchronized with the Material 3 DatePicker state
    LaunchedEffect(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let { utcMillis ->
            selectedEpochDay = CountdownCalculator.utcMillisToEpochDay(utcMillis)
        }
    }

    val liveDisplay = remember(selectedEpochDay, eventLabel, pastBehavior, todayEpochDay) {
        CountdownCalculator.calculateDisplay(
            targetEpochDay = selectedEpochDay,
            label = eventLabel,
            pastBehavior = pastBehavior,
            todayEpochDay = todayEpochDay,
        )
    }

    val colors = MaterialTheme.colorScheme
    val titleRes = if (isEditingExisting) R.string.config_title_edit else R.string.config_title_new
    val saveLabelRes = if (isWidgetMode) R.string.config_save_widget else R.string.config_save_countdown

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.testTag("config_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.config_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                ),
            )
        },
        bottomBar = {
            Surface(
                color = colors.surface.copy(alpha = 0.96f),
                tonalElevation = 2.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Button(
                        onClick = { onSave(selectedEpochDay, eventLabel.trim(), pastBehavior) },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .height(54.dp)
                            .testTag("save_countdown_button"),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(saveLabelRes),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // 1. Live Widget Preview
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.config_preview_label),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                        ),
                        color = colors.onSurfaceVariant,
                    )
                    WidgetPreviewCard(
                        display = liveDisplay,
                        hasCustomLabel = eventLabel.trim().isNotEmpty(),
                        previewSize = WidgetPreviewSize.WIDE_4X2,
                    )
                }

                // 2. Optional Event Label Field
                OutlinedTextField(
                    value = eventLabel,
                    onValueChange = { if (it.length <= 48) eventLabel = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_label_input"),
                    label = { Text(stringResource(R.string.config_event_label)) },
                    placeholder = { Text(stringResource(R.string.config_event_placeholder)) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Label,
                            contentDescription = null,
                            tint = colors.primary,
                        )
                    },
                    trailingIcon = {
                        if (eventLabel.isNotEmpty()) {
                            IconButton(
                                onClick = { eventLabel = "" },
                                modifier = Modifier.testTag("clear_label_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.config_clear_label),
                                )
                            }
                        }
                    },
                )

                // 3. Target Date Section + Quick Date Shortcuts + Material 3 DatePicker
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Event,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.config_target_date_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                        )
                    }

                    val quickOffsets = listOf(
                        stringResource(R.string.config_quick_tomorrow) to 1L,
                        stringResource(R.string.config_quick_week) to 7L,
                        stringResource(R.string.config_quick_month) to 30L,
                        stringResource(R.string.config_quick_hundred) to 100L,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        quickOffsets.forEach { (chipLabel, offsetDays) ->
                            val targetDay = todayEpochDay + offsetDays
                            val selected = selectedEpochDay == targetDay
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedEpochDay = targetDay
                                    val millis = CountdownCalculator.epochDayToUtcMillis(targetDay)
                                    datePickerState.selectedDateMillis = millis
                                    datePickerState.displayedMonthMillis = millis
                                },
                                label = { Text(chipLabel) },
                                modifier = Modifier.testTag("quick_date_${offsetDays}d"),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surfaceContainerLow,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("target_date_picker"),
                    ) {
                        DatePicker(
                            state = datePickerState,
                            showModeToggle = true,
                            colors = DatePickerDefaults.colors(
                                containerColor = colors.surfaceContainerLow,
                            ),
                        )
                    }
                }

                // 4. Past Date Handling Mode
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.config_past_behavior_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                        )
                    }

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SegmentedButton(
                            selected = pastBehavior == PastDateBehavior.COUNT_SINCE,
                            onClick = { pastBehavior = PastDateBehavior.COUNT_SINCE },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("past_mode_since_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.config_past_mode_since),
                                maxLines = 1,
                            )
                        }
                        SegmentedButton(
                            selected = pastBehavior == PastDateBehavior.SHOW_PASSED,
                            onClick = { pastBehavior = PastDateBehavior.SHOW_PASSED },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("past_mode_passed_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.config_past_mode_passed),
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
