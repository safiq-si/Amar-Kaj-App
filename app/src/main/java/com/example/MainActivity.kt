package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reminder.TaskReminderScheduler
import com.example.ui.components.AddEditTaskSheet
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.AmarKajTheme
import com.example.ui.viewmodel.TaskUiEvent
import com.example.ui.viewmodel.TaskViewModel

private enum class AppDestination(
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home_tab"
    ),
    GUIDE(
        labelRes = R.string.nav_guide,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_guide_tab"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TaskReminderScheduler.ensureNotificationChannel(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: TaskViewModel = viewModel(
                factory = TaskViewModel.provideFactory(applicationContext)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = uiState.darkModeOverride ?: systemDark

            LaunchedEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            AmarKajTheme(darkTheme = isDarkTheme) {
                AmarKajApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}

@Composable
private fun AmarKajApp(
    viewModel: TaskViewModel,
    isDarkTheme: Boolean
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentDestinationName by rememberSaveable { mutableStateOf(AppDestination.HOME.name) }
    val currentDestination = AppDestination.valueOf(currentDestinationName)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            when (event) {
                TaskUiEvent.TaskAdded -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_added),
                        duration = SnackbarDuration.Short
                    )
                }
                TaskUiEvent.TaskAddedWithReminder -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_added_with_reminder),
                        duration = SnackbarDuration.Short
                    )
                }
                TaskUiEvent.TaskUpdated -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_updated),
                        duration = SnackbarDuration.Short
                    )
                }
                is TaskUiEvent.TaskDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_deleted, event.task.title),
                        actionLabel = context.getString(R.string.action_undo),
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDelete(event.task)
                    }
                }
                TaskUiEvent.TaskRestored -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_task_restored),
                        duration = SnackbarDuration.Short
                    )
                }
                TaskUiEvent.CompletedCleared -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_completed_cleared),
                        duration = SnackbarDuration.Short
                    )
                }
                is TaskUiEvent.CategoryAdded -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_category_added, event.name),
                        duration = SnackbarDuration.Short
                    )
                }
                is TaskUiEvent.CategoryDeleted -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(R.string.snackbar_category_deleted, event.name),
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        header = {
                            Spacer(modifier = Modifier.height(12.dp))
                            FloatingActionButton(
                                onClick = {
                                    currentDestinationName = AppDestination.HOME.name
                                    viewModel.openAddSheet()
                                },
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("rail_add_task_fab")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.action_add_task)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        AppDestination.entries.forEach { destination ->
                            val selected = destination == currentDestination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestinationName = destination.name },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = stringResource(destination.labelRes)
                                    )
                                },
                                label = { Text(stringResource(destination.labelRes)) },
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    floatingActionButton = {
                        if (!useRail && currentDestination == AppDestination.HOME) {
                            ExtendedFloatingActionButton(
                                onClick = viewModel::openAddSheet,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null
                                    )
                                },
                                text = { Text(stringResource(R.string.action_add_task)) },
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.testTag("add_task_fab")
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 3.dp
                            ) {
                                AppDestination.entries.forEach { destination ->
                                    val selected = destination == currentDestination
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentDestinationName = destination.name },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                                contentDescription = stringResource(destination.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(destination.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(destination.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Crossfade(
                        targetState = currentDestination,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        label = "destination_transition"
                    ) { destination ->
                        when (destination) {
                            AppDestination.HOME -> HomeScreen(
                                uiState = uiState,
                                isDarkTheme = isDarkTheme,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onStatusFilterChange = viewModel::setStatusFilter,
                                onCategoryFilterChange = viewModel::setCategoryFilter,
                                onCreateCategory = viewModel::createCustomCategory,
                                onDeleteCategory = viewModel::deleteCustomCategory,
                                onResetFilters = viewModel::resetFilters,
                                onAddTaskClick = viewModel::openAddSheet,
                                onToggleTask = viewModel::toggleTaskCompletion,
                                onEditTask = viewModel::openEditSheet,
                                onDeleteTask = viewModel::deleteTask,
                                onRequestClearCompleted = viewModel::requestClearCompleted,
                                onDismissClearCompleted = viewModel::dismissClearCompleted,
                                onConfirmClearCompleted = viewModel::confirmClearCompleted,
                                onToggleTheme = { viewModel.toggleDarkMode(isDarkTheme) },
                                onOpenGuide = { currentDestinationName = AppDestination.GUIDE.name }
                            )

                            AppDestination.GUIDE -> GuideScreen(
                                onBackToHome = { currentDestinationName = AppDestination.HOME.name },
                                onAddTaskClick = {
                                    currentDestinationName = AppDestination.HOME.name
                                    viewModel.openAddSheet()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isSheetOpen) {
        AddEditTaskSheet(
            editingTask = uiState.editingTask,
            customCategories = uiState.customCategories,
            onDismiss = viewModel::closeSheet,
            onCreateCategory = viewModel::createCustomCategory,
            onSave = viewModel::saveTask
        )
    }
}
