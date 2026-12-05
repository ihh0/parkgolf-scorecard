package com.parkgolf.score.ui.history

import android.content.Context
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.view.isVisible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.parkgolf.score.R
import com.parkgolf.score.databinding.ViewPlayerScoreRowBinding
import com.parkgolf.score.domain.RecordFormat
import com.parkgolf.score.domain.model.Round
import com.parkgolf.score.ui.hole.ParColors

/**
 * 한 홀의 참가자 점수를 편집하는 다이얼로그. 저장 시 참가자별 새 점수 리스트를 콜백한다.
 * 점수는 다이얼로그 내 임시값으로만 변경되고, 저장 전까지 Round는 바뀌지 않는다.
 */
object HoleScoreEditDialog {
    fun show(
        context: Context,
        inflater: LayoutInflater,
        round: Round,
        holeIndex: Int,
        onSave: (newScores: List<Int>) -> Unit,
    ) {
        val hole = round.holes[holeIndex]
        val density = context.resources.displayMetrics.density
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * density).toInt()
            setPadding(pad, pad, pad, 0)
        }
        // 현재 점수(없으면 par)로 시작, 최소 1.
        val temp = IntArray(round.players.size) { p ->
            (round.scores[p][holeIndex] ?: hole.par).coerceAtLeast(1)
        }
        round.players.indices.forEach { p ->
            val rb = ViewPlayerScoreRowBinding.inflate(inflater, container, false)
            rb.tvPlayer.text = round.players[p]
            rb.tvCumulative.isVisible = false
            fun refresh() {
                rb.tvScore.text = temp[p].toString()
                val diff = temp[p] - hole.par
                rb.tvBadge.text = RecordFormat.badgeText(diff)
                rb.tvBadge.setTextColor(ParColors.colorFor(context, diff))
            }
            rb.btnPlus.setOnClickListener { temp[p] = temp[p] + 1; refresh() }
            rb.btnMinus.setOnClickListener { temp[p] = (temp[p] - 1).coerceAtLeast(1); refresh() }
            refresh()
            container.addView(rb.root)
        }
        MaterialAlertDialogBuilder(context)
            .setTitle(context.getString(R.string.hole_par_header, hole.holeNo, hole.par))
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save) { _, _ -> onSave(temp.toList()) }
            .show()
    }
}
