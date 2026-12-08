package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.CategoryIconKey
import com.example.data.CustomCategoryEntity
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.reminder.TaskReminderScheduler
import com.example.ui.components.CreateCategoryDialog
import com.example.ui.components.builtInCategoryIcon
import com.example.ui.components.customCategoryIcon
import com.example.util.BengaliFormatter
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTaskScreen(
    editingTask: TaskEntity?,
    customCategories: List<CustomCategoryEntity>,
    onCancel: () -> Unit,
    onCreateCategory: (name: String, iconKey: CategoryIconKey) -> Unit,
    onSave: (
        title: String,
        notes: String,
        categoryKey: String,
        priority: TaskPriority,
        dueDateTimeMillis: Long?,
        reminderEnabled: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Only fires when IME keyboard is already hidden; Android hides IME first on Back press
    BackHandler(onBack = onCancel)

    val formKey = editingTask?.id ?: -1L
    var title by rememberSaveable(formKey) {
        mutableStateOf(editingTask?.title ?: "")
    }
    var notes by rememberSaveable(formKey) {
        mutableStateOf(editingTask?.notes ?: "")
    }
    var selectedCategoryKey by rememberSaveable(formKey) {
        mutableStateOf(editingTask?.categoryName ?: TaskCategory.PERSONAL.name)
    }
    var selectedPriorityName by rememberSaveable(formKey) {
        mutableStateOf(editingTask?.priorityName ?: TaskPriority.MEDIUM.name)
    }
    var dueDateTimeMillis by rememberSaveable(formKey) {
        mutableStateOf(editingTask?.dueDateTimeMillis)
    }
    // Reminder notifications are enabled by default for new tasks
    var reminderEnabled by rememberSaveable(formKey) {
        mutableStateOf(editingTask?.reminderEnabled ?: true)
    }
    var showTitleError by rememberSaveable(formKey) {
        mutableStateOf(false)
    }
    var showPastWarning by rememberSaveable(formKey) {
        mutableStateOf(false)
    }
    var notificationPermissionDenied by rememberSaveable(formKey) {
        mutableStateOf(false)
    }
    var pendingSaveAfterPermission by rememberSaveable(formKey) {
        mutableStateOf(false)
    }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showNewCategoryDialog by rememberSaveable { mutableStateOf(false) }

    val selectedPriority = TaskPriority.fromName(selectedPriorityName)
    val canExactAlarms = TaskReminderScheduler.canScheduleExactAlarms(context)

    val builtInLabels = TaskCategory.entries.map { stringResource(it.labelRes) }
    val allExistingCategoryNames = (builtInLabels + customCategories.map { it.name }).toSet()

    val dismissKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    val commitSave = {
        val trimmedTitle = title.trim()
        val chosenDue = dueDateTimeMillis
        onSave(
            trimmedTitle,
            notes.trim(),
            selectedCategoryKey,
            selectedPriority,
            chosenDue,
            reminderEnabled && chosenDue != null
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notificationPermissionDenied = false
            reminderEnabled = true
            if (pendingSaveAfterPermission) {
                pendingSaveAfterPermission = false
                commitSave()
            } else if (dueDateTimeMillis == null) {
                dueDateTimeMillis = defaultOneHourLaterMillis()
            }
        } else {
            notificationPermissionDenied = true
            if (pendingSaveAfterPermission) {
                pendingSaveAfterPermission = false
                reminderEnabled = false
                commitSave()
            } else {
                reminderEnabled = false
            }
        }
    }

    val attemptSave = {
        dismissKeyboard()
        val trimmedTitle = title.trim()
        val chosenDue = dueDateTimeMillis
        val isReminderInPast = reminderEnabled && chosenDue != null && chosenDue <= System.currentTimeMillis()
        when {
            trimmedTitle.isEmpty() -> showTitleError = true
            isReminderInPast -> showPastWarning = true
            reminderEnabled && chosenDue != null &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED -> {
                pendingSaveAfterPermission = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            else -> commitSave()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = dismissKeyboard
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .testTag("add_edit_task_screen")
        ) {
            // Top bar with Back arrow
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = {
                        dismissKeyboard()
                        onCancel()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("add_edit_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = stringResource(
                        if (editingTask == null) R.string.sheet_title_add else R.string.sheet_title_edit
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (showTitleError && it.isNotBlank()) showTitleError = false
                },
                label = { Text(stringResource(R.string.field_task_title)) },
                placeholder = { Text(stringResource(R.string.field_task_title_hint)) },
                isError = showTitleError,
                supportingText = if (showTitleError) {
                    { Text(stringResource(R.string.error_empty_title)) }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.field_task_notes)) },
                placeholder = { Text(stringResource(R.string.field_task_notes_hint)) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_notes_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Date, Time & Reminder Card
            Text(
                text = stringResource(R.string.field_schedule_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = {
                                dismissKeyboard()
                                dueDateTimeMillis = setDateKeepingTime(dueDateTimeMillis, addDays = 0)
                                showPastWarning = false
                            },
                            label = { Text(stringResource(R.string.schedule_today)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("schedule_today_chip")
                        )
                        AssistChip(
                            onClick = {
                                dismissKeyboard()
                                dueDateTimeMillis = setDateKeepingTime(dueDateTimeMillis, addDays = 1)
                                showPastWarning = false
                            },
                            label = { Text(stringResource(R.string.schedule_tomorrow)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("schedule_tomorrow_chip")
                        )
                        AssistChip(
                            onClick = {
                                dismissKeyboard()
                                showDatePicker = true
                            },
                            label = { Text(stringResource(R.string.schedule_pick_date)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("schedule_date_picker_chip")
                        )
                        AssistChip(
                            onClick = {
                                dismissKeyboard()
                                showTimePicker = true
                            },
                            label = { Text(stringResource(R.string.schedule_pick_time)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AccessTime,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("schedule_time_picker_chip")
                        )
                    }

                    // Separate clear Date & Time display tiles
                    val currentDue = dueDateTimeMillis
                    if (currentDue != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                dismissKeyboard()
                                                showDatePicker = true
                                            }
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${stringResource(R.string.schedule_selected_date_label)}: ${BengaliFormatter.formatDateOnly(currentDue)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                dismissKeyboard()
                                                showTimePicker = true
                                            }
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccessTime,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${stringResource(R.string.schedule_selected_time_label)}: ${BengaliFormatter.formatTimeOnly(currentDue)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        dueDateTimeMillis = null
                                        showPastWarning = false
                                    },
                                    modifier = Modifier.testTag("clear_schedule_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.schedule_clear),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = if (reminderEnabled) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.reminder_toggle_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.reminder_toggle_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { shouldEnable ->
                                dismissKeyboard()
                                showPastWarning = false
                                if (!shouldEnable) {
                                    reminderEnabled = false
                                } else {
                                    val needsPermission =
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) != PackageManager.PERMISSION_GRANTED
                                    if (needsPermission) {
                                        notificationPermissionLauncher.launch(
                                            Manifest.permission.POST_NOTIFICATIONS
                                        )
                                    } else {
                                        notificationPermissionDenied = false
                                        reminderEnabled = true
                                        if (dueDateTimeMillis == null) {
                                            dueDateTimeMillis = defaultOneHourLaterMillis()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.testTag("reminder_toggle_switch")
                        )
                    }

                    if (showPastWarning) {
                        Text(
                            text = stringResource(R.string.reminder_past_warning),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (notificationPermissionDenied) {
                        Text(
                            text = stringResource(R.string.reminder_permission_denied),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (reminderEnabled && dueDateTimeMillis != null && !canExactAlarms) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.reminder_exact_alarm_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    context.startActivity(
                                        TaskReminderScheduler.createExactAlarmSettingsIntent(context)
                                    )
                                },
                                modifier = Modifier.testTag("exact_alarm_settings_button")
                            ) {
                                Text(stringResource(R.string.reminder_open_settings))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Category Section (Built-in + Custom + Add New)
            Text(
                text = stringResource(R.string.field_category_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TaskCategory.entries.forEach { category ->
                    val selected = selectedCategoryKey == category.name
                    FilterChip(
                        selected = selected,
                        onClick = {
                            dismissKeyboard()
                            selectedCategoryKey = category.name
                        },
                        label = { Text(stringResource(category.labelRes)) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.Check else builtInCategoryIcon(category),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("sheet_category_${category.name.lowercase()}")
                    )
                }

                customCategories.forEach { customCategory ->
                    val selected = selectedCategoryKey == customCategory.categoryKey
                    FilterChip(
                        selected = selected,
                        onClick = {
                            dismissKeyboard()
                            selectedCategoryKey = customCategory.categoryKey
                        },
                        label = { Text(customCategory.name) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.Check else customCategoryIcon(customCategory.icon),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("sheet_custom_category_${customCategory.id}")
                    )
                }

                AssistChip(
                    onClick = {
                        dismissKeyboard()
                        showNewCategoryDialog = true
                    },
                    label = { Text(stringResource(R.string.action_new_category)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("sheet_add_category_chip")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Priority Section
            Text(
                text = stringResource(R.string.priority_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(TaskPriority.LOW, TaskPriority.MEDIUM, TaskPriority.HIGH).forEach { priority ->
                    val selected = priority == selectedPriority
                    FilterChip(
                        selected = selected,
                        onClick = {
                            dismissKeyboard()
                            selectedPriorityName = priority.name
                        },
                        label = { Text(stringResource(priority.labelRes)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sheet_priority_${priority.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        dismissKeyboard()
                        onCancel()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("sheet_cancel_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = attemptSave,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("sheet_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        stringResource(
                            if (editingTask == null) R.string.action_save else R.string.action_update
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDateTimeMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedUtc = datePickerState.selectedDateMillis
                        if (pickedUtc != null) {
                            dueDateTimeMillis = mergePickedUtcDate(dueDateTimeMillis, pickedUtc)
                            showPastWarning = false
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val initialCal = Calendar.getInstance().apply {
            timeInMillis = dueDateTimeMillis ?: defaultOneHourLaterMillis()
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initialCal.get(Calendar.HOUR_OF_DAY),
            initialMinute = initialCal.get(Calendar.MINUTE),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = {
                Text(
                    text = stringResource(R.string.schedule_pick_time),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                Button(
                    onClick = {
                        dueDateTimeMillis = mergePickedTime(
                            existingMillis = dueDateTimeMillis,
                            hour = timePickerState.hour,
                            minute = timePickerState.minute
                        )
                        showPastWarning = false
                        showTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showNewCategoryDialog) {
        CreateCategoryDialog(
            existingCategoryNames = allExistingCategoryNames,
            onDismiss = { showNewCategoryDialog = false },
            onCreate = { newName, iconKey ->
                onCreateCategory(newName, iconKey)
                selectedCategoryKey = TaskCategory.customKey(newName)
                showNewCategoryDialog = false
            }
        )
    }
}

private fun defaultOneHourLaterMillis(): Long {
    return Calendar.getInstance().apply {
        add(Calendar.HOUR_OF_DAY, 1)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun setDateKeepingTime(existingMillis: Long?, addDays: Int): Long {
    val timeSource = Calendar.getInstance().apply {
        if (existingMillis != null) {
            timeInMillis = existingMillis
        } else {
            add(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.MINUTE, 0)
        }
    }
    return Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, addDays)
        set(Calendar.HOUR_OF_DAY, timeSource.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, timeSource.get(Calendar.MINUTE))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun mergePickedUtcDate(existingMillis: Long?, utcDateMillis: Long): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = utcDateMillis
    }
    val timeSource = Calendar.getInstance().apply {
        if (existingMillis != null) {
            timeInMillis = existingMillis
        } else {
            add(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.MINUTE, 0)
        }
    }
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
        set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, timeSource.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, timeSource.get(Calendar.MINUTE))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun mergePickedTime(existingMillis: Long?, hour: Int, minute: Int): Long {
    val cal = Calendar.getInstance().apply {
        if (existingMillis != null) {
            timeInMillis = existingMillis
        }
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (existingMillis == null && cal.timeInMillis <= System.currentTimeMillis()) {
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return cal.timeInMillis
}
