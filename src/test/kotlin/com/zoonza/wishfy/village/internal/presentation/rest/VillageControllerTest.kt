package com.zoonza.wishfy.village.internal.presentation.rest

import com.zoonza.wishfy.PermitAllSecurityConfiguration
import com.zoonza.wishfy.village.internal.application.VillageCommandService
import com.zoonza.wishfy.village.internal.application.VillageQueryService
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.domain.VillageType
import com.zoonza.wishfy.village.internal.domain.VillageVisibility
import com.zoonza.wishfy.village.internal.fake.FakeVillageRepository
import com.zoonza.wishfy.village.internal.fixture.VillageFixture.village
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateVillageRequest
import com.zoonza.wishfy.village.internal.presentation.rest.dto.UpdateVillageNameRequest
import com.zoonza.wishfy.village.internal.presentation.rest.dto.UpdateVisibilityRequest
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.*
import tools.jackson.databind.ObjectMapper

@WebMvcTest(VillageController::class)
@ExtendWith(OutputCaptureExtension::class)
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

    private fun create(name: String = "행복마을", visibility: String = "PUBLIC", memberId: Long = 1L): ResultActionsDsl =
        mockMvc.post("/api/villages") {
            with(asMember(memberId))
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(CreateVillageRequest(name, visibility))
        }

    private fun findMyVillage(memberId: Long = 1L): ResultActionsDsl =
        mockMvc.get("/api/villages/me") {
            with(asMember(memberId))
        }

    private fun updateName(villageId: Long, name: String, memberId: Long = 1L): ResultActionsDsl =
        mockMvc.patch("/api/villages/$villageId/name") {
            with(asMember(memberId))
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(UpdateVillageNameRequest(name))
        }

    private fun updateVisibility(villageId: Long, visibility: String, memberId: Long = 1L): ResultActionsDsl =
        mockMvc.patch("/api/villages/$villageId/visibility") {
            with(asMember(memberId))
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(UpdateVisibilityRequest(visibility))
        }

    @Nested
    @DisplayName("마을 생성")
    inner class Create {
        @Test
        fun `마을을 생성하면 201과 마을 id를 응답하고 로그인한 회원이 주인이 된다`() {
            create(visibility = "FRIENDS_ONLY", memberId = 1L).andExpect {
                status { isCreated() }
                header { string(HttpHeaders.LOCATION, "/api/villages/1") }
                jsonPath("$.villageId") { value(1) }
            }

            val village = villageRepository.findById(1L).shouldNotBeNull()
            village.ownerId shouldBe 1L
            village.villageName shouldBe VillageName("행복마을")
            village.visibility shouldBe VillageVisibility.FRIENDS_ONLY
        }

        @Test
        fun `마을 이름 형식이 틀리면 400을 응답하고 마을이 만들어지지 않는다`() {
            create(name = "행복 마을!").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("VILLAGE-007") }
            }

            villageRepository.count() shouldBe 0
        }

        @Test
        fun `마을 이름이 비어 있으면 400을 응답하고 마을이 만들어지지 않는다`() {
            create(name = " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            villageRepository.count() shouldBe 0
        }

        @Test
        fun `공개 범위가 틀리면 400을 응답하고 마을이 만들어지지 않으며 원인은 로그에만 남긴다`(output: CapturedOutput) {
            create(visibility = "FRIENDS").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
                jsonPath("$.message") { value("요청 값이 올바르지 않습니다.") }
            }

            villageRepository.count() shouldBe 0
            output.out shouldContain "Invalid input: POST /api/villages - Unknown village visibility: FRIENDS"
        }

        @Test
        fun `공개 범위가 비어 있으면 400을 응답하고 마을이 만들어지지 않는다`() {
            create(visibility = " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            villageRepository.count() shouldBe 0
        }

        @Test
        fun `이미 마을을 가진 회원이 더 만들면 409를 응답하고 마을이 추가되지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L))

            create(memberId = 1L).andExpect {
                status { isConflict() }
                jsonPath("$.code") { value("VILLAGE-001") }
            }

            villageRepository.count() shouldBe 1
        }
    }

    @Nested
    @DisplayName("내 마을 조회")
    inner class FindMyVillage {
        @Test
        fun `내 마을이 있으면 200과 마을 정보를 응답한다`() {
            villageRepository.save(
                village(id = 1L, ownerId = 1L, name = "행복마을", visibility = VillageVisibility.FRIENDS_ONLY)
            )

            findMyVillage(memberId = 1L).andExpect {
                status { isOk() }
                jsonPath("$.village.villageId") { value(1) }
                jsonPath("$.village.name") { value("행복마을") }
                jsonPath("$.village.visibility") { value("FRIENDS_ONLY") }
            }
        }

        @Test
        fun `마을이 없으면 200과 village null을 응답한다`() {
            villageRepository.save(village(id = 1L, ownerId = 2L))

            findMyVillage(memberId = 1L).andExpect {
                status { isOk() }
                content { json("""{"village": null}""", JsonCompareMode.STRICT) }
            }
        }
    }

    @Nested
    @DisplayName("이름 변경")
    inner class UpdateName {
        @Test
        fun `이름을 변경하면 204를 응답하고 이름이 바뀐다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, name = "행복마을"))

            updateName(villageId = 1L, name = "새마을", memberId = 1L).andExpect {
                status { isNoContent() }
            }

            villageRepository.findById(1L).shouldNotBeNull().villageName shouldBe VillageName("새마을")
        }

        @Test
        fun `주인이 아니면 403을 응답하고 이름이 바뀌지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, name = "행복마을"))

            updateName(villageId = 1L, name = "새마을", memberId = 2L).andExpect {
                status { isForbidden() }
                jsonPath("$.code") { value("VILLAGE-004") }
            }

            villageRepository.findById(1L).shouldNotBeNull().villageName shouldBe VillageName("행복마을")
        }

        @Test
        fun `이름 형식이 틀리면 400을 응답하고 이름이 바뀌지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, name = "행복마을"))

            updateName(villageId = 1L, name = "새 마을!").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("VILLAGE-007") }
            }

            villageRepository.findById(1L).shouldNotBeNull().villageName shouldBe VillageName("행복마을")
        }

        @Test
        fun `이름이 비어 있으면 400을 응답하고 이름이 바뀌지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, name = "행복마을"))

            updateName(villageId = 1L, name = " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            villageRepository.findById(1L).shouldNotBeNull().villageName shouldBe VillageName("행복마을")
        }

        @Test
        fun `마을이 없으면 404를 응답한다`() {
            updateName(villageId = 999L, name = "새마을").andExpect {
                status { isNotFound() }
                jsonPath("$.code") { value("VILLAGE-002") }
            }
        }
    }

    @Nested
    @DisplayName("공개 범위 변경")
    inner class UpdateVisibility {
        @Test
        fun `공개 범위를 변경하면 204를 응답하고 공개 범위가 바뀐다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, visibility = VillageVisibility.PUBLIC))

            updateVisibility(villageId = 1L, visibility = "PRIVATE", memberId = 1L).andExpect {
                status { isNoContent() }
            }

            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PRIVATE
        }

        @Test
        fun `주인이 아니면 403을 응답하고 공개 범위가 바뀌지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, visibility = VillageVisibility.PUBLIC))

            updateVisibility(villageId = 1L, visibility = "PRIVATE", memberId = 2L).andExpect {
                status { isForbidden() }
                jsonPath("$.code") { value("VILLAGE-004") }
            }

            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PUBLIC
        }

        @Test
        fun `공개 범위가 틀리면 400을 응답하고 공개 범위가 바뀌지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, visibility = VillageVisibility.PUBLIC))

            updateVisibility(villageId = 1L, visibility = "FRIENDS").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PUBLIC
        }

        @Test
        fun `공식 마을을 친구 공개로 바꾸면 400을 응답하고 공개 범위가 바뀌지 않는다`() {
            villageRepository.save(
                village(id = 1L, ownerId = 99L, visibility = VillageVisibility.PUBLIC, type = VillageType.OFFICIAL)
            )

            updateVisibility(villageId = 1L, visibility = "FRIENDS_ONLY", memberId = 99L).andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("VILLAGE-005") }
            }

            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PUBLIC
        }

        @Test
        fun `공개 범위가 비어 있으면 400을 응답하고 공개 범위가 바뀌지 않는다`() {
            villageRepository.save(village(id = 1L, ownerId = 1L, visibility = VillageVisibility.PUBLIC))

            updateVisibility(villageId = 1L, visibility = " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            villageRepository.findById(1L).shouldNotBeNull().visibility shouldBe VillageVisibility.PUBLIC
        }

        @Test
        fun `마을이 없으면 404를 응답한다`() {
            updateVisibility(villageId = 999L, visibility = "PRIVATE").andExpect {
                status { isNotFound() }
                jsonPath("$.code") { value("VILLAGE-002") }
            }
        }
    }

    @TestConfiguration
    class TestConfig {
        @Bean
        fun fakeVillageRepository() = FakeVillageRepository()

        @Bean
        fun villageCommandService(villageRepository: FakeVillageRepository, eventPublisher: ApplicationEventPublisher) =
            VillageCommandService(villageRepository, eventPublisher)

        @Bean
        fun villageQueryService(villageRepository: FakeVillageRepository) = VillageQueryService(villageRepository)
    }
}
