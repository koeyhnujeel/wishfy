package com.zoonza.wishfy.village.internal.infrastructure.persistence

import com.zoonza.wishfy.TestClock
import com.zoonza.wishfy.TestClockConfiguration
import com.zoonza.wishfy.TestcontainersConfiguration
import com.zoonza.wishfy.village.internal.domain.Resident
import com.zoonza.wishfy.village.internal.domain.Village
import com.zoonza.wishfy.village.internal.domain.VillageName
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import jakarta.persistence.EntityManager
import org.hibernate.exception.ConstraintViolationException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.modulith.test.ApplicationModuleTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@ApplicationModuleTest(extraIncludes = ["config"])
@Import(TestcontainersConfiguration::class, TestClockConfiguration::class)
@ActiveProfiles("test")
@Transactional
class JpaVillageRepositoryTest {

    @Autowired
    private lateinit var villageRepository: JpaVillageRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var clock: TestClock

    private val createdAt = Instant.parse("2026-11-01T00:00:00Z")
    private val now = Instant.parse("2026-12-01T00:00:00Z")

    @BeforeEach
    fun setUp() {
        clock.setTo(now)
    }

    private fun createVillage(ownerId: Long = 1L, name: String = "행복마을"): Village =
        Village.create(ownerId, VillageName(name), ownedVillageCount = 0, joinedAt = createdAt)

    private fun saveAndClear(village: Village = createVillage()): Village =
        villageRepository.save(village).also { flushAndClear() }

    private fun flushAndClear() {
        entityManager.flush()
        entityManager.clear()
    }

    @Nested
    @DisplayName("저장과 조회")
    inner class SaveAndFind {
        @Test
        fun `저장하면 id가 발급되고 다시 조회했을 때 값이 그대로 복원된다`() {
            val saved = saveAndClear()

            saved.id shouldNotBe 0L
            val found = villageRepository.findById(saved.id).shouldNotBeNull()
            found.ownerId shouldBe 1L
            found.villageName shouldBe VillageName("행복마을")
            found.residents shouldContainExactlyInAnyOrder listOf(Resident(1L, createdAt))
        }

        @Test
        fun `참여한 주민이 저장된다`() {
            val saved = saveAndClear()
            val joinedAt = createdAt.plusSeconds(60)

            villageRepository.findById(saved.id).shouldNotBeNull().join(2L, joinedAt)
            flushAndClear()

            villageRepository.findById(saved.id).shouldNotBeNull().residents shouldContainExactlyInAnyOrder listOf(
                Resident(1L, createdAt),
                Resident(2L, joinedAt),
            )
        }

        @Test
        fun `나간 주민은 주민 목록에서 삭제된다`() {
            val village = createVillage().also { it.join(2L, createdAt) }
            val saved = saveAndClear(village)

            villageRepository.findById(saved.id).shouldNotBeNull().leave(2L)
            flushAndClear()

            villageRepository.findById(saved.id).shouldNotBeNull().residents shouldContainExactlyInAnyOrder listOf(Resident(1L, createdAt))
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
        fun `주민이 참여하면 마을의 수정 시각만 갱신되고 생성 시각은 그대로다`() {
            val saved = saveAndClear()
            clock.advanceSeconds(60)

            villageRepository.findById(saved.id).shouldNotBeNull().join(2L, now.plusSeconds(60))
            flushAndClear()

            val found = villageRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now.plusSeconds(60)
        }

        @Test
        fun `주민이 나가면 마을의 수정 시각이 갱신된다`() {
            val saved = saveAndClear(createVillage().also { it.join(2L, createdAt) })
            clock.advanceSeconds(60)

            villageRepository.findById(saved.id).shouldNotBeNull().leave(2L)
            flushAndClear()

            villageRepository.findById(saved.id).shouldNotBeNull().updatedAt shouldBe now.plusSeconds(60)
        }
    }

    @Nested
    @DisplayName("버전")
    inner class Version {
        @Test
        fun `마을을 수정하면 버전이 올라간다`() {
            val saved = saveAndClear()

            villageRepository.findById(saved.id).shouldNotBeNull().join(2L, createdAt.plusSeconds(60))
            flushAndClear()

            villageRepository.findById(saved.id).shouldNotBeNull().version shouldBe saved.version + 1
        }

        @Test
        fun `촌장인 마을 수를 센다`() {
            saveAndClear(createVillage(ownerId = 1L, name = "첫번째마을"))
            saveAndClear(createVillage(ownerId = 1L, name = "두번째마을"))
            saveAndClear(createVillage(ownerId = 2L, name = "다른마을"))

            villageRepository.countByOwnerId(1L) shouldBe 2L
            villageRepository.countByOwnerId(3L) shouldBe 0L
        }

        @Test
        fun `같은 마을에 같은 회원이 두 번 주민으로 저장될 수 없다`() {
            val village = createVillage()
            village.residents.add(Resident(1L, createdAt.plusSeconds(60)))

            shouldThrow<ConstraintViolationException> {
                villageRepository.save(village)
                entityManager.flush()
            }
        }
    }
}
