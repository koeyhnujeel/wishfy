package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.village.internal.domain.VillageErrorCode
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.domain.VillageVisibility
import com.zoonza.wishfy.village.internal.fake.FakeVillageRepository
import com.zoonza.wishfy.village.internal.fixture.CreateVillageCommandFixture.createVillageCommand
import com.zoonza.wishfy.village.internal.fixture.VillageFixture.village
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class VillageCommandServiceTest {
    private lateinit var villageRepository: FakeVillageRepository
    private lateinit var villageCommandService: VillageCommandService

    @BeforeEach
    fun setUp() {
        villageRepository = FakeVillageRepository()
        villageCommandService = VillageCommandService(villageRepository)
    }

    @Nested
    @DisplayName("마을 생성")
    inner class Create {
        @Test
        fun `마을을 생성하면 마을이 저장되고 마을 id를 돌려준다`() {
            val villageId = villageCommandService.create(
                createVillageCommand(ownerId = 1L, villageName = "행복마을", visibility = "FRIENDS_ONLY")
            )

            val village = villageRepository.findById(villageId).shouldNotBeNull()
            village.ownerId shouldBe 1L
            village.villageName shouldBe VillageName("행복마을")
            village.visibility shouldBe VillageVisibility.FRIENDS_ONLY
        }

        @Test
        fun `이미 마을을 가진 회원은 마을을 더 생성할 수 없다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.create(createVillageCommand(ownerId = 1L))
            }

            exception.errorCode shouldBe VillageErrorCode.ALREADY_OWNS_VILLAGE
            villageRepository.count() shouldBe 1
        }

        @Test
        fun `마을이 있는지는 회원별로 판단한다`() {
            villageRepository.save(village(id = 1L, ownerId = 2L))

            villageCommandService.create(createVillageCommand(ownerId = 1L))

            villageRepository.count() shouldBe 2
        }

        @Test
        fun `마을 이름 형식이 올바르지 않으면 마을을 생성할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.create(createVillageCommand(villageName = "행복 마을!"))
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_NAME

            villageRepository.count() shouldBe 0
        }

        @Test
        fun `공개 범위가 올바르지 않으면 마을을 생성할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.create(createVillageCommand(visibility = "FRIENDS"))
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_VISIBILITY

            villageRepository.count() shouldBe 0
        }
    }
}
