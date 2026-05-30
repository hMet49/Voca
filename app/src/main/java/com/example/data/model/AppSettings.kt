package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val isDarkMode: Boolean = false, // starts in light or dark mode depending on preference, we will default to false or system, but we let user toggle it
    val isNotificationsEnabled: Boolean = true
)
