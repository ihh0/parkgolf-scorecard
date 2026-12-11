package com.parkgolf.score.ui.common

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** 홀 내비게이션 햅틱 피드백. 이전/다음/완료를 서로 다른 패턴으로 제공.
 *  진폭은 130(최대 255의 절반)으로 명시; 진폭 제어 미지원 기기는 길이로 체감↑. */
object Haptics {
    private const val AMPLITUDE = 130

    private fun vibrator(context: Context): Vibrator? {
        val v = if (Build.VERSION.SDK_INT >= 31) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        return v.takeIf { it.hasVibrator() }
    }

    /** 다음 홀: 단발 틱(강화). */
    fun next(context: Context) = oneShot(context, 70L)

    /** 이전 홀: 더블 틱(다음과 구분, 강화). */
    fun prev(context: Context) =
        waveform(context, longArrayOf(0, 45, 50, 45), intArrayOf(0, AMPLITUDE, 0, AMPLITUDE))

    /** 게임 완료: 길고 묵직한 단발(200ms). */
    fun complete(context: Context) = oneShot(context, 200L)

    private fun oneShot(context: Context, ms: Long) {
        val v = vibrator(context) ?: return
        if (Build.VERSION.SDK_INT >= 26) {
            v.vibrate(VibrationEffect.createOneShot(ms, AMPLITUDE))
        } else {
            @Suppress("DEPRECATION") v.vibrate(ms)
        }
    }

    private fun waveform(context: Context, timings: LongArray, amplitudes: IntArray) {
        val v = vibrator(context) ?: return
        if (Build.VERSION.SDK_INT >= 26) {
            v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION") v.vibrate(timings, -1)
        }
    }
}
