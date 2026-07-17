package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photos")
data class Photo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uri: String,
    val title: String,
    val dateMs: Long,
    val locationName: String,
    val isFavorite: Boolean = false,
    val category: String = "Uncategorized"
)
