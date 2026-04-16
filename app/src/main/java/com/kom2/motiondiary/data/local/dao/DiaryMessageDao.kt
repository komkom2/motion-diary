package com.kom2.motiondiary.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kom2.motiondiary.data.local.entity.DiaryMessage
import kotlinx.coroutines.flow.Flow
/**
 * DiaryMessageDao
 *
 * 日記メッセージをデータベース（Room）から取得・保存・更新・削除するためのDAO
 * diary_messages テーブルに対するデータ操作を定義している。
 */
@Dao
interface DiaryMessageDao {

    /**
     * 指定した日付のメッセージ一覧を取得する
     *
     * 表示順序
     * 1. sortOrder（手動並び順）
     * 2. timestamp（作成時間）
     *
     * Flowで返すことで、データが更新されたらUIが自動更新される。
     *
     * @param date 日付（例: 20260308）
     */
    @Query("SELECT * FROM diary_messages WHERE date = :date ORDER BY sortOrder ASC, timestamp ASC")
    fun getMessagesByDate(date: Int): Flow<List<DiaryMessage>>

    /**
     * メッセージが1件以上ある日付一覧を取得する
     *
     * カレンダー上で「履歴あり」表示に使用する。
     */
    @Query("SELECT DISTINCT date FROM diary_messages")
    fun getDatesWithMessages(): Flow<List<Int>>

    /**
     * メッセージをデータベースへ保存する
     *
     * 同じIDのデータが存在する場合は上書きされる。
     *
     * @param message 保存するメッセージ
     * @return 挿入されたレコードのID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: DiaryMessage): Long

    /**
     * 既存メッセージを更新する
     *
     * 主に
     * ・メッセージ編集
     * ・タイムスタンプ変更
     * などで使用される。
     *
     * @param message 更新するメッセージ
     */
    @Update
    suspend fun update(message: DiaryMessage)

    /**
     * 指定したIDのメッセージを削除する
     *
     * @param id メッセージID
     */
    @Query("DELETE FROM diary_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    /**
     * 指定した日付のメッセージをすべて削除する
     *
     * 「その日のメモを全削除」機能で使用される。
     *
     * @param date 対象日付
     */
    @Query("DELETE FROM diary_messages WHERE date = :date")
    suspend fun deleteAllByDate(date: Int)

    /**
     * メッセージ本文から検索する
     *
     * LIKE検索で部分一致を行う。
     *
     * 並び順
     * 1. 日付（新しい順）
     * 2. sortOrder
     * 3. timestamp
     *
     * @param query 検索キーワード
     */
    @Query("SELECT * FROM diary_messages WHERE text LIKE '%' || :query || '%' ORDER BY date DESC, sortOrder ASC, timestamp ASC")
    suspend fun searchByText(query: String): List<DiaryMessage>
}