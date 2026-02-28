package com.kom2.motiondialy.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_messages")
data class DiaryMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** Date as YYYYMMDD (e.g. 20250228) */
    val date: Int,
    val text: String,
    /** Unix timestamp in milliseconds */
    val timestamp: Long,
    val sortOrder: Int
)
