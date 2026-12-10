package com.parkgolf.score.ui.common

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import android.view.ContextThemeWrapper
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TextView
import com.google.android.material.color.MaterialColors
import com.parkgolf.score.App
import com.parkgolf.score.R
import com.parkgolf.score.domain.RecordFormat
import com.parkgolf.score.domain.ScorecardShareText
import com.parkgolf.score.domain.model.Round
import com.parkgolf.score.ui.settings.ThemeCatalog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 라운드를 '요약 헤더 + 전체 점수표'의 밝은 PNG용 Bitmap으로 렌더한다.
 *  night-off + fontScale=1.0 강제 컨텍스트에서 그려 다크 모드/큰 글꼴 영향을 배제하고,
 *  사용자가 고른 강조색(테마)은 유지한다. */
object ScorecardImage {
    fun render(context: Context, round: Round): Bitmap {
        val app = context.applicationContext as Application
        val themeRes = ThemeCatalog.styleFor(App.settings(app).themeKey)
        val cfg = Configuration(context.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_NO
            fontScale = 1.0f
        }
        val themed = ContextThemeWrapper(context.createConfigurationContext(cfg), themeRes)
        val d = themed.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * d).toInt()

        val fg = MaterialColors.getColor(themed, R.attr.parkForeground, Color.BLACK)
        val muted = MaterialColors.getColor(themed, R.attr.parkMutedForeground, Color.GRAY)
        val primary = MaterialColors.getColor(themed, R.attr.parkPrimary, Color.BLACK)
        val border = MaterialColors.getColor(themed, R.attr.parkBorder, Color.LTGRAY)

        val root = LinearLayout(themed).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }

        // 앱명
        root.addView(TextView(themed).apply {
            text = themed.getString(R.string.app_name)
            setTextColor(primary); textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
        })
        // 코스 · 날짜
        val dateText = SimpleDateFormat("yyyy년 M월 d일", Locale.KOREA).format(Date(round.date))
        root.addView(TextView(themed).apply {
            text = "${RecordFormat.courseLabel(round)} · $dateText"
            setTextColor(muted); textSize = 13f
            setPadding(0, dp(2), 0, dp(12))
        })
        // 참가자 요약(최저 타수 강조)
        ScorecardShareText.playerLines(round).forEach { line ->
            root.addView(TextView(themed).apply {
                text = "${line.name}   ${line.total}타 (${line.relLabel})"
                textSize = 15f
                setPadding(0, dp(1), 0, dp(1))
                if (line.isBest) {
                    setTextColor(primary); setTypeface(typeface, Typeface.BOLD)
                } else {
                    setTextColor(fg)
                }
            })
        }
        // 구분선
        root.addView(View(themed).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, d.toInt().coerceAtLeast(1)
            ).apply { topMargin = dp(12); bottomMargin = dp(12) }
            setBackgroundColor(border)
        })
        // 전체 점수표(기존 렌더 재사용, 읽기 전용)
        val table = TableLayout(themed).apply { setBackgroundColor(Color.WHITE) }
        ScoreTable.render(table, round, null)
        root.addView(table)

        // 콘텐츠 실제 크기로 measure/layout (긴 표/4인도 온전히)
        val spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        root.measure(spec, spec)
        val w = root.measuredWidth.coerceAtLeast(1)
        val h = root.measuredHeight.coerceAtLeast(1)
        root.layout(0, 0, w, h)

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE) // 투명 영역 방지
        root.draw(canvas)
        return bmp
    }
}
