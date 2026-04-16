package com.kom2.motiondiary.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kom2.motiondiary.data.local.entity.DayEmotion
import kotlinx.coroutines.flow.Flow
/**
 * DayEmotionDao
 *
 * 日付ごとの感情カラーをデータベースで操作するDAO（Data Access Object）
 * Roomを通して day_emotions テーブルにアクセスする。
 */
@Dao
interface DayEmotionDao {

    /**
     * 指定した日付の感情データを取得する
     *
     * @param date 日付（Int形式：例 20260308）
     * @return 該当日の感情データ（存在しない場合はnull）
     */
    @Query("SELECT * FROM day_emotions WHERE date = :date")
    fun getByDate(date: Int): Flow<DayEmotion?>

    /**
     * すべての日付の感情データを取得する
     *
     * カレンダー画面で
     * 「どの日にどの色が付いているか」を表示するために使う。
     */
    @Query("SELECT * FROM day_emotions")
    fun getAll(): Flow<List<DayEmotion>>

    /**
     * 感情データを保存する
     *
     * 同じ日付のデータが既に存在する場合は
     * 新しいデータで上書きする（REPLACE）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(emotion: DayEmotion)

    /**
     * 指定した日付の感情データを削除する
     *
     * @param date 削除対象の日付
     */
    @Query("DELETE FROM day_emotions WHERE date = :date")
    suspend fun deleteEmotionByDate(date: Int)
}