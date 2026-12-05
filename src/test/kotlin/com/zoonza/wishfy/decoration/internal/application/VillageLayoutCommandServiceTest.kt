package com.zoonza.wishfy.decoration.internal.application

import com.zoonza.wishfy.decoration.internal.domain.VillageLayout
import com.zoonza.wishfy.decoration.internal.fake.FakeVillageLayoutRepository
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class VillageLayoutCommandServiceTest {
    private lateinit var villageLayoutRepository: FakeVillageLayoutRepository
    private lateinit var villageLayoutCommandService: VillageLayoutCommandService

    @BeforeEach
    fun setUp() {
        villageLayoutRepository = FakeVillageLayoutRepository()
        villageLayoutCommandService = VillageLayoutCommandService(villageLayoutRepository)
    }

    @Nested
    @DisplayName("빈 배치 생성")
    inner class CreateEmpty {
        @Test
        fun `마을의 빈 배치를 정해진 지도 크기로 저장한다`() {
            villageLayoutCommandService.createEmpty(villageId = 7L)

            val layout = villageLayoutRepository.findByVillageId(7L).shouldNotBeNull()
            layout.mapSize shouldBe VillageLayout.MAP_SIZE
            layout.objects.shouldBeEmpty()
        }
    }
}
