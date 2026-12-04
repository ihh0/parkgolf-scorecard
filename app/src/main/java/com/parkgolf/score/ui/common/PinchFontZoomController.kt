package com.parkgolf.score.ui.common

import android.app.Activity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import com.parkgolf.score.R
import com.parkgolf.score.ui.hole.HoleProgressBar
import com.parkgolf.score.ui.settings.FontScaleKey
import com.parkgolf.score.ui.settings.SettingsStore

/**
 * 두 손가락 핀치로 앱 글꼴 단계를 조절한다. 핀치 중에는 인디케이터만 갱신하고(제스처 유지),
 * 손을 뗄 때 단계가 바뀌었으면 SettingsStore에 저장 후 Activity.recreate()로 반영한다.
 */
class PinchFontZoomController(
    private val activity: Activity,
    private val store: SettingsStore,
    private val indicator: View,
    private val label: TextView,
    private val gauge: HoleProgressBar,
) {
    private val maxOrdinal = FontScaleKey.entries.lastIndex
    private var startOrdinal = 0
    private var spanScale = 1f
    private var targetOrdinal = 0
    private var active = false

    private val detector = ScaleGestureDetector(
        activity,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(d: ScaleGestureDetector): Boolean {
                startOrdinal = store.fontScaleKey.ordinal
                spanScale = 1f
                targetOrdinal = startOrdinal
                active = true
                showIndicator(targetOrdinal)
                return true
            }

            override fun onScale(d: ScaleGestureDetector): Boolean {
                spanScale *= d.scaleFactor
                val t = targetOrdinalFor(startOrdinal, spanScale, maxOrdinal)
                if (t != targetOrdinal) {
                    targetOrdinal = t
                    showIndicator(t)
                }
                return true
            }

            override fun onScaleEnd(d: ScaleGestureDetector) = finishGesture()
        },
    )

    /** MainActivity.dispatchTouchEvent에서 호출. 이벤트를 소비하지 않고 추적만 한다. */
    fun onDispatchTouchEvent(ev: MotionEvent) {
        detector.onTouchEvent(ev)
        when (ev.actionMasked) {
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> finishGesture()
        }
    }

    private fun finishGesture() {
        if (!active) return
        active = false
        hideIndicatorSoon()
        if (targetOrdinal != startOrdinal) {
            store.fontScaleKey = FontScaleKey.entries[targetOrdinal]
            activity.recreate()
        }
    }

    private fun showIndicator(ordinal: Int) {
        val key = FontScaleKey.entries[ordinal]
        label.text = activity.getString(R.string.font_zoom_indicator, activity.getString(key.labelRes))
        gauge.setProgress(FontScaleKey.entries.size, ordinal)
        indicator.isVisible = true
    }

    private fun hideIndicatorSoon() {
        indicator.postDelayed({ if (!active) indicator.isVisible = false }, HIDE_DELAY_MS)
    }

    private companion object {
        const val HIDE_DELAY_MS = 600L
    }
}
