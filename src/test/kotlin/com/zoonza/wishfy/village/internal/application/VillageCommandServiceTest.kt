package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import com.zoonza.wishfy.village.event.VillageCreated
import com.zoonza.wishfy.village.internal.domain.VillageErrorCode
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.domain.VillageType
import com.zoonza.wishfy.village.internal.domain.VillageVisibility
import com.zoonza.wishfy.village.internal.fake.FakeVillageRepository
import com.zoonza.wishfy.village.internal.fake.RecordingEventPublisher
import com.zoonza.wishfy.village.internal.fixture.CreateOfficialVillageCommandFixture.createOfficialVillageCommand
import com.zoonza.wishfy.village.internal.fixture.CreateVillageCommandFixture.createVillageCommand
import com.zoonza.wishfy.village.internal.fixture.UpdateVillageNameCommandFixture.updateVillageNameCommand
import com.zoonza.wishfy.village.internal.fixture.UpdateVisibilityCommandFixture.updateVisibilityCommand
import com.zoonza.wishfy.village.internal.fixture.VillageFixture.village
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class VillageCommandServiceTest {
    private lateinit var villageRepository: FakeVillageRepository
    private lateinit var eventPublisher: RecordingEventPublisher
    private lateinit var villageCommandService: VillageCommandService

    @BeforeEach
    fun setUp() {
        villageRepository = FakeVillageRepository()
        eventPublisher = RecordingEventPublisher()
        villageCommandService = VillageCommandService(villageRepository, eventPublisher)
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
        fun `마을을 생성하면 마을 생성 이벤트를 발행한다`() {
            val villageId = villageCommandService.create(createVillageCommand(ownerId = 1L))

            eventPublisher.events shouldContainExactly listOf(VillageCreated(villageId))
        }

        @Test
        fun `이미 마을을 가진 회원은 마을을 더 생성할 수 없다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.create(createVillageCommand(ownerId = 1L))
            }

            exception.errorCode shouldBe VillageErrorCode.ALREADY_OWNS_VILLAGE
            villageRepository.count() shouldBe 1
            eventPublisher.events.shouldBeEmpty()
        }

        @Test
        fun `마을이 있는지는 회원별로 판단한다`() {
            villageRepository.save(village(id = 1L, ownerId = 2L))

            villageCommandService.create(createVillageCommand(ownerId = 1L))

            villageRepository.count() shouldBe 2
        }

        @Test
        fun `공식 마을은 회원당 마을 하나 제한에 포함되지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, type = VillageType.OFFICIAL))

            villageCommandService.create(createVillageCommand(ownerId = 1L))

            villageRepository.count() shouldBe 2
        }

        @Test
        fun `마을 이름에 특수문자가 있으면 마을을 생성할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.create(createVillageCommand(villageName = "행복 마을!"))
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_NAME_CHARACTER
            villageRepository.count() shouldBe 0
            eventPublisher.events.shouldBeEmpty()
        }

        @Test
        fun `공개 범위가 올바르지 않으면 마을을 생성할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.create(createVillageCommand(visibility = "FRIENDS"))
            }

            exception.errorCode shouldBe CommonErrorCode.INVALID_INPUT
            villageRepository.count() shouldBe 0
            eventPublisher.events.shouldBeEmpty()
        }
    }

    @Nested
    @DisplayName("공식 마을 생성")
    inner class CreateOfficial {
        @Test
        fun `공식 마을을 생성하면 운영 계정이 주인인 공식 마을이 저장되고 마을 id를 돌려준다`() {
            val villageId = villageCommandService.createOfficial(
                createOfficialVillageCommand(operatorId = 99L, villageName = "공식마을", visibility = "PRIVATE")
            )

            val village = villageRepository.findById(villageId).shouldNotBeNull()
            village.ownerId shouldBe 99L
            village.type shouldBe VillageType.OFFICIAL
            village.personalOwnerId.shouldBeNull()
            village.villageName shouldBe VillageName("공식마을")
            village.visibility shouldBe VillageVisibility.PRIVATE
        }

        @Test
        fun `공식 마을을 생성하면 마을 생성 이벤트를 발행한다`() {
            val villageId = villageCommandService.createOfficial(createOfficialVillageCommand(operatorId = 99L))

            eventPublisher.events shouldContainExactly listOf(VillageCreated(villageId))
        }

        @Test
        fun `운영 계정은 공식 마을을 여러 개 생성할 수 있다`() {
            villageCommandService.createOfficial(createOfficialVillageCommand(operatorId = 99L, villageName = "공식마을하나"))
            villageCommandService.createOfficial(createOfficialVillageCommand(operatorId = 99L, villageName = "공식마을둘"))

            villageRepository.count() shouldBe 2
        }

        @Test
        fun `친구 공개 공식 마을은 생성할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.createOfficial(createOfficialVillageCommand(visibility = "FRIENDS_ONLY"))
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_OFFICIAL_VILLAGE_VISIBILITY
            villageRepository.count() shouldBe 0
            eventPublisher.events.shouldBeEmpty()
        }

        @Test
        fun `공개 범위가 올바르지 않으면 공식 마을을 생성할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.createOfficial(createOfficialVillageCommand(visibility = "FRIENDS"))
            }

            exception.errorCode shouldBe CommonErrorCode.INVALID_INPUT
            villageRepository.count() shouldBe 0
            eventPublisher.events.shouldBeEmpty()
        }

        @Test
        fun `마을 이름에 특수문자가 있으면 공식 마을을 생성할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.createOfficial(createOfficialVillageCommand(villageName = "공식 마을!"))
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_NAME_CHARACTER
            villageRepository.count() shouldBe 0
            eventPublisher.events.shouldBeEmpty()
        }
    }

    @Nested
    @DisplayName("이름 변경")
    inner class UpdateName {
        @Test
        fun `주인이 이름을 변경하면 바뀐다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, name = "행복마을"))

            villageCommandService.updateName(
                updateVillageNameCommand(requesterId = 1L, villageId = 1L, villageName = "새마을")
            )

            villageRepository.findById(1L).shouldNotBeNull().villageName shouldBe VillageName("새마을")
        }

        @Test
        fun `주인이 아니면 이름을 변경할 수 없다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, name = "행복마을"))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.updateName(updateVillageNameCommand(requesterId = 2L, villageId = 1L))
            }

            exception.errorCode shouldBe VillageErrorCode.NOT_OWNER
            villageRepository.findById(1L).shouldNotBeNull().villageName shouldBe VillageName("행복마을")
        }

        @Test
        fun `존재하지 않는 마을의 이름은 변경할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.updateName(updateVillageNameCommand(villageId = 999L))
            }

            exception.errorCode shouldBe VillageErrorCode.NOT_FOUND
        }

        @Test
        fun `이름 형식이 올바르지 않으면 이름이 변경되지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, name = "행복마을"))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.updateName(updateVillageNameCommand(villageId = 1L, villageName = "새 마을!"))
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_NAME_CHARACTER
            villageRepository.findById(1L).shouldNotBeNull().villageName shouldBe VillageName("행복마을")
        }
    }

    @Nested
    @DisplayName("공개 범위 변경")
    inner class UpdateVisibility {
        @Test
        fun `주인이 공개 범위를 변경하면 바뀐다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, visibility = VillageVisibility.PUBLIC))

            villageCommandService.updateVisibility(
                updateVisibilityCommand(requesterId = 1L, villageId = 1L, visibility = "PRIVATE")
            )

            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PRIVATE
        }

        @Test
        fun `주인이 아니면 공개 범위를 변경할 수 없다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, visibility = VillageVisibility.PUBLIC))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.updateVisibility(updateVisibilityCommand(requesterId = 2L, villageId = 1L))
            }

            exception.errorCode shouldBe VillageErrorCode.NOT_OWNER
            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PUBLIC
        }

        @Test
        fun `존재하지 않는 마을의 공개 범위는 변경할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                villageCommandService.updateVisibility(updateVisibilityCommand(villageId = 999L))
            }

            exception.errorCode shouldBe VillageErrorCode.NOT_FOUND
        }

        @Test
        fun `공식 마을은 친구 공개로 변경할 수 없다`() {
            villageRepository.save(
                village(id = 1L, ownerId = 99L, visibility = VillageVisibility.PUBLIC, type = VillageType.OFFICIAL)
            )

            val exception = shouldThrow<BusinessException> {
                villageCommandService.updateVisibility(
                    updateVisibilityCommand(requesterId = 99L, villageId = 1L, visibility = "FRIENDS_ONLY")
                )
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_OFFICIAL_VILLAGE_VISIBILITY
            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PUBLIC
        }

        @Test
        fun `공개 범위가 올바르지 않으면 공개 범위가 변경되지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, visibility = VillageVisibility.PUBLIC))

            val exception = shouldThrow<BusinessException> {
                villageCommandService.updateVisibility(updateVisibilityCommand(villageId = 1L, visibility = "FRIENDS"))
            }

            exception.errorCode shouldBe CommonErrorCode.INVALID_INPUT
            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PUBLIC
        }
    }
}
