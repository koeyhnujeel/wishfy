package com.zoonza.wishfy.member.api

data class AuthenticatedMember(
    val memberId: Long,
    val role: String
) {
}