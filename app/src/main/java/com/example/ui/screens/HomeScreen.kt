package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryIconKey
import com.example.data.CustomCategoryEntity
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskFilter
import com.example.ui.components.CreateCategoryDialog
import com.example.ui.components.HomeHeroCard
import com.example.ui.components.TaskItemCard
import com.example.ui.components.builtInCategoryIcon
import com.example.ui.components.customCategoryIcon
import com.example.ui.viewmodel.TaskUiState
import com.example.util.BengaliFormatter

@Composable
fun HomeScreen(
    uiState: TaskUiState,
    isDarkTheme: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onStatusFilterChange: (TaskFilter) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onCreateCategory: (String, CategoryIconKey) -> Unit,
    onDeleteCategory: (CustomCategoryEntity) -> Unit,
    onResetFilters: () -> Unit,
    onAddTaskClick: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onRequestClearCompleted: () -> Unit,
    onDismissClearCompleted: () -> Unit,
    onConfirmClearCompleted: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = remember { BengaliFormatter.greetingForHour() }
    val todayDate = remember { BengaliFormatter.formattedTodayDate() }
    var showCreateCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var categoryPendingDelete by remember { mutableStateOf<CustomCategoryEntity?>(null) }

    val builtInLabels = TaskCategory.entries.map { stringResource(it.labelRes) }
    val allExistingCategoryNames = (builtInLabels + uiState.customCategories.map { it.name }).toSet()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("home_task_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "top_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedVisibility(visible = uiState.completedCount > 0) {
                            IconButton(
                                onClick = onRequestClearCompleted,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clear_completed_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteSweep,
                                    contentDescription = stringResource(R.string.action_clear_completed),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = stringResource(R.string.action_toggle_theme),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = onOpenGuide,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("open_guide_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = stringResource(R.string.action_open_guide),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item(key = "hero_card") {
                HomeHeroCard(
                    greeting = greeting,
                    formattedDate = todayDate,
                    totalCount = uiState.totalCount,
                    completedCount = uiState.completedCount,
                    pendingCount = uiState.pendingCount
                )
            }

            item(key = "search_bar") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search_icon),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.action_clear_search)
                                )
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_tasks_input")
                )
            }

            item(key = "filter_controls") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TaskFilter.entries.forEach { filter ->
                            val selected = uiState.statusFilter == filter
                            val count = when (filter) {
                                TaskFilter.ALL -> uiState.totalCount
                                TaskFilter.PENDING -> uiState.pendingCount
                                TaskFilter.COMPLETED -> uiState.completedCount
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onStatusFilterChange(filter) },
                                label = {
                                    Text(
                                        text = "${stringResource(filter.labelRes)} (${BengaliFormatter.toBengaliDigits(count)})",
                                        maxLines = 1
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("filter_status_${filter.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedCategoryKey == null,
                            onClick = { onCategoryFilterChange(null) },
                            label = { Text(stringResource(R.string.filter_all_categories)) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("filter_category_all")
                        )
                        TaskCategory.entries.forEach { category ->
                            val selected = uiState.selectedCategoryKey == category.name
                            FilterChip(
                                selected = selected,
                                onClick = { onCategoryFilterChange(category.name) },
                                label = { Text(stringResource(category.labelRes)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = builtInCategoryIcon(category),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("filter_category_${category.name.lowercase()}")
                            )
                        }
                        uiState.customCategories.forEach { customCategory ->
                            val selected = uiState.selectedCategoryKey == customCategory.categoryKey
                            FilterChip(
                                selected = selected,
                                onClick = { onCategoryFilterChange(customCategory.categoryKey) },
                                label = { Text(customCategory.name) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = customCategoryIcon(customCategory.icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_delete_category),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { categoryPendingDelete = customCategory }
                                            .testTag("delete_custom_category_${customCategory.id}")
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("filter_custom_category_${customCategory.id}")
                            )
                        }
                        AssistChip(
                            onClick = { showCreateCategoryDialog = true },
                            label = { Text(stringResource(R.string.action_new_category)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("home_add_category_chip")
                        )
                    }
                }
            }

            if (uiState.filteredTasks.isEmpty()) {
                item(key = "empty_state") {
                    EmptyTasksState(
                        isFilteredEmpty = uiState.allTasks.isNotEmpty() && uiState.hasActiveFilters,
                        onAddTaskClick = onAddTaskClick,
                        onResetFilters = onResetFilters
                    )
                }
            } else {
                items(
                    items = uiState.filteredTasks,
                    key = { it.id }
                ) { task ->
                    TaskItemCard(
                        task = task,
                        customCategories = uiState.customCategories,
                        onToggleComplete = { onToggleTask(task) },
                        onEditClick = { onEditTask(task) },
                        onDeleteClick = { onDeleteTask(task) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (showCreateCategoryDialog) {
        CreateCategoryDialog(
            existingCategoryNames = allExistingCategoryNames,
            onDismiss = { showCreateCategoryDialog = false },
            onCreate = { name, iconKey ->
                onCreateCategory(name, iconKey)
                showCreateCategoryDialog = false
            }
        )
    }

    val pendingDelete = categoryPendingDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { categoryPendingDelete = null },
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_category_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_delete_category_body, pendingDelete.name),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(pendingDelete)
                        categoryPendingDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_category_button")
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { categoryPendingDelete = null },
                    modifier = Modifier.testTag("cancel_delete_category_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (uiState.showClearCompletedDialog) {
        AlertDialog(
            onDismissRequest = onDismissClearCompleted,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.dialog_clear_completed_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.dialog_clear_completed_body,
                        BengaliFormatter.toBengaliDigits(uiState.completedCount)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmClearCompleted,
                    modifier = Modifier.testTag("confirm_clear_completed_button")
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissClearCompleted,
                    modifier = Modifier.testTag("cancel_clear_completed_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun EmptyTasksState(
    isFilteredEmpty: Boolean,
    onAddTaskClick: () -> Unit,
    onResetFilters: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .testTag("empty_tasks_state"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_tasks_1796748419233),
                contentDescription = stringResource(R.string.cd_empty_illustration),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(164.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(
                    if (isFilteredEmpty) R.string.empty_filter_title else R.string.empty_title
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    if (isFilteredEmpty) R.string.empty_filter_subtitle else R.string.empty_subtitle
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isFilteredEmpty) {
                OutlinedButton(
                    onClick = onResetFilters,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("reset_filters_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_reset_filters))
                }
            } else {
                Button(
                    onClick = onAddTaskClick,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("empty_add_task_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_add_first_task))
                }
            }
        }
    }
}
