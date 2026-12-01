package com.zoonza.wishfy.auth.internal.fake

import com.zoonza.wishfy.member.api.AuthenticatedMember
import com.zoonza.wishfy.member.api.MemberAuthenticator

class FakeMemberAuthenticator : MemberAuthenticator {
    private val members = mutableMapOf<Long, RegisteredMember>()

    fun register(memberId: Long, loginId: String, password: String, role: String = "MEMBER") {
        members[memberId] = RegisteredMember(loginId, password, AuthenticatedMember(memberId, role))
    }

    fun remove(memberId: Long) {
        members.remove(memberId)
    }

    fun clear() {
        members.clear()
    }

    override fun authenticate(loginId: String, password: String): AuthenticatedMember? =
        members.values
            .find { it.loginId == loginId && it.password == password }
            ?.authenticatedMember

    override fun findAuthenticatedMember(memberId: Long): AuthenticatedMember? =
        members[memberId]?.authenticatedMember

    private data class RegisteredMember(
        val loginId: String,
        val password: String,
        val authenticatedMember: AuthenticatedMember,
    )
}
