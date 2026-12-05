package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.village.internal.application.dto.MyVillageResult
import com.zoonza.wishfy.village.internal.domain.VillageType
import com.zoonza.wishfy.village.internal.domain.VillageVisibility
import com.zoonza.wishfy.village.internal.fake.FakeVillageRepository
import com.zoonza.wishfy.village.internal.fixture.VillageFixture.village
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class VillageQueryServiceTest {
    private lateinit var villageRepository: FakeVillageRepository
    private lateinit var villageQueryService: VillageQueryService

    @BeforeEach
    fun setUp() {
        villageRepository = FakeVillageRepository()
        villageQueryService = VillageQueryService(villageRepository)
    }

    @Nested
    @DisplayName("내 마을 조회")
    inner class FindMyVillage {
        @Test
        fun `내 마을의 id와 이름과 공개 범위를 돌려준다`() {
            villageRepository.save(
                village(id = 1L, ownerId = 1L, name = "행복마을", visibility = VillageVisibility.FRIENDS_ONLY)
            )

            villageQueryService.findMyVillage(ownerId = 1L) shouldBe MyVillageResult(
                villageId = 1L,
                name = "행복마을",
                visibility = "FRIENDS_ONLY"
            )
        }

        @Test
        fun `마을이 없으면 null을 돌려준다`() {
            villageQueryService.findMyVillage(ownerId = 1L).shouldBeNull()
        }

        @Test
        fun `다른 회원의 마을은 내 마을로 돌려주지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 2L))

            villageQueryService.findMyVillage(ownerId = 1L).shouldBeNull()
        }

        @Test
        fun `공식 마을이 여러 개 있어도 개인 마을만 내 마을로 돌려준다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, type = VillageType.OFFICIAL))
            villageRepository.save(village(id = 2L, ownerId = 1L, type = VillageType.OFFICIAL))
            villageRepository.save(village(id = 3L, ownerId = 1L, type = VillageType.PERSONAL))

            villageQueryService.findMyVillage(ownerId = 1L).shouldNotBeNull().villageId shouldBe 3L
        }

        @Test
        fun `공식 마을만 있으면 null을 돌려준다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, type = VillageType.OFFICIAL))

            villageQueryService.findMyVillage(ownerId = 1L).shouldBeNull()
        }
    }
}
