package com.kom2.motiondiary.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 月次の振り返りコメントを保存する Entity。
 */
@Entity(tableName = "monthly_reflections")
data class MonthlyReflection(
    @PrimaryKey
    val yearMonth: Int,
    val prompt: String,
    val sourceJson: String,
    val comment: String,
    val createdAt: Long
)
