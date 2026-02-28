package com.kom2.motiondialy.util

import java.util.Locale

enum class AppLanguage(val code: String, val locale: Locale) {
    JA("ja", Locale.JAPAN),
    EN("en", Locale.ENGLISH)
}

fun String?.toAppLanguage(): AppLanguage = when (this) {
    AppLanguage.EN.code -> AppLanguage.EN
    else -> AppLanguage.JA
}

