package com.zoonza.wishfy.village.internal.domain

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class VillageTest {

    @Test
    fun `마을을 생성하면 입력한 주인과 이름과 공개 범위를 가진 마을이 만들어진다`() {
        val village = Village.create(
            ownerId = 1L,
            villageName = VillageName("행복마을"),
            visibility = VillageVisibility.FRIENDS_ONLY,
        )

        village.ownerId shouldBe 1L
        village.villageName shouldBe VillageName("행복마을")
        village.visibility shouldBe VillageVisibility.FRIENDS_ONLY
    }
}
