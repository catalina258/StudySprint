package com.example.studysprint.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityName: String,
    val plannedSeconds: Int,
    val completedSeconds: Int,
    val completed: Boolean,
    val finishedAtEpochMs: Long
)