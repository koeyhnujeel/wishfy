package com.zoonza.wishfy.member.internal.presentation.rest.dto

import com.zoonza.wishfy.member.internal.application.dto.RegisterMemberCommand
import jakarta.validation.constraints.NotBlank

data class RegisterMemberRequest(
    @field:NotBlank
    val loginId: String,

    @field:NotBlank
    val password: String,

    @field:NotBlank
    val nickname: String
) {
    fun toCommand(): RegisterMemberCommand = RegisterMemberCommand(
        loginId = loginId,
        rawPassword = password,
        nickname = nickname
    )
}
