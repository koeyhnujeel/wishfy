package com.zoonza.wishfy.auth.internal.presentation.security

import com.zoonza.wishfy.auth.internal.config.TokenProperties
import com.zoonza.wishfy.auth.internal.infrastructure.security.JwtAccessTokenProvider
import com.zoonza.wishfy.auth.internal.presentation.AuthWebTestConfiguration
import com.zoonza.wishfy.common.web.CurrentMemberId
import org.hamcrest.Matchers.hasItem
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestComponent
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

@WebMvcTest(SecurityExceptionHandlingTest.TestController::class)
@Import(AuthWebTestConfiguration::class, SecurityExceptionHandlingTest.TestController::class)
@ActiveProfiles("test")
class SecurityExceptionHandlingTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var jwtEncoder: JwtEncoder

    @Autowired
    private lateinit var tokenProperties: TokenProperties

    private fun accessToken(issuedAt: Instant = Instant.now(), role: String = "MEMBER"): String =
        JwtAccessTokenProvider(Clock.fixed(issuedAt, ZoneId.of("Asia/Seoul")), jwtEncoder, tokenProperties.accessTokenTtl)
            .generateAccessToken(memberId = 1L, role = role)

    @Nested
    @DisplayName("인증 성공")
    inner class AuthenticationSuccess {
        @Test
        fun `발급한 액세스 토큰으로 호출하면 통과하고 역할이 ROLE_ 권한으로 매핑된다`() {
            mockMvc.get("/test/authorities") {
                header(HttpHeaders.AUTHORIZATION, "Bearer ${accessToken(role = "ADMIN")}")
            }.andExpect {
                status { isOk() }
                jsonPath("$.name") { value("1") }
                // Spring Security 7은 FACTOR_BEARER 권한도 함께 붙이고 순서는 보장되지 않는다.
                jsonPath("$.authorities") { value(hasItem("ROLE_ADMIN")) }
            }
        }

        @Test
        fun `@CurrentMemberId로 액세스 토큰의 회원 id를 받는다`() {
            mockMvc.get("/test/current-member-id") {
                header(HttpHeaders.AUTHORIZATION, "Bearer ${accessToken()}")
            }.andExpect {
                status { isOk() }
                content { string("1") }
            }
        }
    }

    @Nested
    @DisplayName("401 (AuthenticationEntryPoint)")
    inner class Unauthorized {
        @Test
        fun `액세스 토큰 없이 인증이 필요한 API를 호출하면 401과 에러 응답을 JSON으로 내려준다`() {
            mockMvc.get("/test/authorities").andExpect {
                status { isUnauthorized() }
                content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
                jsonPath("$.code") { value("AUTH-003") }
                jsonPath("$.message") { value("로그인이 필요합니다.") }
            }
        }

        @Test
        fun `위조된 액세스 토큰으로 호출하면 401과 에러 코드를 응답한다`() {
            mockMvc.get("/test/authorities") {
                header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
            }.andExpect {
                status { isUnauthorized() }
                jsonPath("$.code") { value("AUTH-003") }
            }
        }

        @Test
        fun `만료된 액세스 토큰으로 호출하면 401과 에러 코드를 응답한다`() {
            val expiredToken = accessToken(issuedAt = Instant.now().minus(tokenProperties.accessTokenTtl).minus(Duration.ofHours(1)))

            mockMvc.get("/test/authorities") {
                header(HttpHeaders.AUTHORIZATION, "Bearer $expiredToken")
            }.andExpect {
                status { isUnauthorized() }
                jsonPath("$.code") { value("AUTH-003") }
            }
        }

        @Test
        fun `인증 없이 호출되는 공개 경로에서 @CurrentMemberId를 쓰면 401과 에러 코드를 응답한다`() {
            mockMvc.post(PUBLIC_PATH).andExpect {
                status { isUnauthorized() }
                jsonPath("$.code") { value("AUTH-003") }
            }
        }
    }

    @Nested
    @DisplayName("403 (AccessDeniedHandler)")
    inner class Forbidden {
        @Test
        fun `인증은 됐지만 접근이 거부되면 403과 에러 응답을 JSON으로 내려준다`() {
            mockMvc.get("/test/access-denied") {
                with(jwt())
            }.andExpect {
                status { isForbidden() }
                content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
                jsonPath("$.code") { value("AUTH-004") }
                jsonPath("$.message") { value("접근 권한이 없습니다.") }
            }
        }
    }

    @Nested
    @DisplayName("운영자 API (/api/admin)")
    inner class AdminApi {
        @Test
        fun `ADMIN 역할의 액세스 토큰으로 호출하면 통과한다`() {
            mockMvc.post(ADMIN_PATH) {
                header(HttpHeaders.AUTHORIZATION, "Bearer ${accessToken(role = "ADMIN")}")
            }.andExpect {
                status { isOk() }
            }
        }

        @Test
        fun `일반 회원의 액세스 토큰으로 호출하면 403과 에러 코드를 응답한다`() {
            mockMvc.post(ADMIN_PATH) {
                header(HttpHeaders.AUTHORIZATION, "Bearer ${accessToken(role = "MEMBER")}")
            }.andExpect {
                status { isForbidden() }
                jsonPath("$.code") { value("AUTH-004") }
            }
        }

        @Test
        fun `액세스 토큰 없이 호출하면 401과 에러 코드를 응답한다`() {
            mockMvc.post(ADMIN_PATH).andExpect {
                status { isUnauthorized() }
                jsonPath("$.code") { value("AUTH-003") }
            }
        }
    }

    // 테스트 전용 컨트롤러가 다른 테스트의 컴포넌트 스캔에 잡히지 않도록 @TestComponent를 붙인다.
    @TestComponent
    @RestController
    class TestController {
        @GetMapping("/test/authorities")
        fun authorities(authentication: Authentication): Map<String, Any> = mapOf(
            "name" to authentication.name,
            "authorities" to authentication.authorities.map { it.authority },
        )

        @GetMapping("/test/current-member-id")
        fun currentMemberId(@CurrentMemberId memberId: Long): Long = memberId

        // 공개 경로(SecurityConfig의 permitAll)에 @CurrentMemberId를 잘못 쓴 경우를 흉내 낸다.
        @PostMapping(PUBLIC_PATH)
        fun publicEndpoint(@CurrentMemberId memberId: Long): Long = memberId

        @PostMapping(ADMIN_PATH)
        fun adminEndpoint(): String = "ok"

        @GetMapping("/test/access-denied")
        fun accessDenied(): String = throw AccessDeniedException("denied")
    }

    companion object {
        private const val PUBLIC_PATH = "/api/auth/logout"
        private const val ADMIN_PATH = "/api/admin/test"
    }
}
