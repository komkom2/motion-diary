package com.kom2.motiondialy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kom2.motiondialy.data.local.entity.DayEmotion
import kotlinx.coroutines.flow.Flow

@Dao
interface DayEmotionDao {

    @Query("SELECT * FROM day_emotions WHERE date = :date")
    fun getByDate(date: Int): Flow<DayEmotion?>

    @Query("SELECT * FROM day_emotions")
    fun getAll(): Flow<List<DayEmotion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(emotion: DayEmotion)

    @Query("DELETE FROM day_emotions WHERE date = :date")
    suspend fun deleteEmotionByDate(date: Int)
}
