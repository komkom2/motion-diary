package com.kom2.motiondiary.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kom2.motiondiary.data.local.dao.DayEmotionDao
import com.kom2.motiondiary.data.local.dao.DiaryMessageDao
import com.kom2.motiondiary.data.local.dao.MonthlyReflectionDao
import com.kom2.motiondiary.data.local.entity.DayEmotion
import com.kom2.motiondiary.data.local.entity.DiaryMessage
import com.kom2.motiondiary.data.local.entity.MonthlyReflection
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
        DayEmotion::class,   // 日付ごとの感情カラーテーブル
        MonthlyReflection::class
    ],

    // データベースのバージョン
    // スキーマ変更時はここを増やす
    version = 2,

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

    /**
     * 月次振り返りDAOを取得
     */
    abstract fun monthlyReflectionDao(): MonthlyReflectionDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS monthly_reflections (
                        yearMonth INTEGER NOT NULL,
                        prompt TEXT NOT NULL,
                        sourceJson TEXT NOT NULL,
                        comment TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        PRIMARY KEY(yearMonth)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
