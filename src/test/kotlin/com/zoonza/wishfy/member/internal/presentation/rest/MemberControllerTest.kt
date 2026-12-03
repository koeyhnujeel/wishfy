package com.zoonza.wishfy.member.internal.presentation.rest

import com.zoonza.wishfy.PermitAllSecurityConfiguration
import com.zoonza.wishfy.member.internal.application.MemberCommandService
import com.zoonza.wishfy.member.internal.domain.LoginId
import com.zoonza.wishfy.member.internal.domain.Nickname
import com.zoonza.wishfy.member.internal.fake.FakeMemberRepository
import com.zoonza.wishfy.member.internal.fake.FakePasswordEncoder
import com.zoonza.wishfy.member.internal.fixture.MemberFixture.member
import com.zoonza.wishfy.member.internal.presentation.rest.dto.RegisterMemberRequest
import com.zoonza.wishfy.member.internal.presentation.rest.dto.UpdateNicknameRequest
import com.zoonza.wishfy.member.internal.presentation.rest.dto.UpdatePasswordRequest
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import tools.jackson.databind.ObjectMapper

@WebMvcTest(MemberController::class)
@Import(PermitAllSecurityConfiguration::class, MemberControllerTest.TestConfig::class)
@ActiveProfiles("test")
class MemberControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var memberRepository: FakeMemberRepository

    @Autowired
    private lateinit var passwordEncoder: FakePasswordEncoder

    @BeforeEach
    fun setUp() {
        memberRepository.clear()
    }

    private fun register(
        loginId: String = "zoonza",
        password: String = "password1234",
        nickname: String = "준자"
    ): ResultActionsDsl =
        mockMvc.post("/api/members") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(RegisterMemberRequest(loginId, password, nickname))
        }

    private fun asMember(memberId: Long) = jwt().jwt { it.subject(memberId.toString()) }

    private fun updateNickname(nickname: String, memberId: Long = 1L): ResultActionsDsl =
        mockMvc.patch("/api/members/me/nickname") {
            with(asMember(memberId))
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(UpdateNicknameRequest(nickname))
        }

    private fun updatePassword(currentPassword: String, newPassword: String, memberId: Long = 1L): ResultActionsDsl =
        mockMvc.patch("/api/members/me/password") {
            with(asMember(memberId))
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(UpdatePasswordRequest(currentPassword, newPassword))
        }

    @Nested
    @DisplayName("회원가입")
    inner class Register {
        @Test
        fun `회원가입하면 201을 응답하고 회원이 저장된다`() {
            register().andExpect {
                status { isCreated() }
            }

            val member = memberRepository.findByLoginId(LoginId("zoonza")).shouldNotBeNull()
            member.nickname shouldBe Nickname("준자")
            passwordEncoder.matches("password1234", member.encodedPassword) shouldBe true
        }

        @Test
        fun `이미 사용 중인 아이디로 가입하면 409를 응답하고 회원이 추가되지 않는다`() {
            register()

            register(nickname = "다른사람").andExpect {
                status { isConflict() }
                jsonPath("$.code") { value("MEMBER-001") }
            }

            memberRepository.count() shouldBe 1
        }

        @Test
        fun `이미 사용 중인 닉네임으로 가입하면 409를 응답하고 회원이 추가되지 않는다`() {
            register()

            register(loginId = "another").andExpect {
                status { isConflict() }
                jsonPath("$.code") { value("MEMBER-006") }
            }

            memberRepository.count() shouldBe 1
        }

        @ParameterizedTest
        @CsvSource(
            "zz, password1234, 준자, MEMBER-003",
            "zoonza, password, 준자, MEMBER-004",
            "zoonza, password1234, 준자!, MEMBER-005",
        )
        fun `아이디 비밀번호 닉네임 형식이 틀리면 400과 필드별 에러 코드를 응답하고 회원이 추가되지 않는다`(
            loginId: String,
            password: String,
            nickname: String,
            code: String,
        ) {
            register(loginId, password, nickname).andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value(code) }
            }

            memberRepository.count() shouldBe 0
        }

        @Test
        fun `가입 요청에 빈 값이 있으면 400을 응답하고 회원이 추가되지 않는다`() {
            register(nickname = " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            memberRepository.count() shouldBe 0
        }
    }

    @Nested
    @DisplayName("닉네임 변경")
    inner class UpdateNickname {
        @Test
        fun `로그인한 회원의 닉네임을 변경하면 204를 응답하고 닉네임이 바뀐다`() {
            memberRepository.save(member(id = 1L, nickname = "준자"))

            updateNickname("새닉네임").andExpect {
                status { isNoContent() }
            }

            memberRepository.findById(1L).shouldNotBeNull().nickname shouldBe Nickname("새닉네임")
        }

        @Test
        fun `닉네임을 변경하면 204를 응답하고 다른 회원의 닉네임은 바뀌지 않는다`() {
            memberRepository.save(member(id = 1L, loginId = "zoonza", nickname = "준자"))
            memberRepository.save(member(id = 2L, loginId = "other", nickname = "다른사람"))

            updateNickname("새닉네임", memberId = 2L).andExpect {
                status { isNoContent() }
            }

            memberRepository.findById(1L).shouldNotBeNull().nickname shouldBe Nickname("준자")
            memberRepository.findById(2L).shouldNotBeNull().nickname shouldBe Nickname("새닉네임")
        }

        @Test
        fun `새 닉네임 형식이 틀리면 400을 응답하고 닉네임이 바뀌지 않는다`() {
            memberRepository.save(member(id = 1L, nickname = "준자"))

            updateNickname("준자!").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("MEMBER-005") }
            }

            memberRepository.findById(1L).shouldNotBeNull().nickname shouldBe Nickname("준자")
        }

        @Test
        fun `새 닉네임이 비어 있으면 400을 응답하고 닉네임이 바뀌지 않는다`() {
            memberRepository.save(member(id = 1L, nickname = "준자"))

            updateNickname(" ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            memberRepository.findById(1L).shouldNotBeNull().nickname shouldBe Nickname("준자")
        }

        @Test
        fun `다른 회원이 사용 중인 닉네임으로 변경하면 409를 응답하고 닉네임이 바뀌지 않는다`() {
            memberRepository.save(member(id = 1L, loginId = "zoonza", nickname = "준자"))
            memberRepository.save(member(id = 2L, loginId = "other", nickname = "다른사람"))

            updateNickname("준자", memberId = 2L).andExpect {
                status { isConflict() }
                jsonPath("$.code") { value("MEMBER-006") }
            }

            memberRepository.findById(2L).shouldNotBeNull().nickname shouldBe Nickname("다른사람")
        }

        @Test
        fun `토큰의 회원이 없으면 401을 응답한다`() {
            updateNickname("새닉네임", memberId = 999L).andExpect {
                status { isUnauthorized() }
                jsonPath("$.code") { value("COMMON-002") }
                jsonPath("$.message") { value("로그인 정보가 유효하지 않습니다. 다시 로그인해 주세요.") }
            }
        }
    }

    @Nested
    @DisplayName("비밀번호 변경")
    inner class UpdatePassword {
        private val currentPassword = "oldPassword1234"

        @BeforeEach
        fun saveMember() {
            memberRepository.save(member(id = 1L, encodedPassword = passwordEncoder.encode(currentPassword)))
        }

        @Test
        fun `현재 비밀번호가 맞으면 204를 응답하고 비밀번호가 바뀐다`() {
            updatePassword(currentPassword, "newPassword1234").andExpect {
                status { isNoContent() }
            }

            passwordEncoder.matches("newPassword1234", savedEncodedPassword()) shouldBe true
        }

        @Test
        fun `현재 비밀번호가 틀리면 400을 응답하고 비밀번호가 바뀌지 않는다`() {
            updatePassword("wrongPassword1234", "newPassword1234").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("MEMBER-002") }
            }

            passwordEncoder.matches(currentPassword, savedEncodedPassword()) shouldBe true
        }

        @Test
        fun `새 비밀번호 형식이 틀리면 400을 응답하고 비밀번호가 바뀌지 않는다`() {
            updatePassword(currentPassword, "123456").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("MEMBER-004") }
            }

            passwordEncoder.matches(currentPassword, savedEncodedPassword()) shouldBe true
        }

        @Test
        fun `새 비밀번호가 비어 있으면 400을 응답하고 비밀번호가 바뀌지 않는다`() {
            updatePassword(currentPassword, " ").andExpect {
                status { isBadRequest() }
                jsonPath("$.code") { value("COMMON-001") }
            }

            passwordEncoder.matches(currentPassword, savedEncodedPassword()) shouldBe true
        }

        private fun savedEncodedPassword(): String = memberRepository.findById(1L).shouldNotBeNull().encodedPassword
    }

    @TestConfiguration
    class TestConfig {
        @Bean
        fun fakeMemberRepository() = FakeMemberRepository()

        @Bean
        fun fakePasswordEncoder() = FakePasswordEncoder()

        @Bean
        fun memberCommandService(memberRepository: FakeMemberRepository, passwordEncoder: FakePasswordEncoder) =
            MemberCommandService(passwordEncoder, memberRepository)
    }
}
