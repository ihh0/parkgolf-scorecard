package com.parkgolf.score.domain

import com.google.common.truth.Truth.assertThat
import com.parkgolf.score.domain.model.HoleSpec
import com.parkgolf.score.domain.model.Round
import com.parkgolf.score.domain.model.RoundStatus
import org.junit.Test

class ScorecardShareTextTest {
    private fun round(
        players: List<String>,
        scores: List<List<Int?>>,
        pars: List<Int>,
        venue: String = "구장",
    ) = Round(
        id = 1, date = 0L, venueName = venue,
        players = players,
        holes = pars.mapIndexed { i, par -> HoleSpec("", i + 1, par) },
        scores = scores,
        status = RoundStatus.COMPLETED,
    )

    @Test fun playerLines_singleBest_marksLowestTotal() {
        val r = round(
            players = listOf("홍길동", "김철수"),
            scores = listOf(List(9) { 3 }, listOf(6, 3, 3, 3, 3, 3, 3, 3, 3)),
            pars = List(9) { 3 },
        )
        val lines = ScorecardShareText.playerLines(r)
        assertThat(lines.map { it.name }).containsExactly("홍길동", "김철수").inOrder()
        assertThat(lines[0].total).isEqualTo(27)
        assertThat(lines[0].relLabel).isEqualTo("E")
        assertThat(lines[0].isBest).isTrue()
        assertThat(lines[1].total).isEqualTo(30)
        assertThat(lines[1].relLabel).isEqualTo("+3")
        assertThat(lines[1].isBest).isFalse()
    }

    @Test fun playerLines_tie_marksAllLowest() {
        val r = round(
            players = listOf("A", "B"),
            scores = listOf(List(9) { 3 }, List(9) { 3 }),
            pars = List(9) { 3 },
        )
        assertThat(ScorecardShareText.playerLines(r).all { it.isBest }).isTrue()
    }

    @Test fun playerLines_singlePlayer_isBest() {
        val r = round(
            players = listOf("A"),
            scores = listOf(List(9) { 3 }),
            pars = List(9) { 3 },
        )
        assertThat(ScorecardShareText.playerLines(r).single().isBest).isTrue()
    }

    @Test fun playerLines_underPar_label() {
        val r = round(
            players = listOf("A"),
            scores = listOf(listOf(1, 3, 3, 3, 3, 3, 3, 3, 3)),
            pars = List(9) { 3 },
        )
        val line = ScorecardShareText.playerLines(r).single()
        assertThat(line.total).isEqualTo(25)
        assertThat(line.relLabel).isEqualTo("-2")
    }

    @Test fun caption_formatsCourseBestAndAppName() {
        val r = round(
            players = listOf("홍길동", "김철수"),
            scores = listOf(List(9) { 3 }, listOf(6, 3, 3, 3, 3, 3, 3, 3, 3)),
            pars = List(9) { 3 },
            venue = "○○파크골프장",
        )
        val best = ScorecardShareText.playerLines(r).first { it.isBest }
        val caption = ScorecardShareText.caption(r, "간단 파크골프 스코어카드", best)
        assertThat(caption).isEqualTo("○○파크골프장 · 홍길동 27타(E) — 간단 파크골프 스코어카드")
    }
}
