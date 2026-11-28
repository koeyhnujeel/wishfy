package com.zoonza.wishfy.member.api

interface MemberAuthenticator {
    fun authenticate(loginId: String, password: String): AuthenticatedMember?

    fun findAuthenticatedMember(memberId: Long): AuthenticatedMember?
}