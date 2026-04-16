package com.kom2.motiondiary.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
/**
 * DiaryMessage
 *
 * 日記メッセージを保存するRoomのEntity（テーブル定義）
 *
 * 1つのメッセージ = 1レコードとして保存される。
 */
@Entity(tableName = "diary_messages")
data class DiaryMessage(

    /**
     * メッセージID
     *
     * autoGenerate = true により
     * データベースが自動でIDを採番する
     */
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /**
     * 日付（YYYYMMDD形式）
     *
     * 例:
     * 20250228
     *
     * この日付ごとにメッセージがグループ化される
     */
    val date: Int,

    /**
     * 日記メッセージ本文
     */
    val text: String,

    /**
     * 作成時間
     *
     * Unixタイムスタンプ（ミリ秒）
     * 例:
     * System.currentTimeMillis()
     */
    val timestamp: Long,

    /**
     * 表示順序
     *
     * 同じ日のメッセージを
     * 任意の順番で並べるために使用
     */
    val sortOrder: Int
)
