package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.MySqlContainerConfiguration
import com.zoonza.wishfy.TestClock
import com.zoonza.wishfy.TestClockConfiguration
import com.zoonza.wishfy.decoration.internal.domain.ItemCategory
import com.zoonza.wishfy.decoration.internal.domain.ItemCategoryName
import com.zoonza.wishfy.decoration.internal.fixture.ItemCategoryFixture.itemCategory
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactly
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
class JpaItemCategoryRepositoryTest {

    @Autowired
    private lateinit var categoryRepository: JpaItemCategoryRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var clock: TestClock

    private val now = Instant.parse("2026-12-01T00:00:00Z")

    @BeforeEach
    fun setUp() {
        clock.setTo(now)
    }

    private fun saveAndClear(category: ItemCategory): ItemCategory =
        categoryRepository.save(category).also { flushAndClear() }

    private fun flushAndClear() {
        entityManager.flush()
        entityManager.clear()
    }

    @Nested
    @DisplayName("저장과 조회")
    inner class SaveAndFind {
        @Test
        fun `카테고리를 저장하면 id가 발급되고 id로 조회했을 때 값이 복원된다`() {
            val saved = saveAndClear(itemCategory(name = "건물", displayOrder = 3))

            saved.id shouldNotBe 0L
            val found = categoryRepository.findById(saved.id).shouldNotBeNull()
            found.name shouldBe ItemCategoryName("건물")
            found.displayOrder shouldBe 3
        }

        @Test
        fun `없는 id는 조회되지 않는다`() {
            val saved = saveAndClear(itemCategory())

            categoryRepository.findById(saved.id + 1).shouldBeNull()
        }

        @Test
        fun `id가 있는지 확인한다`() {
            val saved = saveAndClear(itemCategory())

            categoryRepository.existsById(saved.id) shouldBe true
            categoryRepository.existsById(saved.id + 1) shouldBe false
        }

        @Test
        fun `이름이 있는지 확인한다`() {
            saveAndClear(itemCategory(name = "건물"))

            categoryRepository.existsByName(ItemCategoryName("건물")) shouldBe true
            categoryRepository.existsByName(ItemCategoryName("나무")) shouldBe false
        }

        @Test
        fun `같은 이름의 카테고리는 두 개 저장할 수 없다`() {
            saveAndClear(itemCategory(name = "건물"))

            shouldThrow<DataIntegrityViolationException> {
                categoryRepository.save(itemCategory(name = "건물", displayOrder = 2))
                entityManager.flush()
            }
        }

        @Test
        fun `전체 목록은 탭 순서대로, 순서가 같으면 먼저 만든 것부터 나온다`() {
            saveAndClear(itemCategory(name = "나무", displayOrder = 2))
            saveAndClear(itemCategory(name = "조명", displayOrder = 1))
            saveAndClear(itemCategory(name = "노점", displayOrder = 2))

            categoryRepository.findAllOrdered().map { it.name.value } shouldContainExactly listOf("조명", "나무", "노점")
        }
    }

    @Nested
    @DisplayName("수정")
    inner class Modify {
        @Test
        fun `이름과 탭 순서를 바꾸면 저장된다`() {
            val saved = saveAndClear(itemCategory(name = "조명", displayOrder = 1))

            categoryRepository.findById(saved.id).shouldNotBeNull().apply {
                rename(ItemCategoryName("불빛"))
                reorder(4)
            }
            flushAndClear()

            val found = categoryRepository.findById(saved.id).shouldNotBeNull()
            found.name shouldBe ItemCategoryName("불빛")
            found.displayOrder shouldBe 4
        }
    }

    @Nested
    @DisplayName("생성 시각, 수정 시각 (JPA Auditing)")
    inner class Auditing {
        @Test
        fun `저장하면 생성 시각과 수정 시각이 현재 시각으로 입력된다`() {
            val saved = saveAndClear(itemCategory())

            val found = categoryRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now
        }

        @Test
        fun `수정하면 수정 시각만 갱신되고 생성 시각은 그대로다`() {
            val saved = saveAndClear(itemCategory())
            clock.advanceSeconds(60)

            categoryRepository.findById(saved.id).shouldNotBeNull().reorder(9)
            flushAndClear()

            val found = categoryRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now.plusSeconds(60)
        }
    }
}
