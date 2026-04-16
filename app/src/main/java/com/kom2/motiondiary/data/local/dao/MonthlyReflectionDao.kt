package com.kom2.motiondiary.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kom2.motiondiary.data.local.entity.MonthlyReflection
import kotlinx.coroutines.flow.Flow

@Dao
interface MonthlyReflectionDao {

    @Query("SELECT * FROM monthly_reflections WHERE yearMonth = :yearMonth")
    fun getByYearMonth(yearMonth: Int): Flow<MonthlyReflection?>

    @Query("SELECT * FROM monthly_reflections WHERE yearMonth = :yearMonth")
    suspend fun findByYearMonth(yearMonth: Int): MonthlyReflection?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reflection: MonthlyReflection)
}
