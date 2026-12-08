package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Home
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reminder.TaskReminderScheduler
import com.example.ui.screens.AddEditTaskScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.AmarKajTheme
import com.example.ui.viewmodel.TaskUiEvent
import com.example.ui.viewmodel.TaskViewModel

private enum class AppScreen {
    HOME,
    ADD_EDIT,
    GUIDE
}

private enum class BottomNavItem(
    val screen: AppScreen,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(
        screen = AppScreen.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home_tab"
    ),
    ADD_TASK(
        screen = AppScreen.ADD_EDIT,
        labelRes = R.string.nav_add_task,
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircleOutline,
        testTag = "nav_add_task_tab"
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
    var currentScreenName by rememberSaveable { mutableStateOf(AppScreen.HOME.name) }
    var requestedInitialNotificationPerm by rememberSaveable { mutableStateOf(false) }

    val activeScreen = if (uiState.isSheetOpen) {
        AppScreen.ADD_EDIT
    } else {
        AppScreen.valueOf(currentScreenName)
    }

    // Request notification permission once on Android 13+ so reminders work out-of-the-box
    val initialNotifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* handled gracefully if granted or denied */ }

    LaunchedEffect(Unit) {
        if (!requestedInitialNotificationPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestedInitialNotificationPerm = true
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                initialNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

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

    val navigateToHome = {
        viewModel.closeSheet()
        currentScreenName = AppScreen.HOME.name
    }

    val navigateToAddNew = {
        currentScreenName = AppScreen.HOME.name
        viewModel.openAddSheet()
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
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        BottomNavItem.entries.forEach { item ->
                            val selected = activeScreen == item.screen
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    when (item) {
                                        BottomNavItem.HOME -> navigateToHome()
                                        BottomNavItem.ADD_TASK -> navigateToAddNew()
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useRail && activeScreen != AppScreen.GUIDE) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                tonalElevation = 3.dp
                            ) {
                                BottomNavItem.entries.forEach { item ->
                                    val selected = activeScreen == item.screen
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            when (item) {
                                                BottomNavItem.HOME -> navigateToHome()
                                                BottomNavItem.ADD_TASK -> navigateToAddNew()
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(item.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Crossfade(
                        targetState = activeScreen,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            AppScreen.HOME -> HomeScreen(
                                uiState = uiState,
                                isDarkTheme = isDarkTheme,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onStatusFilterChange = viewModel::setStatusFilter,
                                onCategoryFilterChange = viewModel::setCategoryFilter,
                                onCreateCategory = viewModel::createCustomCategory,
                                onDeleteCategory = viewModel::deleteCustomCategory,
                                onResetFilters = viewModel::resetFilters,
                                onAddTaskClick = navigateToAddNew,
                                onToggleTask = viewModel::toggleTaskCompletion,
                                onEditTask = viewModel::openEditSheet,
                                onDeleteTask = viewModel::deleteTask,
                                onRequestClearCompleted = viewModel::requestClearCompleted,
                                onDismissClearCompleted = viewModel::dismissClearCompleted,
                                onConfirmClearCompleted = viewModel::confirmClearCompleted,
                                onToggleTheme = { viewModel.toggleDarkMode(isDarkTheme) },
                                onOpenGuide = {
                                    viewModel.closeSheet()
                                    currentScreenName = AppScreen.GUIDE.name
                                }
                            )

                            AppScreen.ADD_EDIT -> AddEditTaskScreen(
                                editingTask = uiState.editingTask,
                                customCategories = uiState.customCategories,
                                onCancel = navigateToHome,
                                onCreateCategory = viewModel::createCustomCategory,
                                onSave = { title, notes, categoryKey, priority, dueMillis, reminderOn ->
                                    viewModel.saveTask(
                                        title = title,
                                        notes = notes,
                                        categoryKey = categoryKey,
                                        priority = priority,
                                        dueDateTimeMillis = dueMillis,
                                        reminderEnabled = reminderOn
                                    )
                                    currentScreenName = AppScreen.HOME.name
                                }
                            )

                            AppScreen.GUIDE -> GuideScreen(
                                onBackToHome = navigateToHome,
                                onAddTaskClick = navigateToAddNew
                            )
                        }
                    }
                }
            }
        }
    }
}
