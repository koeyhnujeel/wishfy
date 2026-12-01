package com.zoonza.wishfy.auth.internal.application

import com.zoonza.wishfy.auth.internal.application.dto.LoginCommand
import com.zoonza.wishfy.auth.internal.fake.FakeAccessTokenProvider
import com.zoonza.wishfy.auth.internal.fake.FakeMemberAuthenticator
import com.zoonza.wishfy.auth.internal.fake.FakeRefreshTokenStore
import com.zoonza.wishfy.common.error.BusinessException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class AuthServiceTest {
    private lateinit var memberAuthenticator: FakeMemberAuthenticator
    private lateinit var refreshTokenStore: FakeRefreshTokenStore
    private lateinit var authService: AuthService

    @BeforeEach
    fun setUp() {
        memberAuthenticator = FakeMemberAuthenticator()
        refreshTokenStore = FakeRefreshTokenStore()
        authService = AuthService(memberAuthenticator, FakeAccessTokenProvider(), refreshTokenStore)

        memberAuthenticator.register(memberId = 1L, loginId = "zoonza", password = "password1234")
    }

    private fun login() = authService.login(LoginCommand("zoonza", "password1234"))

    @Nested
    @DisplayName("로그인")
    inner class Login {
        @Test
        fun `로그인하면 회원 id와 역할이 담긴 액세스 토큰이 발급된다`() {
            val tokens = login()

            tokens.accessToken shouldBe "access:1:MEMBER"
        }

        @Test
        fun `로그인하면 저장소에 등록된 리프레시 토큰이 발급된다`() {
            val tokens = login()

            refreshTokenStore.contains(tokens.refreshToken) shouldBe true
        }

        @Test
        fun `아이디나 비밀번호가 틀리면 로그인할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                authService.login(LoginCommand("zoonza", "wrong-password"))
            }

            exception.errorCode shouldBe AuthErrorCode.INVALID_CREDENTIALS
        }
    }

    @Nested
    @DisplayName("재발급")
    inner class Reissue {
        @Test
        fun `리프레시 토큰으로 새 액세스 토큰과 새 리프레시 토큰을 발급받는다`() {
            val loginTokens = login()

            val reissued = authService.reissue(loginTokens.refreshToken)

            reissued.accessToken shouldBe "access:1:MEMBER"
            reissued.refreshToken shouldNotBe loginTokens.refreshToken
            refreshTokenStore.contains(reissued.refreshToken) shouldBe true
        }

        @Test
        fun `재발급에 사용한 리프레시 토큰은 폐기된다`() {
            val loginTokens = login()

            authService.reissue(loginTokens.refreshToken)

            refreshTokenStore.contains(loginTokens.refreshToken) shouldBe false
        }

        @Test
        fun `이미 사용한 리프레시 토큰으로는 다시 재발급받을 수 없다`() {
            val loginTokens = login()
            authService.reissue(loginTokens.refreshToken)

            val exception = shouldThrow<BusinessException> { authService.reissue(loginTokens.refreshToken) }

            exception.errorCode shouldBe AuthErrorCode.INVALID_REFRESH_TOKEN
        }

        @Test
        fun `발급하지 않은 리프레시 토큰으로는 재발급받을 수 없다`() {
            val exception = shouldThrow<BusinessException> { authService.reissue("unknown-token") }

            exception.errorCode shouldBe AuthErrorCode.INVALID_REFRESH_TOKEN
        }

        @Test
        fun `리프레시 토큰이 없으면 재발급받을 수 없다`() {
            val exception = shouldThrow<BusinessException> { authService.reissue(null) }

            exception.errorCode shouldBe AuthErrorCode.INVALID_REFRESH_TOKEN
        }

        @Test
        fun `빈 리프레시 토큰으로는 재발급받을 수 없다`() {
            val exception = shouldThrow<BusinessException> { authService.reissue(" ") }

            exception.errorCode shouldBe AuthErrorCode.INVALID_REFRESH_TOKEN
        }

        @Test
        fun `탈퇴한 회원의 리프레시 토큰으로는 재발급받을 수 없다`() {
            val loginTokens = login()
            memberAuthenticator.remove(1L)

            val exception = shouldThrow<BusinessException> { authService.reissue(loginTokens.refreshToken) }

            exception.errorCode shouldBe AuthErrorCode.INVALID_REFRESH_TOKEN
        }

        @Test
        fun `탈퇴한 회원의 리프레시 토큰은 재발급에 실패해도 폐기된다`() {
            val loginTokens = login()
            memberAuthenticator.remove(1L)

            shouldThrow<BusinessException> { authService.reissue(loginTokens.refreshToken) }

            refreshTokenStore.contains(loginTokens.refreshToken) shouldBe false
        }
    }

    @Nested
    @DisplayName("로그아웃")
    inner class Logout {
        @Test
        fun `로그아웃하면 리프레시 토큰이 폐기된다`() {
            val loginTokens = login()

            authService.logout(loginTokens.refreshToken)

            refreshTokenStore.contains(loginTokens.refreshToken) shouldBe false
        }

        @Test
        fun `로그아웃한 리프레시 토큰으로는 재발급받을 수 없다`() {
            val loginTokens = login()
            authService.logout(loginTokens.refreshToken)

            val exception = shouldThrow<BusinessException> { authService.reissue(loginTokens.refreshToken) }

            exception.errorCode shouldBe AuthErrorCode.INVALID_REFRESH_TOKEN
        }

        @Test
        fun `없는 리프레시 토큰으로 로그아웃해도 예외가 나지 않는다`() {
            authService.logout("unknown-token")
        }

        @Test
        fun `리프레시 토큰 없이 로그아웃해도 예외가 나지 않는다`() {
            authService.logout(null)
        }
    }
}
