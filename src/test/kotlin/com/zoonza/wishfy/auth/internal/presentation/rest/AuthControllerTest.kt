package com.zoonza.wishfy.auth.internal.presentation.rest

import com.zoonza.wishfy.auth.internal.application.AuthService
import com.zoonza.wishfy.auth.internal.config.JwtConfig
import com.zoonza.wishfy.auth.internal.config.SecurityConfig
import com.zoonza.wishfy.auth.internal.config.TokenProperties
import com.zoonza.wishfy.auth.internal.fake.FakeAccessTokenProvider
import com.zoonza.wishfy.auth.internal.fake.FakeMemberAuthenticator
import com.zoonza.wishfy.auth.internal.fake.FakeRefreshTokenStore
import com.zoonza.wishfy.auth.internal.presentation.rest.dto.LoginRequest
import com.zoonza.wishfy.auth.internal.presentation.security.ErrorResponseWriter
import com.zoonza.wishfy.auth.internal.presentation.security.RestAccessDeniedHandler
import com.zoonza.wishfy.auth.internal.presentation.security.RestAuthenticationEntryPoint
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.post
import tools.jackson.databind.ObjectMapper

@WebMvcTest(AuthController::class)
@Import(
    SecurityConfig::class,
    JwtConfig::class,
    RefreshTokenCookieFactory::class,
    ErrorResponseWriter::class,
    RestAuthenticationEntryPoint::class,
    RestAccessDeniedHandler::class,
    AuthControllerTest.FakeAuthConfig::class
)
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var memberAuthenticator: FakeMemberAuthenticator

    @Autowired
    private lateinit var refreshTokenStore: FakeRefreshTokenStore

    // Fake 빈은 테스트 컨텍스트에서 공유되므로 테스트마다 상태를 비운다.
    @BeforeEach
    fun setUp() {
        memberAuthenticator.clear()
        refreshTokenStore.clear()
        memberAuthenticator.register(memberId = 1L, loginId = "zoonza", password = "password1234")
    }

    private fun login(loginId: String = "zoonza", password: String = "password1234"): ResultActionsDsl =
        mockMvc.post("/api/auth/login") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(LoginRequest(loginId, password))
        }

    private fun loginAndGetRefreshToken(): String =
        login().andReturn().response.getCookie(COOKIE_NAME)!!.value

    @Nested
    @DisplayName("로그인")
    inner class Login {
        @Test
        fun `로그인하면 액세스 토큰은 바디로, 리프레시 토큰은 HttpOnly 쿠키로 내려준다`() {
            val response = login()
                .andExpect {
                    status { isOk() }
                    jsonPath("$.accessToken") { value("access:1:MEMBER") }
                }
                .andReturn().response

            val cookie = response.getCookie(COOKIE_NAME)!!
            refreshTokenStore.contains(cookie.value) shouldBe true
            cookie.isHttpOnly shouldBe true
            cookie.secure shouldBe true
            cookie.path shouldBe "/api/auth"
            cookie.maxAge shouldBe 14 * 24 * 60 * 60
            response.getHeader(HttpHeaders.SET_COOKIE)!! shouldContain "SameSite=Strict"
        }

        @Test
        fun `아이디나 비밀번호가 틀리면 401과 에러 코드를 응답한다`() {
            login(password = "wrong-password").andExpect {
                status { isUnauthorized() }
                jsonPath("$.code") { value("AUTH-001") }
                jsonPath("$.message") { value("아이디 또는 비밀번호가 올바르지 않습니다.") }
                cookie { doesNotExist(COOKIE_NAME) }
            }
        }

        @Test
        fun `아이디나 비밀번호가 비어 있으면 400을 응답한다`() {
            login(loginId = " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }
        }

        @Test
        fun `필수 필드가 빠져 있으면 400을 응답한다`() {
            mockMvc.post("/api/auth/login") {
                contentType = MediaType.APPLICATION_JSON
                content = objectMapper.writeValueAsString(mapOf("loginId" to "zoonza"))
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }
        }

        @Test
        fun `요청 바디가 없으면 400을 응답한다`() {
            mockMvc.post("/api/auth/login") {
                contentType = MediaType.APPLICATION_JSON
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }
        }
    }

    @Nested
    @DisplayName("재발급")
    inner class Reissue {
        @Test
        fun `리프레시 토큰 쿠키로 새 액세스 토큰과 새 리프레시 토큰 쿠키를 발급받는다`() {
            val refreshToken = loginAndGetRefreshToken()

            val response = mockMvc.post("/api/auth/reissue") {
                cookie(Cookie(COOKIE_NAME, refreshToken))
            }.andExpect {
                status { isOk() }
                jsonPath("$.accessToken") { value("access:1:MEMBER") }
            }.andReturn().response

            val newRefreshToken = response.getCookie(COOKIE_NAME)!!.value
            newRefreshToken shouldNotBe refreshToken
            refreshTokenStore.contains(newRefreshToken) shouldBe true
            refreshTokenStore.contains(refreshToken) shouldBe false
        }

        @Test
        fun `리프레시 토큰 쿠키가 없으면 재발급받을 수 없다`() {
            mockMvc.post("/api/auth/reissue").andExpect {
                status { isUnauthorized() }
                jsonPath("$.code") { value("AUTH-002") }
            }
        }

        @Test
        fun `유효하지 않은 리프레시 토큰으로는 재발급받을 수 없다`() {
            mockMvc.post("/api/auth/reissue") {
                cookie(Cookie(COOKIE_NAME, "unknown-token"))
            }.andExpect {
                status { isUnauthorized() }
                jsonPath("$.code") { value("AUTH-002") }
            }
        }
    }

    @Nested
    @DisplayName("로그아웃")
    inner class Logout {
        @Test
        fun `로그아웃하면 리프레시 토큰을 폐기하고 쿠키를 만료시킨다`() {
            val refreshToken = loginAndGetRefreshToken()

            val response = mockMvc.post("/api/auth/logout") {
                cookie(Cookie(COOKIE_NAME, refreshToken))
            }.andExpect {
                status { isNoContent() }
            }.andReturn().response

            refreshTokenStore.contains(refreshToken) shouldBe false
            response.getCookie(COOKIE_NAME)!!.maxAge shouldBe 0
        }

        @Test
        fun `액세스 토큰과 리프레시 토큰 쿠키가 없어도 로그아웃할 수 있다`() {
            mockMvc.post("/api/auth/logout").andExpect {
                status { isNoContent() }
                cookie { maxAge(COOKIE_NAME, 0) }
            }
        }
    }

    @Nested
    @DisplayName("공개 API에서 Authorization 헤더 무시")
    inner class PublicApiIgnoresAuthorizationHeader {
        @Test
        fun `만료되거나 잘못된 액세스 토큰 헤더가 있어도 로그인할 수 있다`() {
            mockMvc.post("/api/auth/login") {
                header(HttpHeaders.AUTHORIZATION, INVALID_BEARER)
                contentType = MediaType.APPLICATION_JSON
                content = objectMapper.writeValueAsString(LoginRequest("zoonza", "password1234"))
            }.andExpect {
                status { isOk() }
            }
        }

        @Test
        fun `만료되거나 잘못된 액세스 토큰 헤더가 있어도 재발급받을 수 있다`() {
            val refreshToken = loginAndGetRefreshToken()

            mockMvc.post("/api/auth/reissue") {
                header(HttpHeaders.AUTHORIZATION, INVALID_BEARER)
                cookie(Cookie(COOKIE_NAME, refreshToken))
            }.andExpect {
                status { isOk() }
                jsonPath("$.accessToken") { value("access:1:MEMBER") }
            }
        }

        @Test
        fun `만료되거나 잘못된 액세스 토큰 헤더가 있어도 로그아웃할 수 있다`() {
            val refreshToken = loginAndGetRefreshToken()

            mockMvc.post("/api/auth/logout") {
                header(HttpHeaders.AUTHORIZATION, INVALID_BEARER)
                cookie(Cookie(COOKIE_NAME, refreshToken))
            }.andExpect {
                status { isNoContent() }
            }

            refreshTokenStore.contains(refreshToken) shouldBe false
        }
    }

    @TestConfiguration
    @EnableConfigurationProperties(TokenProperties::class)
    class FakeAuthConfig {
        @Bean
        fun fakeMemberAuthenticator() = FakeMemberAuthenticator()

        @Bean
        fun fakeRefreshTokenStore() = FakeRefreshTokenStore()

        @Bean
        fun authService(
            memberAuthenticator: FakeMemberAuthenticator,
            refreshTokenStore: FakeRefreshTokenStore
        ) = AuthService(memberAuthenticator, FakeAccessTokenProvider(), refreshTokenStore)
    }

    companion object {
        private const val COOKIE_NAME = RefreshTokenCookieFactory.COOKIE_NAME
        private const val INVALID_BEARER = "Bearer expired-or-invalid-token"
    }
}
