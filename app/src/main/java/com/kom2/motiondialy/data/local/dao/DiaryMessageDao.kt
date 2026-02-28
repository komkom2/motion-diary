package com.kom2.motiondialy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kom2.motiondialy.data.local.entity.DiaryMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryMessageDao {

    @Query("SELECT * FROM diary_messages WHERE date = :date ORDER BY sortOrder ASC, timestamp ASC")
    fun getMessagesByDate(date: Int): Flow<List<DiaryMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: DiaryMessage): Long

    @Update
    suspend fun update(message: DiaryMessage)

    @Query("DELETE FROM diary_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM diary_messages WHERE date = :date")
    suspend fun deleteAllByDate(date: Int)

    @Query("SELECT * FROM diary_messages WHERE text LIKE '%' || :query || '%' ORDER BY date DESC, sortOrder ASC, timestamp ASC")
    suspend fun searchByText(query: String): List<DiaryMessage>
}
