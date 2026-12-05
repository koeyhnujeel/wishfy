package com.zoonza.wishfy.village.internal.presentation.rest

import com.zoonza.wishfy.PermitAllSecurityConfiguration
import com.zoonza.wishfy.village.internal.application.VillageCommandService
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.domain.VillageType
import com.zoonza.wishfy.village.internal.domain.VillageVisibility
import com.zoonza.wishfy.village.internal.fake.FakeVillageRepository
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateOfficialVillageRequest
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.post
import tools.jackson.databind.ObjectMapper

/**
 * ADMIN 역할 검사는 SecurityConfig가 하므로 SecurityExceptionHandlingTest에서 확인한다.
 */
@WebMvcTest(AdminVillageController::class)
@Import(PermitAllSecurityConfiguration::class, AdminVillageControllerTest.TestConfig::class)
@ActiveProfiles("test")
class AdminVillageControllerTest {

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

    private fun asOperator(operatorId: Long) = jwt().jwt { it.subject(operatorId.toString()) }

    private fun createOfficial(name: String = "공식마을", visibility: String = "PUBLIC", operatorId: Long = 99L): ResultActionsDsl =
        mockMvc.post("/api/admin/villages") {
            with(asOperator(operatorId))
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(CreateOfficialVillageRequest(name, visibility))
        }

    @Nested
    @DisplayName("공식 마을 생성")
    inner class CreateOfficial {
        @Test
        fun `공식 마을을 생성하면 201과 마을 id를 응답하고 운영 계정이 주인이 된다`() {
            createOfficial(name = "공식마을", visibility = "PRIVATE", operatorId = 99L).andExpect {
                status { isCreated() }
                header { string(HttpHeaders.LOCATION, "/api/villages/1") }
                jsonPath("$.villageId") { value(1) }
            }

            val village = villageRepository.findById(1L).shouldNotBeNull()
            village.ownerId shouldBe 99L
            village.type shouldBe VillageType.OFFICIAL
            village.personalOwnerId.shouldBeNull()
            village.villageName shouldBe VillageName("공식마을")
            village.visibility shouldBe VillageVisibility.PRIVATE
        }

        @Test
        fun `공식 마을을 여러 개 생성하면 모두 201을 응답한다`() {
            createOfficial(name = "공식마을하나").andExpect { status { isCreated() } }
            createOfficial(name = "공식마을둘").andExpect { status { isCreated() } }

            villageRepository.count() shouldBe 2
        }

        @Test
        fun `친구 공개를 고르면 400을 응답하고 마을이 만들어지지 않는다`() {
            createOfficial(visibility = "FRIENDS_ONLY").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("VILLAGE-005") }
            }

            villageRepository.count() shouldBe 0
        }

        @Test
        fun `공개 범위가 틀리면 400을 응답하고 마을이 만들어지지 않는다`() {
            createOfficial(visibility = "FRIENDS").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            villageRepository.count() shouldBe 0
        }

        @Test
        fun `마을 이름 형식이 틀리면 400을 응답하고 마을이 만들어지지 않는다`() {
            createOfficial(name = "공식 마을!").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("VILLAGE-007") }
            }

            villageRepository.count() shouldBe 0
        }

        @Test
        fun `마을 이름이 비어 있으면 400을 응답하고 마을이 만들어지지 않는다`() {
            createOfficial(name = " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            villageRepository.count() shouldBe 0
        }
    }

    @TestConfiguration
    class TestConfig {
        @Bean
        fun fakeVillageRepository() = FakeVillageRepository()

        @Bean
        fun villageCommandService(villageRepository: FakeVillageRepository, eventPublisher: ApplicationEventPublisher) =
            VillageCommandService(villageRepository, eventPublisher)
    }
}
