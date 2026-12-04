package com.parkgolf.score.ui.settings

import com.parkgolf.score.R

/** 앱 내 글꼴 크기 프리셋. multiplier는 Configuration.fontScale에 절대값으로 적용된다. */
enum class FontScaleKey(val stored: String, val multiplier: Float, val labelRes: Int) {
    NORMAL("normal", 1.0f, R.string.font_normal),
    LARGE("large", 1.15f, R.string.font_large),
    XLARGE("xlarge", 1.3f, R.string.font_xlarge),
    XXLARGE("xxlarge", 1.5f, R.string.font_xxlarge),
    XXXLARGE("xxxlarge", 1.7f, R.string.font_xxxlarge),
    XXXXLARGE("xxxxlarge", 1.9f, R.string.font_xxxxlarge);

    companion object {
        fun fromStored(s: String?): FontScaleKey = entries.firstOrNull { it.stored == s } ?: NORMAL
    }
}
