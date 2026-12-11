package com.parkgolf.score.ui.common

import android.app.Application
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.parkgolf.score.App
import com.parkgolf.score.R

/** 경기 효과음 재생. 짧은 효과음용 SoundPool을 lazy 생성·로드하고, soundEnabled일 때만 재생.
 *  싱글턴이라 앱 프로세스 수명과 함께 유지(사운드 2개 소량이라 명시적 release 없음). */
object GameSounds {
    private var pool: SoundPool? = null
    private var holeInId = 0
    private var completeId = 0
    private val loaded = HashSet<Int>()

    /** 홀 입력 화면 진입 시 미리 로드해 첫 재생 지연/누락을 줄인다. */
    fun preload(context: Context) = ensureLoaded(context)

    fun holeIn(context: Context) = play(context, holeIn = true)

    fun complete(context: Context) = play(context, holeIn = false)

    private fun ensureLoaded(context: Context) {
        if (pool != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sp = SoundPool.Builder().setMaxStreams(2).setAudioAttributes(attrs).build()
        sp.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loaded.add(sampleId) // 로드 성공분만 재생 가능
        }
        val app = context.applicationContext
        holeInId = sp.load(app, R.raw.holein, 1)
        completeId = sp.load(app, R.raw.golfclap, 1)
        pool = sp
    }

    private fun play(context: Context, holeIn: Boolean) {
        if (!App.settings(context.applicationContext as Application).soundEnabled) return
        ensureLoaded(context)
        val id = if (holeIn) holeInId else completeId
        if (id in loaded) pool?.play(id, 1f, 1f, 1, 0, 1f)
    }
}
