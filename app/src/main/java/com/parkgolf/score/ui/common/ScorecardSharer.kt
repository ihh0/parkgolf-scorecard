package com.parkgolf.score.ui.common

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import com.parkgolf.score.R
import com.parkgolf.score.domain.ScorecardShareText
import com.parkgolf.score.domain.model.Round
import java.io.File
import java.io.FileOutputStream

/** 라운드 공유 이미지를 캐시에 저장하고 안드로이드 공유 시트(ACTION_SEND)로 공유한다. */
object ScorecardSharer {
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
