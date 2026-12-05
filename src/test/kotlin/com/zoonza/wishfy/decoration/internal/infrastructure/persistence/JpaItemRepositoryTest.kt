package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.MySqlContainerConfiguration
import com.zoonza.wishfy.TestClock
import com.zoonza.wishfy.TestClockConfiguration
import com.zoonza.wishfy.decoration.internal.domain.Item
import com.zoonza.wishfy.decoration.internal.domain.ItemName
import com.zoonza.wishfy.decoration.internal.domain.ItemSize
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.item
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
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
import org.springframework.modulith.test.ApplicationModuleTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@ApplicationModuleTest(extraIncludes = ["config"])
@Import(MySqlContainerConfiguration::class, TestClockConfiguration::class)
@ActiveProfiles("test")
@Transactional
class JpaItemRepositoryTest {

    @Autowired
    private lateinit var itemRepository: JpaItemRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var clock: TestClock

    private val now = Instant.parse("2026-12-01T00:00:00Z")

    @BeforeEach
    fun setUp() {
        clock.setTo(now)
    }

    private fun saveAndClear(item: Item): Item =
        itemRepository.save(item).also { flushAndClear() }

    private fun flushAndClear() {
        entityManager.flush()
        entityManager.clear()
    }

    @Nested
    @DisplayName("저장과 조회")
    inner class SaveAndFind {
        @Test
        fun `아이템을 저장하면 id가 발급되고 id로 조회했을 때 모든 값이 복원된다`() {
            val saved = saveAndClear(
                item(
                    name = "주택", categoryId = 3L, width = 3, height = 2,
                    modelKey = "items/a1.glb", thumbnailKey = "items/a1.webp",
                )
            )

            saved.id shouldNotBe 0L
            val found = itemRepository.findById(saved.id).shouldNotBeNull()
            found.name shouldBe ItemName("주택")
            found.categoryId shouldBe 3L
            found.size shouldBe ItemSize(3, 2)
            found.modelKey shouldBe "items/a1.glb"
            found.thumbnailKey shouldBe "items/a1.webp"
        }

        @Test
        fun `없는 id는 조회되지 않는다`() {
            val saved = saveAndClear(item())

            itemRepository.findById(saved.id + 1).shouldBeNull()
        }

        @Test
        fun `여러 id로 조회하면 카탈로그에 있는 아이템만 돌려준다`() {
            val lamp = saveAndClear(item(name = "가로등"))
            saveAndClear(item(name = "눈사람"))
            val bench = saveAndClear(item(name = "벤치"))

            val found = itemRepository.findAllByIdIn(listOf(lamp.id, bench.id, bench.id + 100))

            found.map { it.id } shouldContainExactlyInAnyOrder listOf(lamp.id, bench.id)
        }

        @Test
        fun `빈 id 목록으로 조회하면 빈 목록을 돌려준다`() {
            saveAndClear(item())

            itemRepository.findAllByIdIn(emptyList()).shouldBeEmpty()
        }

        @Test
        fun `이름이 같은 아이템도 저장할 수 있다`() {
            val first = saveAndClear(item(name = "가로등"))
            val second = saveAndClear(item(name = "가로등"))

            first.id shouldNotBe second.id
        }
    }

    @Nested
    @DisplayName("수정")
    inner class Modify {
        @Test
        fun `이름, 카테고리, 모델 파일을 바꾸면 저장된다`() {
            val saved = saveAndClear(item())

            itemRepository.findById(saved.id).shouldNotBeNull().apply {
                rename(ItemName("옛날 가로등"))
                changeCategory(5L)
                replaceModel("items/new.glb", "items/new.webp")
            }
            flushAndClear()

            val found = itemRepository.findById(saved.id).shouldNotBeNull()
            found.name shouldBe ItemName("옛날 가로등")
            found.categoryId shouldBe 5L
            found.modelKey shouldBe "items/new.glb"
            found.thumbnailKey shouldBe "items/new.webp"
        }
    }

    @Nested
    @DisplayName("생성 시각, 수정 시각 (JPA Auditing)")
    inner class Auditing {
        @Test
        fun `저장하면 생성 시각과 수정 시각이 현재 시각으로 입력된다`() {
            val saved = saveAndClear(item())

            val found = itemRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now
        }

        @Test
        fun `수정하면 수정 시각만 갱신되고 생성 시각은 그대로다`() {
            val saved = saveAndClear(item())
            clock.advanceSeconds(60)

            itemRepository.findById(saved.id).shouldNotBeNull().rename(ItemName("옛날 가로등"))
            flushAndClear()

            val found = itemRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now.plusSeconds(60)
        }
    }
}
