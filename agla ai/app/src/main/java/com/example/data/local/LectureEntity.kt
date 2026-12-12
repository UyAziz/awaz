package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lectures")
data class LectureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val topic: String,
    val createdAtMillis: Long,
    val durationSeconds: Long,
    val audioFilePath: String?,
    val transcript: String,
    val summary: String,
    val keyPointsJson: String,
    val keywordsJson: String,
    val engineUsed: String
)
