package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.MySqlContainerConfiguration
import com.zoonza.wishfy.TestClock
import com.zoonza.wishfy.TestClockConfiguration
import com.zoonza.wishfy.decoration.internal.domain.MapSize
import com.zoonza.wishfy.decoration.internal.domain.Rotation
import com.zoonza.wishfy.decoration.internal.domain.VillageLayout
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.BENCH
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.CATALOG
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.SNOWMAN
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.STREET_LAMP
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.TOWNHOUSE
import com.zoonza.wishfy.decoration.internal.fixture.PlacedObjectFixture.placedObject
import com.zoonza.wishfy.decoration.internal.fixture.VillageLayoutFixture
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import jakarta.persistence.EntityManager
import jakarta.persistence.OptimisticLockException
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
class JpaVillageLayoutRepositoryTest {

    @Autowired
    private lateinit var layoutRepository: JpaVillageLayoutRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var clock: TestClock

    private val now = Instant.parse("2026-12-01T00:00:00Z")

    @BeforeEach
    fun setUp() {
        clock.setTo(now)
    }

    private fun saveAndClear(layout: VillageLayout = villageLayout()): VillageLayout =
        layoutRepository.save(layout).also { flushAndClear() }

    private fun flushAndClear() {
        entityManager.flush()
        entityManager.clear()
    }

    /** 운영 지도 크기(22 x 18)의 빈 배치 */
    private fun villageLayout(villageId: Long = 1L): VillageLayout =
        VillageLayoutFixture.villageLayout(villageId = villageId, width = 22, height = 18)

    private val objects = listOf(
        placedObject(item = TOWNHOUSE, x = 0, y = 0),
        placedObject(item = BENCH, x = 5, y = 8, rotation = Rotation.DEG_90),
        placedObject(item = STREET_LAMP, x = 21, y = 17),
    )

    @Nested
    @DisplayName("저장과 조회")
    inner class SaveAndFind {
        @Test
        fun `빈 배치를 저장하면 id가 발급되고 마을 id로 조회했을 때 지도 크기가 복원된다`() {
            val saved = saveAndClear(villageLayout(villageId = 7L))

            saved.id shouldNotBe 0L
            val found = layoutRepository.findByVillageId(7L).shouldNotBeNull()
            found.mapSize shouldBe MapSize(22, 18)
            found.objects.shouldBeEmpty()
        }

        @Test
        fun `배치가 없는 마을은 조회되지 않는다`() {
            saveAndClear(villageLayout(villageId = 1L))

            layoutRepository.findByVillageId(2L).shouldBeNull()
        }

        @Test
        fun `배치한 오브젝트가 저장되고 다시 조회했을 때 그대로 복원된다`() {
            val layout = villageLayout().also { it.rearrange(objects, CATALOG) }
            saveAndClear(layout)

            layoutRepository.findByVillageId(1L).shouldNotBeNull().objects shouldContainExactlyInAnyOrder objects
        }

        @Test
        fun `다시 배치하면 기존 오브젝트는 지워지고 새 목록만 남는다`() {
            saveAndClear(villageLayout().also { it.rearrange(objects, CATALOG) })
            val newObjects = listOf(placedObject(item = SNOWMAN, x = 10, y = 10))

            layoutRepository.findByVillageId(1L).shouldNotBeNull().rearrange(newObjects, CATALOG)
            flushAndClear()

            layoutRepository.findByVillageId(1L).shouldNotBeNull().objects shouldContainExactlyInAnyOrder newObjects
            entityManager.createNativeQuery("select count(*) from village_layout_objects")
                .singleResult.toString() shouldBe "1"
        }

        @Test
        fun `아이템은 id로, 회전은 문자열 그대로 저장된다`() {
            saveAndClear(
                villageLayout().also {
                    it.rearrange(listOf(placedObject(item = BENCH, x = 5, y = 8, rotation = Rotation.DEG_90)), CATALOG)
                }
            )

            val row = entityManager.createNativeQuery("select item_id, rotation, x, y from village_layout_objects")
                .singleResult as Array<*>
            row.toList().map { it.toString() } shouldBe listOf(BENCH.id.toString(), "DEG_90", "5", "8")
        }

        @Test
        fun `한 마을의 배치는 두 개 저장할 수 없다`() {
            saveAndClear(villageLayout(villageId = 1L))

            shouldThrow<DataIntegrityViolationException> {
                layoutRepository.save(villageLayout(villageId = 1L))
                entityManager.flush()
            }
        }
    }

    @Nested
    @DisplayName("버전")
    inner class Version {
        @Test
        fun `다시 배치하면 버전이 올라간다`() {
            saveAndClear()
            val before = layoutRepository.findByVillageId(1L).shouldNotBeNull().version

            layoutRepository.findByVillageId(1L).shouldNotBeNull().rearrange(objects, CATALOG)
            flushAndClear()

            layoutRepository.findByVillageId(1L).shouldNotBeNull().version shouldBe before + 1
        }

        @Test
        fun `읽은 뒤 다른 곳에서 먼저 저장했으면 다시 배치한 내용을 저장할 수 없다`() {
            saveAndClear()
            val layout = layoutRepository.findByVillageId(1L).shouldNotBeNull()
            entityManager.createNativeQuery("update village_layouts set version = version + 1 where village_id = 1")
                .executeUpdate()

            layout.rearrange(objects, CATALOG)

            shouldThrow<OptimisticLockException> { entityManager.flush() }
        }

        @Test
        fun `변경 사항이 없으면 버전이 그대로다`() {
            saveAndClear()
            val before = layoutRepository.findByVillageId(1L).shouldNotBeNull().version

            layoutRepository.findByVillageId(1L).shouldNotBeNull()
            flushAndClear()

            layoutRepository.findByVillageId(1L).shouldNotBeNull().version shouldBe before
        }
    }

    @Nested
    @DisplayName("생성 시각, 수정 시각 (JPA Auditing)")
    inner class Auditing {
        @Test
        fun `저장하면 생성 시각과 수정 시각이 현재 시각으로 입력된다`() {
            saveAndClear()

            val found = layoutRepository.findByVillageId(1L).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now
        }

        @Test
        fun `다시 배치하면 수정 시각만 갱신되고 생성 시각은 그대로다`() {
            saveAndClear()
            clock.advanceSeconds(60)

            layoutRepository.findByVillageId(1L).shouldNotBeNull().rearrange(objects, CATALOG)
            flushAndClear()

            val found = layoutRepository.findByVillageId(1L).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now.plusSeconds(60)
        }
    }
}
