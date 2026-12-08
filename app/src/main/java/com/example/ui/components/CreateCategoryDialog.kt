package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryIconKey
import com.example.data.CustomCategoryEntity
import com.example.data.TaskCategory

fun builtInCategoryIcon(category: TaskCategory): ImageVector = when (category) {
    TaskCategory.PERSONAL -> Icons.Rounded.PersonOutline
    TaskCategory.WORK -> Icons.Rounded.WorkOutline
    TaskCategory.SHOPPING -> Icons.Rounded.ShoppingBag
    TaskCategory.STUDY -> Icons.Rounded.Book
    TaskCategory.HEALTH -> Icons.Rounded.FavoriteBorder
}

fun customCategoryIcon(iconKey: CategoryIconKey): ImageVector = when (iconKey) {
    CategoryIconKey.TAG -> Icons.AutoMirrored.Rounded.Label
    CategoryIconKey.STAR -> Icons.Rounded.StarOutline
    CategoryIconKey.HOME -> Icons.Rounded.Home
    CategoryIconKey.FAMILY -> Icons.Rounded.Groups
    CategoryIconKey.FINANCE -> Icons.Rounded.AccountBalanceWallet
    CategoryIconKey.TRAVEL -> Icons.Rounded.DirectionsCar
    CategoryIconKey.EVENT -> Icons.Rounded.Event
    CategoryIconKey.IDEA -> Icons.Rounded.Lightbulb
}

@Composable
fun resolveCategoryLabelAndIcon(
    categoryKey: String,
    customCategories: List<CustomCategoryEntity>
): Pair<String, ImageVector> {
    val builtIn = TaskCategory.fromNameOrNull(categoryKey)
    if (builtIn != null) {
        return stringResource(builtIn.labelRes) to builtInCategoryIcon(builtIn)
    }
    val customName = TaskCategory.extractCustomName(categoryKey)
    if (customName != null) {
        val matched = customCategories.firstOrNull { it.name.equals(customName, ignoreCase = true) }
        val icon = customCategoryIcon(matched?.icon ?: CategoryIconKey.TAG)
        return customName to icon
    }
    return stringResource(TaskCategory.PERSONAL.labelRes) to builtInCategoryIcon(TaskCategory.PERSONAL)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateCategoryDialog(
    existingCategoryNames: Set<String>,
    onDismiss: () -> Unit,
    onCreate: (name: String, iconKey: CategoryIconKey) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var selectedIconName by rememberSaveable { mutableStateOf(CategoryIconKey.TAG.name) }
    var errorRes by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectedIcon = CategoryIconKey.fromName(selectedIconName)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_new_category_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorRes = null
                    },
                    placeholder = { Text(stringResource(R.string.dialog_new_category_hint)) },
                    singleLine = true,
                    isError = errorRes != null,
                    supportingText = errorRes?.let { res -> { Text(stringResource(res)) } },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_category_name_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.dialog_new_category_icon),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryIconKey.entries.forEach { iconOption ->
                        val isSelected = iconOption == selectedIcon
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedIconName = iconOption.name }
                                .testTag("category_icon_${iconOption.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = customCategoryIcon(iconOption),
                                    contentDescription = iconOption.name,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    when {
                        trimmed.isEmpty() -> errorRes = R.string.error_empty_category
                        existingCategoryNames.any { it.equals(trimmed, ignoreCase = true) } ->
                            errorRes = R.string.error_duplicate_category
                        else -> onCreate(trimmed, selectedIcon)
                    }
                },
                modifier = Modifier.testTag("confirm_create_category_button")
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_create_category_button")
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
