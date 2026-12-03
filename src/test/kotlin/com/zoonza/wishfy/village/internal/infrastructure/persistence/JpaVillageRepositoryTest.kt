package com.zoonza.wishfy.village.internal.infrastructure.persistence

import com.zoonza.wishfy.MySqlContainerConfiguration
import com.zoonza.wishfy.TestClock
import com.zoonza.wishfy.TestClockConfiguration
import com.zoonza.wishfy.village.internal.domain.Village
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.domain.VillageVisibility
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.modulith.test.ApplicationModuleTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@ApplicationModuleTest(extraIncludes = ["config"])
@Import(MySqlContainerConfiguration::class, TestClockConfiguration::class)
@ActiveProfiles("test")
@Transactional
class JpaVillageRepositoryTest {

    @Autowired
    private lateinit var villageRepository: JpaVillageRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var clock: TestClock

    private val now = Instant.parse("2026-12-01T00:00:00Z")

    @BeforeEach
    fun setUp() {
        clock.setTo(now)
    }

    private fun createVillage(
        ownerId: Long = 1L,
        name: String = "행복마을",
        visibility: VillageVisibility = VillageVisibility.PUBLIC,
    ): Village = Village.create(ownerId, VillageName(name), visibility)

    private fun saveAndClear(village: Village = createVillage()): Village =
        villageRepository.save(village).also {
            entityManager.flush()
            entityManager.clear()
        }

    @Nested
    @DisplayName("저장과 조회")
    inner class SaveAndFind {
        @Test
        fun `저장하면 id가 발급되고 다시 조회했을 때 값이 그대로 복원된다`() {
            val saved = saveAndClear(createVillage(visibility = VillageVisibility.FRIENDS_ONLY))

            saved.id shouldNotBe 0L
            val found = villageRepository.findById(saved.id).shouldNotBeNull()
            found.ownerId shouldBe 1L
            found.villageName shouldBe VillageName("행복마을")
            found.visibility shouldBe VillageVisibility.FRIENDS_ONLY
        }

        @Test
        fun `공개 범위는 DB에 이름 그대로 저장된다`() {
            val saved = saveAndClear(createVillage(visibility = VillageVisibility.FRIENDS_ONLY))

            entityManager.createNativeQuery("select visibility from villages where id = :id")
                .setParameter("id", saved.id)
                .singleResult shouldBe "FRIENDS_ONLY"
        }

        @Test
        fun `회원이 마을을 가지고 있는지 확인한다`() {
            saveAndClear(createVillage(ownerId = 1L))

            villageRepository.existsByOwnerId(1L) shouldBe true
            villageRepository.existsByOwnerId(2L) shouldBe false
        }

        @Test
        fun `회원의 마을을 조회한다`() {
            val saved = saveAndClear(createVillage(ownerId = 1L))

            villageRepository.findByOwnerId(1L).shouldNotBeNull().id shouldBe saved.id
            villageRepository.findByOwnerId(2L).shouldBeNull()
        }

        @Test
        fun `변경한 이름이 저장된다`() {
            val saved = saveAndClear(createVillage(ownerId = 1L, name = "행복마을"))

            villageRepository.findById(saved.id).shouldNotBeNull()
                .changeName(requesterId = 1L, villageName = VillageName("새마을"))
            entityManager.flush()
            entityManager.clear()

            villageRepository.findById(saved.id).shouldNotBeNull().villageName shouldBe VillageName("새마을")
        }

        @Test
        fun `변경한 공개 범위가 저장된다`() {
            val saved = saveAndClear(createVillage(ownerId = 1L, visibility = VillageVisibility.PUBLIC))

            villageRepository.findById(saved.id).shouldNotBeNull()
                .changeVisibility(requesterId = 1L, visibility = VillageVisibility.PRIVATE)
            entityManager.flush()
            entityManager.clear()

            villageRepository.findById(saved.id).shouldNotBeNull().visibility shouldBe VillageVisibility.PRIVATE
        }

        @Test
        fun `한 회원의 마을은 두 개 저장할 수 없다`() {
            saveAndClear(createVillage(ownerId = 1L, name = "첫번째마을"))

            shouldThrow<DataIntegrityViolationException> {
                villageRepository.save(createVillage(ownerId = 1L, name = "두번째마을"))
                entityManager.flush()
            }
        }
    }

    @Nested
    @DisplayName("생성 시각, 수정 시각 (JPA Auditing)")
    inner class Auditing {
        @Test
        fun `저장하면 생성 시각과 수정 시각이 현재 시각으로 입력된다`() {
            val saved = saveAndClear()

            val found = villageRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now
        }

        @Test
        fun `수정하면 수정 시각만 갱신되고 생성 시각은 그대로다`() {
            val saved = saveAndClear(createVillage(ownerId = 1L))
            clock.advanceSeconds(60)

            villageRepository.findById(saved.id).shouldNotBeNull()
                .changeVisibility(requesterId = 1L, visibility = VillageVisibility.PRIVATE)
            entityManager.flush()
            entityManager.clear()

            val found = villageRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now.plusSeconds(60)
        }

        @Test
        fun `변경 사항이 없으면 수정 시각이 갱신되지 않는다`() {
            val saved = saveAndClear()
            clock.advanceSeconds(60)

            villageRepository.findById(saved.id).shouldNotBeNull()
            entityManager.flush()
            entityManager.clear()

            villageRepository.findById(saved.id).shouldNotBeNull().updatedAt shouldBe now
        }
    }
}
