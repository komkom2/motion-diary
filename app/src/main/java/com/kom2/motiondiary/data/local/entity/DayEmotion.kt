package com.kom2.motiondiary.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
/**
 * DayEmotion
 *
 * 日付ごとの気分（猫画像の種類インデックス）を保存する Room Entity。
 * [colorInt] カラム名は互換のため維持し、0..4 のインデックス
 * （sad, angry, normal, content, happy の順）を保存する。
 */
@Entity(tableName = "day_emotions")
data class DayEmotion(

    /**
     * 日付（YYYYMMDD形式）
     *
     * 例:
     * 20260308
     *
     * 1日につき1レコードなので PrimaryKey にしている
     */
    @PrimaryKey
    val date: Int,

    /**
     * 気分画像のインデックス（0: sad … 4: happy）
     */
    val colorInt: Int
)
