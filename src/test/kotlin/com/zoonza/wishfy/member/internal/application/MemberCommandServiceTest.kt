package com.zoonza.wishfy.member.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import com.zoonza.wishfy.member.internal.domain.LoginId
import com.zoonza.wishfy.member.internal.domain.MemberErrorCode
import com.zoonza.wishfy.member.internal.domain.Nickname
import com.zoonza.wishfy.member.internal.fake.FakeMemberRepository
import com.zoonza.wishfy.member.internal.fake.FakePasswordEncoder
import com.zoonza.wishfy.member.internal.fixture.MemberFixture.member
import com.zoonza.wishfy.member.internal.fixture.RegisterMemberCommandFixture.registerMemberCommand
import com.zoonza.wishfy.member.internal.fixture.UpdateNicknameCommandFixture.updateNicknameCommand
import com.zoonza.wishfy.member.internal.fixture.UpdatePasswordCommandFixture.updatePasswordCommand
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class MemberCommandServiceTest {
    private lateinit var memberRepository: FakeMemberRepository
    private lateinit var passwordEncoder: FakePasswordEncoder
    private lateinit var memberCommandService: MemberCommandService

    @BeforeEach
    fun setUp() {
        memberRepository = FakeMemberRepository()
        passwordEncoder = FakePasswordEncoder()
        memberCommandService = MemberCommandService(passwordEncoder, memberRepository)
    }

    @Nested
    @DisplayName("회원가입")
    inner class Register {
        @Test
        fun `회원가입하면 회원이 저장된다`() {
            memberCommandService.register(registerMemberCommand(loginId = "zoonza", nickname = "준자"))

            val saved = memberRepository.findByLoginId(LoginId("zoonza")).shouldNotBeNull()
            saved.nickname shouldBe Nickname("준자")
        }

        @Test
        fun `회원가입하면 비밀번호가 인코딩되어 저장된다`() {
            memberCommandService.register(registerMemberCommand(loginId = "zoonza", rawPassword = "password1234"))

            val saved = memberRepository.findByLoginId(LoginId("zoonza")).shouldNotBeNull()
            passwordEncoder.matches("password1234", saved.encodedPassword) shouldBe true
        }

        @Test
        fun `대문자가 섞인 아이디로 가입하면 소문자로 바뀌어 저장된다`() {
            memberCommandService.register(registerMemberCommand(loginId = "ZoonZa"))

            memberRepository.findByLoginId(LoginId("zoonza")).shouldNotBeNull()
        }

        @Test
        fun `이미 사용 중인 아이디로는 가입할 수 없다`() {
            memberRepository.save(member(loginId = "zoonza"))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.register(registerMemberCommand(loginId = "zoonza"))
            }

            exception.errorCode shouldBe MemberErrorCode.LOGIN_ID_ALREADY_EXISTS
        }

        @Test
        fun `대소문자만 다른 아이디도 이미 사용 중인 아이디로 판단한다`() {
            memberRepository.save(member(loginId = "zoonza"))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.register(registerMemberCommand(loginId = "ZOONZA"))
            }

            exception.errorCode shouldBe MemberErrorCode.LOGIN_ID_ALREADY_EXISTS
        }

        @Test
        fun `아이디가 중복되면 회원이 저장되지 않는다`() {
            memberRepository.save(member(loginId = "zoonza"))

            shouldThrow<BusinessException> { memberCommandService.register(registerMemberCommand(loginId = "zoonza")) }

            memberRepository.count() shouldBe 1
        }

        @Test
        fun `이미 사용 중인 닉네임으로는 가입할 수 없다`() {
            memberRepository.save(member(loginId = "zoonza", nickname = "준자"))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.register(registerMemberCommand(loginId = "another", nickname = "준자"))
            }

            exception.errorCode shouldBe MemberErrorCode.NICKNAME_ALREADY_EXISTS

            memberRepository.count() shouldBe 1
        }

        @Test
        fun `대소문자만 다른 닉네임도 이미 사용 중인 닉네임으로 판단한다`() {
            memberRepository.save(member(loginId = "zoonza", nickname = "Zoonza"))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.register(registerMemberCommand(loginId = "another", nickname = "zoonza"))
            }

            exception.errorCode shouldBe MemberErrorCode.NICKNAME_ALREADY_EXISTS

            memberRepository.count() shouldBe 1
        }

        @Test
        fun `아이디 형식이 올바르지 않으면 가입할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                memberCommandService.register(registerMemberCommand(loginId = "zz"))
            }

            exception.errorCode shouldBe MemberErrorCode.INVALID_LOGIN_ID

            memberRepository.count() shouldBe 0
        }

        @Test
        fun `닉네임 형식이 올바르지 않으면 가입할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                memberCommandService.register(registerMemberCommand(nickname = "준자!"))
            }

            exception.errorCode shouldBe MemberErrorCode.INVALID_NICKNAME

            memberRepository.count() shouldBe 0
        }

        @Test
        fun `비밀번호 형식이 올바르지 않으면 가입할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                memberCommandService.register(registerMemberCommand(rawPassword = "password"))
            }

            exception.errorCode shouldBe MemberErrorCode.INVALID_PASSWORD

            memberRepository.count() shouldBe 0
        }
    }

    @Nested
    @DisplayName("닉네임 변경")
    inner class UpdateNickname {
        @Test
        fun `닉네임을 변경하면 회원의 닉네임이 바뀐다`() {
            memberRepository.save(member(id = 1L, nickname = "준자"))

            memberCommandService.updateNickname(updateNicknameCommand(memberId = 1L, newNickname = "새닉네임"))

            memberRepository.findById(1L).shouldNotBeNull().nickname shouldBe Nickname("새닉네임")
        }

        @Test
        fun `다른 회원이 사용 중인 닉네임으로는 변경할 수 없다`() {
            memberRepository.save(member(id = 1L, loginId = "zoonza", nickname = "준자"))
            memberRepository.save(member(id = 2L, loginId = "another", nickname = "다른사람"))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.updateNickname(updateNicknameCommand(memberId = 2L, newNickname = "준자"))
            }

            exception.errorCode shouldBe MemberErrorCode.NICKNAME_ALREADY_EXISTS

            memberRepository.findById(2L).shouldNotBeNull().nickname shouldBe Nickname("다른사람")
        }

        @Test
        fun `다른 회원의 닉네임과 대소문자만 달라도 변경할 수 없다`() {
            memberRepository.save(member(id = 1L, loginId = "zoonza", nickname = "Zoonza"))
            memberRepository.save(member(id = 2L, loginId = "another", nickname = "다른사람"))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.updateNickname(updateNicknameCommand(memberId = 2L, newNickname = "zoonza"))
            }

            exception.errorCode shouldBe MemberErrorCode.NICKNAME_ALREADY_EXISTS

            memberRepository.findById(2L).shouldNotBeNull().nickname shouldBe Nickname("다른사람")
        }

        @Test
        fun `현재 닉네임과 같은 닉네임으로 변경해도 실패하지 않는다`() {
            memberRepository.save(member(id = 1L, nickname = "준자"))

            memberCommandService.updateNickname(updateNicknameCommand(memberId = 1L, newNickname = "준자"))

            memberRepository.findById(1L).shouldNotBeNull().nickname shouldBe Nickname("준자")
        }

        @Test
        fun `자기 닉네임의 대소문자만 바꿀 수 있다`() {
            memberRepository.save(member(id = 1L, nickname = "zoonza"))

            memberCommandService.updateNickname(updateNicknameCommand(memberId = 1L, newNickname = "Zoonza"))

            memberRepository.findById(1L).shouldNotBeNull().nickname shouldBe Nickname("Zoonza")
        }

        @Test
        fun `존재하지 않는 회원의 닉네임은 변경할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                memberCommandService.updateNickname(updateNicknameCommand(memberId = 999L))
            }

            exception.errorCode shouldBe CommonErrorCode.RELOGIN_REQUIRED
        }

        @Test
        fun `새 닉네임 형식이 올바르지 않으면 닉네임이 변경되지 않는다`() {
            memberRepository.save(member(id = 1L, nickname = "준자"))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.updateNickname(updateNicknameCommand(memberId = 1L, newNickname = "준자!"))
            }

            exception.errorCode shouldBe MemberErrorCode.INVALID_NICKNAME

            memberRepository.findById(1L).shouldNotBeNull().nickname shouldBe Nickname("준자")
        }
    }

    @Nested
    @DisplayName("비밀번호 변경")
    inner class UpdatePassword {
        @Test
        fun `현재 비밀번호가 맞으면 새 비밀번호로 변경된다`() {
            memberRepository.save(member(id = 1L, encodedPassword = passwordEncoder.encode("oldPassword1234")))

            memberCommandService.updatePassword(
                updatePasswordCommand(memberId = 1L, currentPassword = "oldPassword1234", newPassword = "newPassword1234")
            )

            val member = memberRepository.findById(1L).shouldNotBeNull()
            passwordEncoder.matches("newPassword1234", member.encodedPassword) shouldBe true
            passwordEncoder.matches("oldPassword1234", member.encodedPassword) shouldBe false
        }

        @Test
        fun `현재 비밀번호가 틀리면 비밀번호를 변경할 수 없다`() {
            memberRepository.save(member(id = 1L, encodedPassword = passwordEncoder.encode("oldPassword1234")))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.updatePassword(
                    updatePasswordCommand(memberId = 1L, currentPassword = "wrongPassword1234")
                )
            }

            exception.errorCode shouldBe MemberErrorCode.CURRENT_PASSWORD_MISMATCH
            val member = memberRepository.findById(1L).shouldNotBeNull()
            passwordEncoder.matches("oldPassword1234", member.encodedPassword) shouldBe true
        }

        @Test
        fun `현재 비밀번호를 형식에 맞지 않게 입력해도 현재 비밀번호 불일치로 처리된다`() {
            memberRepository.save(member(id = 1L, encodedPassword = passwordEncoder.encode("oldPassword1234")))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.updatePassword(updatePasswordCommand(memberId = 1L, currentPassword = "abc"))
            }

            exception.errorCode shouldBe MemberErrorCode.CURRENT_PASSWORD_MISMATCH
        }

        @Test
        fun `새 비밀번호 형식이 올바르지 않으면 비밀번호가 변경되지 않는다`() {
            memberRepository.save(member(id = 1L, encodedPassword = passwordEncoder.encode("oldPassword1234")))

            val exception = shouldThrow<BusinessException> {
                memberCommandService.updatePassword(
                    updatePasswordCommand(memberId = 1L, currentPassword = "oldPassword1234", newPassword = "123456")
                )
            }

            exception.errorCode shouldBe MemberErrorCode.INVALID_PASSWORD

            val member = memberRepository.findById(1L).shouldNotBeNull()
            passwordEncoder.matches("oldPassword1234", member.encodedPassword) shouldBe true
        }

        @Test
        fun `존재하지 않는 회원의 비밀번호는 변경할 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                memberCommandService.updatePassword(updatePasswordCommand(memberId = 999L))
            }

            exception.errorCode shouldBe CommonErrorCode.RELOGIN_REQUIRED
        }
    }
}
