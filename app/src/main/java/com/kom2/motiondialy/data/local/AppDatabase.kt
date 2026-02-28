package com.kom2.motiondialy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kom2.motiondialy.data.local.dao.DayEmotionDao
import com.kom2.motiondialy.data.local.dao.DiaryMessageDao
import com.kom2.motiondialy.data.local.entity.DayEmotion
import com.kom2.motiondialy.data.local.entity.DiaryMessage

@Database(
    entities = [DiaryMessage::class, DayEmotion::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun diaryMessageDao(): DiaryMessageDao
    abstract fun dayEmotionDao(): DayEmotionDao
}
