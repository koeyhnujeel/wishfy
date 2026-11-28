package com.zoonza.wishfy.member.internal.application

import com.zoonza.wishfy.member.api.AuthenticatedMember
import com.zoonza.wishfy.member.api.MemberAuthenticator
import com.zoonza.wishfy.member.internal.domain.LoginId
import com.zoonza.wishfy.member.internal.domain.Member
import com.zoonza.wishfy.member.internal.domain.MemberRepository
import com.zoonza.wishfy.member.internal.domain.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class MemberAuthenticationService(
    private val passwordEncoder: PasswordEncoder,
    private val memberRepository: MemberRepository
) : MemberAuthenticator {

    override fun authenticate(loginId: String, password: String): AuthenticatedMember? {
        val parsedLoginId = LoginId.parseOrNull(loginId) ?: return null
        val member = memberRepository.findByLoginId(parsedLoginId) ?: return null

        if (!member.verifyPassword(password, passwordEncoder)) return null

        return toAuthenticatedMember(member)
    }

    override fun findAuthenticatedMember(memberId: Long): AuthenticatedMember? {
        return memberRepository.findById(memberId)
            ?.let(::toAuthenticatedMember)
    }

    private fun toAuthenticatedMember(member: Member): AuthenticatedMember =
        AuthenticatedMember(member.id, member.role.name)
}