package com.example.appfilmes.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val youtubeUrl: String,
    val videoId: String, // Extraído da URL
    val watched: Boolean = false,
    val userId: String // Vinculado ao UID do Firebase
)