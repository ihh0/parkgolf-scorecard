package com.parkgolf.score.ui.common

import kotlin.math.ln
import kotlin.math.roundToInt

/** 한 단계 전환에 필요한 핀치 배율 비(약 18% 변화 = 1단계). */
const val FONT_ZOOM_STEP_RATIO = 1.18f

/**
 * 제스처 시작 단계(startOrdinal)와 시작 이후 누적 배율(spanScale)로 목표 단계 ordinal을 구한다.
 * 절대 기준(시작 단계)에서 계산하므로 확대/축소 왕복 시 드리프트가 없다. [0, maxOrdinal]로 클램프.
 */
fun targetOrdinalFor(startOrdinal: Int, spanScale: Float, maxOrdinal: Int): Int {
    if (spanScale <= 0f) return 0.coerceIn(0, maxOrdinal)
    val delta = (ln(spanScale.toDouble()) / ln(FONT_ZOOM_STEP_RATIO.toDouble())).roundToInt()
    return (startOrdinal + delta).coerceIn(0, maxOrdinal)
}
