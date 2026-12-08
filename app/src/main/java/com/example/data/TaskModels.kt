package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class TaskCategory(@StringRes val labelRes: Int) {
    PERSONAL(R.string.category_personal),
    WORK(R.string.category_work),
    SHOPPING(R.string.category_shopping),
    STUDY(R.string.category_study),
    HEALTH(R.string.category_health);

    companion object {
        fun fromName(name: String): TaskCategory =
            entries.firstOrNull { it.name == name } ?: PERSONAL
    }
}

enum class TaskPriority(@StringRes val labelRes: Int, val sortWeight: Int) {
    HIGH(R.string.priority_high, 3),
    MEDIUM(R.string.priority_medium, 2),
    LOW(R.string.priority_low, 1);

    companion object {
        fun fromName(name: String): TaskPriority =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

enum class TaskFilter(@StringRes val labelRes: Int) {
    ALL(R.string.filter_all),
    PENDING(R.string.filter_pending),
    COMPLETED(R.string.filter_completed)
}
