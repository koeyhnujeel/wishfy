package com.zoonza.wishfy.village.internal.presentation.rest

import com.zoonza.wishfy.PermitAllSecurityConfiguration
import com.zoonza.wishfy.village.internal.application.VillageCommandService
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.fake.FakeVillageRepository
import com.zoonza.wishfy.village.internal.fixture.VillageFixture.village
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateVillageRequest
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.post
import tools.jackson.databind.ObjectMapper

/**
 * 컨트롤러의 요청 변환과 응답만 검증한다. 경로별 인증 규칙은 auth 모듈 책임이다 (PermitAllSecurityConfiguration).
 */
@WebMvcTest(VillageController::class)
@Import(PermitAllSecurityConfiguration::class, VillageControllerTest.TestConfig::class)
@ActiveProfiles("test")
class VillageControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var villageRepository: FakeVillageRepository

    @BeforeEach
    fun setUp() {
        villageRepository.clear()
    }

    private fun asMember(memberId: Long) = jwt().jwt { it.subject(memberId.toString()) }

    private fun create(name: String = "행복마을", memberId: Long = 1L): ResultActionsDsl =
        mockMvc.post("/api/villages") {
            with(asMember(memberId))
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(CreateVillageRequest(name))
        }

    private fun leave(villageId: Long, memberId: Long): ResultActionsDsl =
        mockMvc.delete("/api/villages/$villageId/residents/me") {
            with(asMember(memberId))
        }

    @Nested
    @DisplayName("마을 생성")
    inner class Create {
        @Test
        fun `마을을 생성하면 201과 마을 id를 응답하고 로그인한 회원이 촌장이 된다`() {
            create(memberId = 1L).andExpect {
                status { isCreated() }
                header { string(HttpHeaders.LOCATION, "/api/villages/1") }
                jsonPath("$.villageId") { value(1) }
            }

            val village = villageRepository.findById(1L).shouldNotBeNull()
            village.ownerId shouldBe 1L
            village.villageName shouldBe VillageName("행복마을")
        }

        @Test
        fun `마을 이름 형식이 틀리면 400을 응답한다`() {
            create(name = "행복 마을!").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("VILLAGE-006") }
            }
        }

        @Test
        fun `마을 이름이 비어 있으면 400을 응답한다`() {
            create(name = " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }
        }

        @Test
        fun `마을을 3개 가진 회원이 더 만들면 409를 응답한다`() {
            repeat(3) { villageRepository.save(village(id = 0L, ownerId = 1L)) }

            create(memberId = 1L).andExpect {
                status { isConflict() }
                jsonPath("$.code") { value("VILLAGE-001") }
            }
        }
    }

    @Nested
    @DisplayName("마을 나가기")
    inner class Leave {
        @Test
        fun `주민이 마을을 나가면 204를 응답하고 주민 목록에서 빠진다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, residentIds = listOf(1L, 2L)))

            leave(villageId = 1L, memberId = 2L).andExpect {
                status { isNoContent() }
            }

            villageRepository.findById(1L).shouldNotBeNull()
                .residents.map { it.memberId } shouldContainExactlyInAnyOrder listOf(1L)
        }

        @Test
        fun `촌장이 나가려고 하면 409를 응답한다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, residentIds = listOf(1L, 2L)))

            leave(villageId = 1L, memberId = 1L).andExpect {
                status { isConflict() }
                jsonPath("$.code") { value("VILLAGE-005") }
            }
        }

        @Test
        fun `마을이 없으면 404를 응답한다`() {
            leave(villageId = 999L, memberId = 2L).andExpect {
                status { isNotFound() }
                jsonPath("$.code") { value("VILLAGE-004") }
            }
        }
    }

    @TestConfiguration
    class TestConfig {
        @Bean
        fun fakeVillageRepository() = FakeVillageRepository()

        @Bean
        fun villageCommandService(villageRepository: FakeVillageRepository) = VillageCommandService(villageRepository)
    }
}
