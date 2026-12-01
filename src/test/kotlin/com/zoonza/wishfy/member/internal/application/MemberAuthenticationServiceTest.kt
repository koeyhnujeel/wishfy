package com.zoonza.wishfy.member.internal.application

import com.zoonza.wishfy.member.api.AuthenticatedMember
import com.zoonza.wishfy.member.internal.domain.MemberRole
import com.zoonza.wishfy.member.internal.fake.FakeMemberRepository
import com.zoonza.wishfy.member.internal.fake.FakePasswordEncoder
import com.zoonza.wishfy.member.internal.fixture.MemberFixture.member
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class MemberAuthenticationServiceTest {
    private lateinit var memberRepository: FakeMemberRepository
    private lateinit var memberAuthenticationService: MemberAuthenticationService

    @BeforeEach
    fun setUp() {
        memberRepository = FakeMemberRepository()
        memberAuthenticationService = MemberAuthenticationService(FakePasswordEncoder(), memberRepository)
    }

    private fun saveMember(role: MemberRole = MemberRole.MEMBER): Long =
        memberRepository.save(
            member(
                id = 0L,
                loginId = "zoonza",
                encodedPassword = FakePasswordEncoder.PREFIX + "password1234",
                role = role,
            )
        ).id

    @Nested
    @DisplayName("아이디, 비밀번호 인증")
    inner class Authenticate {
        @Test
        fun `아이디와 비밀번호가 맞으면 회원 id와 역할을 돌려준다`() {
            val memberId = saveMember()

            val result = memberAuthenticationService.authenticate("zoonza", "password1234")

            result shouldBe AuthenticatedMember(memberId, "MEMBER")
        }

        @Test
        fun `아이디의 대소문자가 달라도 인증된다`() {
            val memberId = saveMember()

            val result = memberAuthenticationService.authenticate("ZoonZa", "password1234")

            result shouldBe AuthenticatedMember(memberId, "MEMBER")
        }

        @Test
        fun `역할은 enum 이름 그대로 돌려준다`() {
            val memberId = saveMember(role = MemberRole.ADMIN)

            val result = memberAuthenticationService.authenticate("zoonza", "password1234")

            result shouldBe AuthenticatedMember(memberId, "ADMIN")
        }

        @Test
        fun `비밀번호가 틀리면 null을 돌려준다`() {
            saveMember()

            memberAuthenticationService.authenticate("zoonza", "wrong-password").shouldBeNull()
        }

        @Test
        fun `가입하지 않은 아이디면 null을 돌려준다`() {
            saveMember()

            memberAuthenticationService.authenticate("unknown", "password1234").shouldBeNull()
        }

        @ParameterizedTest
        @ValueSource(strings = ["", "abc", "1234", "zoon_za", "준자zoonza"])
        fun `아이디 형식이 틀리면 예외 없이 null을 돌려준다`(loginId: String) {
            saveMember()

            memberAuthenticationService.authenticate(loginId, "password1234").shouldBeNull()
        }
    }

    @Nested
    @DisplayName("회원 id로 조회")
    inner class FindAuthenticatedMember {
        @Test
        fun `회원 id로 인증 정보를 조회한다`() {
            val memberId = saveMember()

            memberAuthenticationService.findAuthenticatedMember(memberId) shouldBe AuthenticatedMember(memberId, "MEMBER")
        }

        @Test
        fun `없는 회원 id면 null을 돌려준다`() {
            memberAuthenticationService.findAuthenticatedMember(999L).shouldBeNull()
        }
    }
}
