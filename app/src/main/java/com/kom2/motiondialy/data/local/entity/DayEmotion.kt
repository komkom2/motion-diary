package com.kom2.motiondialy.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "day_emotions")
data class DayEmotion(
    /** Date as YYYYMMDD */
    @PrimaryKey
    val date: Int,
    /** Android Color as Int (e.g. Color.Blue.toArgb()) */
    val colorInt: Int
)
