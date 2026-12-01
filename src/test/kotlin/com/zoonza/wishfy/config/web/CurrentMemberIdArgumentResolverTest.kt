package com.zoonza.wishfy.config.web

import com.zoonza.wishfy.common.web.CurrentMemberId
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.core.MethodParameter
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException
import org.springframework.security.authentication.TestingAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.AuthorityUtils
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.context.request.ServletWebRequest

class CurrentMemberIdArgumentResolverTest {

    private val resolver = CurrentMemberIdArgumentResolver()

    private val handlerMethod = SampleHandler::class.java
        .getMethod("handle", Long::class.javaPrimitiveType, Long::class.javaPrimitiveType)
    private val annotatedParameter = MethodParameter(handlerMethod, 0)
    private val plainParameter = MethodParameter(handlerMethod, 1)

    @AfterEach
    fun tearDown() {
        SecurityContextHolder.clearContext()
    }

    private fun authenticate(authentication: Authentication) {
        SecurityContextHolder.getContext().authentication = authentication
    }

    private fun resolve(): Long =
        resolver.resolveArgument(annotatedParameter, null, ServletWebRequest(MockHttpServletRequest()), null)

    @Nested
    @DisplayName("지원하는 파라미터")
    inner class SupportsParameter {
        @Test
        fun `@CurrentMemberId가 붙은 파라미터를 처리한다`() {
            resolver.supportsParameter(annotatedParameter) shouldBe true
        }

        @Test
        fun `@CurrentMemberId가 없는 파라미터는 처리하지 않는다`() {
            resolver.supportsParameter(plainParameter) shouldBe false
        }
    }

    @Nested
    @DisplayName("회원 id 변환")
    inner class Resolve {
        @Test
        fun `인증된 사용자의 이름을 회원 id로 변환한다`() {
            authenticate(TestingAuthenticationToken("1", null, "ROLE_MEMBER"))

            resolve() shouldBe 1L
        }

        @Test
        fun `인증 정보가 없으면 예외가 발생한다`() {
            shouldThrow<AuthenticationCredentialsNotFoundException> { resolve() }
        }

        @Test
        fun `익명 사용자이면 예외가 발생한다`() {
            authenticate(
                AnonymousAuthenticationToken("key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"))
            )

            shouldThrow<AuthenticationCredentialsNotFoundException> { resolve() }
        }
    }

    @Suppress("unused")
    class SampleHandler {
        fun handle(@CurrentMemberId memberId: Long, otherId: Long) = Unit
    }
}
