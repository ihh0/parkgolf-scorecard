package com.parkgolf.score.ui.common

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.parkgolf.score.R
import com.parkgolf.score.domain.ScorecardShareText
import com.parkgolf.score.domain.model.Round
import java.io.File
import java.io.FileOutputStream

/** 라운드 공유 이미지를 캐시에 저장하고 안드로이드 공유 시트(ACTION_SEND)로 공유하거나, 기기 갤러리에 저장한다. */
object ScorecardSharer {
    /** 공유 이미지를 기기 갤러리(사진)에 저장한다. 성공 시 true.
     *  API 29+는 권한 없이 MediaStore로 저장, API 28↓는 호출 측이 저장소 권한을 보장해야 한다. */
    fun saveToGallery(context: Context, round: Round): Boolean {
        val bmp = ScorecardImage.render(context, round)
        val name = "parkgolf_scorecard_${round.id}_${System.currentTimeMillis()}.png"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/파크골프")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    ?: return false
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "파크골프",
                ).apply { if (!exists()) mkdirs() }
                val file = File(dir, name)
                FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                // 갤러리에 바로 노출되도록 미디어 스캔
                MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("image/png"), null)
                true
            }
        } catch (e: Exception) {
            false
        }
    }

    fun share(context: Context, round: Round) {
        val bmp = ScorecardImage.render(context, round)
        val dir = File(context.cacheDir, "shared_scorecards").apply { mkdirs() }
        val file = File(dir, "scorecard_${round.id}.png") // 라운드별 덮어쓰기
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val best = ScorecardShareText.playerLines(round).first { it.isBest }
        val caption = ScorecardShareText.caption(round, context.getString(R.string.app_name), best)

        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(send, context.getString(R.string.share_scorecard_title))
        )
    }
}
