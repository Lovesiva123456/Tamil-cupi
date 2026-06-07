package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_openers")
data class SavedOpener(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val category: String, // e.g., "Cinema", "Food", "Traditional", "Humorous", "AI Generated"
    val timestamp: Long = System.currentTimeMillis()
)
