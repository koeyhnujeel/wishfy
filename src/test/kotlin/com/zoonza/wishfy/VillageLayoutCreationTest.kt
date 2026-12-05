package com.zoonza.wishfy

import com.zoonza.wishfy.decoration.internal.domain.VillageLayout
import com.zoonza.wishfy.village.internal.application.port.`in`.VillageCommandUseCase
import com.zoonza.wishfy.village.internal.fixture.CreateOfficialVillageCommandFixture.createOfficialVillageCommand
import com.zoonza.wishfy.village.internal.fixture.CreateVillageCommandFixture.createVillageCommand
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles

/**
 * 마을을 만들면 `VillageCreated` 이벤트로 decoration이 같은 트랜잭션에서 빈 배치를 만드는지 확인한다.
 * 트랜잭션 경계를 그대로 보려고 테스트 트랜잭션을 쓰지 않고, 테스트마다 테이블을 비운다.
 */
@Import(TestcontainersConfiguration::class)
@SpringBootTest
@ActiveProfiles("test")
class VillageLayoutCreationTest {

    @Autowired
    private lateinit var villageCommandUseCase: VillageCommandUseCase

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @AfterEach
    fun tearDown() {
        jdbcTemplate.update("delete from village_layout_objects")
        jdbcTemplate.update("delete from village_layouts")
        jdbcTemplate.update("delete from villages")
    }

    private fun countVillages(villageId: Long): Int =
        jdbcTemplate.queryForObject("select count(*) from villages where id = ?", Int::class.java, villageId)!!

    private fun findMapSizeOfLayout(villageId: Long): List<Pair<Int, Int>> =
        jdbcTemplate.query(
            "select map_width, map_height from village_layouts where village_id = ?",
            { rs, _ -> rs.getInt("map_width") to rs.getInt("map_height") },
            villageId,
        )

    @Nested
    @DisplayName("마을을 만들면")
    inner class OnVillageCreated {
        @Test
        fun `개인 마을의 빈 배치가 정해진 지도 크기로 함께 만들어진다`() {
            val villageId = villageCommandUseCase.create(createVillageCommand(ownerId = 1L))

            findMapSizeOfLayout(villageId) shouldBe listOf(VillageLayout.MAP_SIZE.width to VillageLayout.MAP_SIZE.height)
        }

        @Test
        fun `공식 마을의 빈 배치도 함께 만들어진다`() {
            val villageId = villageCommandUseCase.createOfficial(createOfficialVillageCommand(operatorId = 99L))

            findMapSizeOfLayout(villageId) shouldBe listOf(VillageLayout.MAP_SIZE.width to VillageLayout.MAP_SIZE.height)
        }
    }

    @Nested
    @DisplayName("배치를 만들지 못하면")
    inner class OnLayoutCreationFailure {
        @Test
        fun `마을 생성도 함께 취소된다`() {
            // 다음에 만들 마을의 id를 고정하고, 그 id의 배치를 미리 넣어 배치 저장이 유니크 제약에 걸리게 한다.
            val lastVillageId = 1_000_000L
            val nextVillageId = lastVillageId + 1
            jdbcTemplate.update(
                """
                insert into villages (id, owner_id, personal_owner_id, name, type, visibility, created_at, updated_at)
                values (?, 2, 2, '다른마을', 'PERSONAL', 'PUBLIC', now(), now())
                """.trimIndent(),
                lastVillageId,
            )
            jdbcTemplate.update(
                """
                insert into village_layouts (village_id, map_width, map_height, version, created_at, updated_at)
                values (?, 10, 10, 0, now(), now())
                """.trimIndent(),
                nextVillageId,
            )

            shouldThrow<DataIntegrityViolationException> {
                villageCommandUseCase.create(createVillageCommand(ownerId = 1L))
            }

            countVillages(nextVillageId) shouldBe 0
            jdbcTemplate.queryForObject("select count(*) from villages where owner_id = 1", Int::class.java) shouldBe 0
        }
    }
}
