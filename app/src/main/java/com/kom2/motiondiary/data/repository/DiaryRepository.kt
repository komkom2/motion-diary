package com.kom2.motiondiary.data.repository

import com.kom2.motiondiary.data.local.dao.DayEmotionDao
import com.kom2.motiondiary.data.local.dao.DiaryMessageDao
import com.kom2.motiondiary.data.local.dao.MonthlyReflectionDao
import com.kom2.motiondiary.data.local.entity.DayEmotion
import com.kom2.motiondiary.data.local.entity.DiaryMessage
import com.kom2.motiondiary.data.local.entity.MonthlyReflection
import kotlinx.coroutines.flow.Flow
/**
 * DiaryRepository
 *
 * 日記メッセージと日付感情データをまとめて扱うRepository。
 * ViewModelから呼び出され、DAO（Room）へのアクセスを仲介する役割を持つ。
 */
class DiaryRepository(

    // 日記メッセージテーブル操作用DAO
    private val messageDao: DiaryMessageDao,

    // 日付ごとの感情データ操作用DAO
    private val emotionDao: DayEmotionDao,

    // 月次振り返り保存用DAO
    private val monthlyReflectionDao: MonthlyReflectionDao
) {

    /**
     * 指定日付のメッセージ一覧を取得する
     *
     * Flowを返すため、DBが更新されるとUIも自動更新される。
     */
    fun getMessagesByDate(date: Int): Flow<List<DiaryMessage>> =
        messageDao.getMessagesByDate(date)

    /**
     * メッセージが存在する日付一覧を取得する
     */
    fun getDatesWithMessages(): Flow<List<Int>> =
        messageDao.getDatesWithMessages()

    /**
     * 新しいメッセージを保存する
     *
     * @return 保存されたレコードのID
     */
    suspend fun insertMessage(message: DiaryMessage): Long =
        messageDao.insert(message)

    /**
     * 既存メッセージを更新する
     */
    suspend fun updateMessage(message: DiaryMessage) {
        messageDao.update(message)
    }

    /**
     * 指定IDのメッセージを削除する
     */
    suspend fun deleteMessage(id: Long) {
        messageDao.deleteById(id)
    }

    /**
     * 指定日付のメッセージをすべて削除する
     */
    suspend fun deleteAllMessagesByDate(date: Int) {
        messageDao.deleteAllByDate(date)
    }

    /**
     * 指定日付の感情データを取得する
     */
    fun getEmotionByDate(date: Int): Flow<DayEmotion?> =
        emotionDao.getByDate(date)

    /**
     * すべての日付の感情データを取得する
     *
     * カレンダー画面で各日の色表示に使用される。
     */
    fun getAllEmotions(): Flow<List<DayEmotion>> =
        emotionDao.getAll()

    /**
     * 指定年月の月次コメントを取得する
     */
    fun getMonthlyReflection(yearMonth: Int): Flow<MonthlyReflection?> =
        monthlyReflectionDao.getByYearMonth(yearMonth)

    /**
     * 指定年月の月次コメントを単発で取得する
     */
    suspend fun findMonthlyReflection(yearMonth: Int): MonthlyReflection? =
        monthlyReflectionDao.findByYearMonth(yearMonth)

    /**
     * 月次コメントを保存する
     */
    suspend fun saveMonthlyReflection(reflection: MonthlyReflection) {
        monthlyReflectionDao.insert(reflection)
    }

    /**
     * 感情データを保存する
     *
     * 同じ日付が存在する場合は上書きされる。
     */
    suspend fun saveEmotion(emotion: DayEmotion) {
        emotionDao.insert(emotion)
    }

    /**
     * 指定日付の感情データを削除する
     */
    suspend fun deleteEmotion(date: Int) {
        emotionDao.deleteEmotionByDate(date)
    }

    /**
     * テキスト検索
     *
     * メッセージ本文に検索ワードが含まれるメッセージを取得する。
     * 検索ワードが空の場合は空リストを返す。
     */
    suspend fun searchByText(query: String): List<DiaryMessage> =
        if (query.isBlank()) emptyList()
        else messageDao.searchByText(query.trim())
}
