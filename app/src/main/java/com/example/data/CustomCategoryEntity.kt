package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val iconKey: String = CategoryIconKey.TAG.name,
    val createdAt: Long = System.currentTimeMillis()
) {
    val categoryKey: String
        get() = TaskCategory.customKey(name)

    val icon: CategoryIconKey
        get() = CategoryIconKey.fromName(iconKey)
}
