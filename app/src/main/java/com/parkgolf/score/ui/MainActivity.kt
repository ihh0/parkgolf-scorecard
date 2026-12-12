package com.parkgolf.score.ui

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.parkgolf.score.App
import com.parkgolf.score.R
import com.parkgolf.score.ui.common.PinchFontZoomController
import com.parkgolf.score.ui.settings.SettingsStore
import com.parkgolf.score.ui.settings.ThemeCatalog

class MainActivity : AppCompatActivity() {
    private lateinit var pinchZoom: PinchFontZoomController

    override fun attachBaseContext(newBase: Context) {
        // 앱 내 글꼴 배율을 절대값으로 적용(시스템 글꼴 설정 대신).
        val config = Configuration(newBase.resources.configuration)
        config.fontScale = SettingsStore(newBase).fontScaleKey.multiplier
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(ThemeCatalog.styleFor(App.settings(application).themeKey))
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false) // edge-to-edge 명시(버전 간 일관)
        setContentView(R.layout.activity_main)

        // 시스템 바(+컷아웃) 영역만큼 콘텐츠에 패딩 → 모든 화면 겹침 방지(전역 1곳).
        // 상단 인셋만큼 상태바 밴드(parkPrimary) 높이를 맞춰 테마 강조색으로 채운다.
        val navHost = findViewById<View>(R.id.nav_host)
        val statusBarScrim = findViewById<View>(R.id.statusBarScrim)
        ViewCompat.setOnApplyWindowInsetsListener(navHost) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            statusBarScrim.layoutParams = statusBarScrim.layoutParams.apply { height = bars.top }
            WindowInsetsCompat.CONSUMED
        }

        pinchZoom = PinchFontZoomController(
            activity = this,
            store = App.settings(application),
            indicator = findViewById(R.id.fontZoomIndicator),
            label = findViewById(R.id.tvZoomLabel),
            gauge = findViewById(R.id.zoomGauge),
        )
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (::pinchZoom.isInitialized && App.settings(application).pinchZoomEnabled) {
            pinchZoom.onDispatchTouchEvent(ev)
        }
        return super.dispatchTouchEvent(ev)
    }
}
