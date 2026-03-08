package com.kom2.motiondialy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kom2.motiondialy.data.local.dao.DayEmotionDao
import com.kom2.motiondialy.data.local.dao.DiaryMessageDao
import com.kom2.motiondialy.data.local.entity.DayEmotion
import com.kom2.motiondialy.data.local.entity.DiaryMessage
/**
 * AppDatabase
 *
 * アプリで使用するRoomデータベースの定義クラス。
 *
 * 役割
 * ・データベースに含まれるテーブル(Entity)を登録
 * ・DAO(Data Access Object)を提供
 */
@Database(

    // このデータベースで使用するテーブル
    entities = [
        DiaryMessage::class, // 日記メッセージテーブル
        DayEmotion::class    // 日付ごとの感情カラーテーブル
    ],

    // データベースのバージョン
    // スキーマ変更時はここを増やす
    version = 1,

    // スキーマ履歴をエクスポートするか
    // 今回は使用しないので false
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * 日記メッセージDAOを取得
     *
     * メッセージの
     * ・取得
     * ・保存
     * ・更新
     * ・削除
     * を行う
     */
    abstract fun diaryMessageDao(): DiaryMessageDao

    /**
     * 日付感情DAOを取得
     *
     * カレンダーの
     * 「その日の色」
     * を管理する
     */
    abstract fun dayEmotionDao(): DayEmotionDao
}
