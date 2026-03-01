package com.kom2.motiondialy.data.repository

import com.kom2.motiondialy.data.local.dao.DayEmotionDao
import com.kom2.motiondialy.data.local.dao.DiaryMessageDao
import com.kom2.motiondialy.data.local.entity.DayEmotion
import com.kom2.motiondialy.data.local.entity.DiaryMessage
import kotlinx.coroutines.flow.Flow

class DiaryRepository(
    private val messageDao: DiaryMessageDao,
    private val emotionDao: DayEmotionDao
) {

    fun getMessagesByDate(date: Int): Flow<List<DiaryMessage>> =
        messageDao.getMessagesByDate(date)

    suspend fun insertMessage(message: DiaryMessage): Long =
        messageDao.insert(message)

    suspend fun updateMessage(message: DiaryMessage) {
        messageDao.update(message)
    }

    suspend fun deleteMessage(id: Long) {
        messageDao.deleteById(id)
    }

    suspend fun deleteAllMessagesByDate(date: Int) {
        messageDao.deleteAllByDate(date)
    }

    fun getEmotionByDate(date: Int): Flow<DayEmotion?> =
        emotionDao.getByDate(date)

    fun getAllEmotions(): Flow<List<DayEmotion>> =
        emotionDao.getAll()

    suspend fun saveEmotion(emotion: DayEmotion) {
        emotionDao.insert(emotion)
    }

    suspend fun deleteEmotion(date: Int) {
        emotionDao.deleteEmotionByDate(date)
    }

    /** Returns messages matching query (text contains), grouped by date for search results. */
    suspend fun searchByText(query: String): List<DiaryMessage> =
        if (query.isBlank()) emptyList()
        else messageDao.searchByText(query.trim())
}
