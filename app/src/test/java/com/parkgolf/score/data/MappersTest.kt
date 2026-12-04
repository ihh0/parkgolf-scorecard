package com.parkgolf.score.data

import com.google.common.truth.Truth.assertThat
import com.parkgolf.score.domain.model.HoleSpec
import com.parkgolf.score.domain.model.Round
import com.parkgolf.score.domain.model.RoundStatus
import org.junit.Test

class MappersTest {
    private fun sampleRound(lastEditedAt: Long?) = Round(
        id = 7, date = 100L, venueName = "V", players = listOf("나"),
        holes = listOf(HoleSpec("A", 1, 3)),
        scores = listOf(listOf<Int?>(3)),
        status = RoundStatus.COMPLETED,
        lastEditedAt = lastEditedAt,
    )

    @Test fun roundTrip_preservesLastEditedAt_value() {
        assertThat(sampleRound(1234L).toEntity().toDomain().lastEditedAt).isEqualTo(1234L)
    }

    @Test fun roundTrip_preservesLastEditedAt_null() {
        assertThat(sampleRound(null).toEntity().toDomain().lastEditedAt).isNull()
    }

    @Test fun roundTrip_preservesCoreFields() {
        val back = sampleRound(5L).toEntity().toDomain()
        assertThat(back.id).isEqualTo(7)
        assertThat(back.players).isEqualTo(listOf("나"))
        assertThat(back.status).isEqualTo(RoundStatus.COMPLETED)
    }
}
