package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val english: String,
    val turkish: String,
    val level: String, // A1, A2, B1, B2
    val isSolved: Boolean = false,
    val isUserAdded: Boolean = false // Track if the user added it themselves
)
