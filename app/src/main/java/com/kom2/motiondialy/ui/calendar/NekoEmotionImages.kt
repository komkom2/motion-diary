package com.kom2.motiondialy.ui.calendar

import com.kom2.motiondialy.R

/**
 * カレンダー日付の気分として表示する猫画像（ファイル名が *neko_img で終わる drawable）。
 * 選択 UI の並び: sad → angry → normal → content → happy
 */
object NekoEmotionImages {
    val orderedResIds = listOf(
        R.drawable.sad_neko_img,
        R.drawable.angry_neko_img,
        R.drawable.normal_neko_img,
        R.drawable.content_neko_img,
        R.drawable.happy_neko_img
    )

    val count: Int get() = orderedResIds.size
}
