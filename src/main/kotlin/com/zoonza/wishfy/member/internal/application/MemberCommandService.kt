package com.zoonza.wishfy.member.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import com.zoonza.wishfy.member.internal.application.dto.RegisterMemberCommand
import com.zoonza.wishfy.member.internal.application.dto.UpdateNicknameCommand
import com.zoonza.wishfy.member.internal.application.dto.UpdatePasswordCommand
import com.zoonza.wishfy.member.internal.application.port.`in`.MemberCommandUseCase
import com.zoonza.wishfy.member.internal.domain.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MemberCommandService(
    private val passwordEncoder: PasswordEncoder,
    private val memberRepository: MemberRepository
) : MemberCommandUseCase {

    override fun register(command: RegisterMemberCommand) {
        val loginId = requireUniqueLoginId(command.loginId)
        val rawPassword = RawPassword(command.rawPassword)
        val nickname = requireUniqueNickname(command.nickname)
        val member = Member.register(loginId, rawPassword, nickname, passwordEncoder)

        memberRepository.save(member)
    }

    @Transactional
    override fun updateNickname(command: UpdateNicknameCommand) {
        val member = getMemberBy(command.memberId)
        val newNickname = Nickname(command.newNickname)

        if (!member.hasNicknameIgnoringCase(newNickname) && memberRepository.existsByNickname(newNickname)) {
            throw BusinessException(MemberErrorCode.NICKNAME_ALREADY_EXISTS)
        }

        member.changeNickname(newNickname)
    }

    @Transactional
    override fun updatePassword(command: UpdatePasswordCommand) {
        val member = getMemberBy(command.memberId)
        val newPassword = RawPassword(command.newPassword)

        member.changePassword(command.currentPassword, newPassword, passwordEncoder)
    }

    private fun requireUniqueLoginId(loginId: String): LoginId {
        val loginId = LoginId(loginId)

        if (memberRepository.existsByLoginId(loginId)) {
            throw BusinessException(MemberErrorCode.LOGIN_ID_ALREADY_EXISTS)
        }

        return loginId
    }

    private fun requireUniqueNickname(nickname: String): Nickname {
        val nickname = Nickname(nickname)

        if (memberRepository.existsByNickname(nickname)) {
            throw BusinessException(MemberErrorCode.NICKNAME_ALREADY_EXISTS)
        }

        return nickname
    }

    private fun getMemberBy(memberId: Long): Member =
        memberRepository.findById(memberId)
            ?: throw BusinessException(CommonErrorCode.RELOGIN_REQUIRED, "Member not found: $memberId")
}