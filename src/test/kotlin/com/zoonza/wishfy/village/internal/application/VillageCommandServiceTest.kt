package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.village.internal.application.dto.JoinVillageCommand
import com.zoonza.wishfy.village.internal.application.dto.LeaveVillageCommand
import com.zoonza.wishfy.village.internal.domain.VillageErrorCode
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.fake.FakeVillageRepository
import com.zoonza.wishfy.village.internal.fixture.CreateVillageCommandFixture.createVillageCommand
import com.zoonza.wishfy.village.internal.fixture.VillageFixture.village
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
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
            val villageId = villageCommandService.create(createVillageCommand(ownerId = 1L, villageName = "행복마을"))

            val village = villageRepository.findById(villageId).shouldNotBeNull()
            village.ownerId shouldBe 1L
            village.villageName shouldBe VillageName("행복마을")
        }

        @Test
        fun `마을을 생성하면 촌장이 주민으로 함께 저장된다`() {
            villageCommandService.create(createVillageCommand(ownerId = 1L))

            val village = villageRepository.findAllByOwnerId(1L).single()
            village.residents.map { it.memberId } shouldContainExactlyInAnyOrder listOf(1L)
        }

        @Test
        fun `마을을 2개 가진 회원은 마을을 하나 더 생성할 수 있다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L))
            villageRepository.save(village(id = 2L, ownerId = 1L))

            villageCommandService.create(createVillageCommand(ownerId = 1L))

            villageRepository.countByOwnerId(1L) shouldBe 3L
        }

        @Test
        fun `마을을 3개 가진 회원은 마을을 더 생성할 수 없다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L))
            villageRepository.save(village(id = 2L, ownerId = 1L))
            villageRepository.save(village(id = 3L, ownerId = 1L))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.create(createVillageCommand(ownerId = 1L))
            }

            exception.errorCode shouldBe VillageErrorCode.CREATION_LIMIT_REACHED
            villageRepository.countByOwnerId(1L) shouldBe 3L
        }

        @Test
        fun `다른 회원이 가진 마을 수는 생성 제한에 포함되지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 2L))
            villageRepository.save(village(id = 2L, ownerId = 2L))
            villageRepository.save(village(id = 3L, ownerId = 2L))

            villageCommandService.create(createVillageCommand(ownerId = 1L))

            villageRepository.countByOwnerId(1L) shouldBe 1L
        }

        @Test
        fun `마을 이름 형식이 올바르지 않으면 마을을 생성할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.create(createVillageCommand(villageName = "행복 마을!"))
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_NAME

            villageRepository.count() shouldBe 0
        }
    }

    @Nested
    @DisplayName("마을 참여")
    inner class Join {
        @Test
        fun `마을에 참여하면 주민으로 추가된다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L))

            villageCommandService.join(JoinVillageCommand(villageId = 1L, memberId = 2L))

            villageRepository.findById(1L).shouldNotBeNull()
                .residents.map { it.memberId } shouldContainExactlyInAnyOrder listOf(1L, 2L)
        }

        @Test
        fun `존재하지 않는 마을에는 참여할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.join(JoinVillageCommand(villageId = 999L, memberId = 2L))
            }

            exception.errorCode shouldBe VillageErrorCode.NOT_FOUND
        }

        @Test
        fun `정원이 찬 마을에는 참여할 수 없다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, residentIds = listOf(1L, 2L, 3L, 4L, 5L)))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.join(JoinVillageCommand(villageId = 1L, memberId = 6L))
            }

            exception.errorCode shouldBe VillageErrorCode.RESIDENT_LIMIT_REACHED
        }
    }

    @Nested
    @DisplayName("마을 나가기")
    inner class Leave {
        @Test
        fun `마을을 나가면 주민 목록에서 빠진다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, residentIds = listOf(1L, 2L)))

            villageCommandService.leave(LeaveVillageCommand(villageId = 1L, memberId = 2L))

            villageRepository.findById(1L).shouldNotBeNull()
                .residents.map { it.memberId } shouldContainExactlyInAnyOrder listOf(1L)
        }

        @Test
        fun `존재하지 않는 마을은 나갈 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.leave(LeaveVillageCommand(villageId = 999L, memberId = 2L))
            }

            exception.errorCode shouldBe VillageErrorCode.NOT_FOUND
        }

        @Test
        fun `촌장은 마을을 나갈 수 없다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, residentIds = listOf(1L, 2L)))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.leave(LeaveVillageCommand(villageId = 1L, memberId = 1L))
            }

            exception.errorCode shouldBe VillageErrorCode.OWNER_CANNOT_LEAVE
        }
    }
}
