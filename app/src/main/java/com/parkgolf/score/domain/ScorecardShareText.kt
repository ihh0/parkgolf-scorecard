package com.parkgolf.score.domain

import com.parkgolf.score.domain.model.Round

/** 공유 이미지/캡션용 순수 포맷 헬퍼. 타수가 낮을수록 좋은 파크골프 규칙. */
object ScorecardShareText {
    data class PlayerLine(
        val name: String,
        val total: Int,
        val relLabel: String,
        val isBest: Boolean,
    )

    /** 참가자별 최종 타수 요약. 최저 타수(동점이면 공동)를 isBest=true로. 경기 순서 유지. */
    fun playerLines(round: Round): List<PlayerLine> {
        val totals = round.players.indices.map { p -> Scoring.total(round.scores[p]) }
        val minTotal = totals.minOrNull()
        return round.players.mapIndexed { p, name ->
            val rel = Scoring.relativeToPar(round.scores[p], round.holes)
            PlayerLine(
                name = name,
                total = totals[p],
                relLabel = Scoring.relationLabel(rel),
                isBest = totals[p] == minTotal,
            )
        }
    }

    /** 공유 시트 EXTRA_TEXT용 한 줄 캡션. */
    fun caption(round: Round, appName: String, best: PlayerLine): String =
        "${RecordFormat.courseLabel(round)} · ${best.name} ${best.total}타(${best.relLabel}) — $appName"
}
