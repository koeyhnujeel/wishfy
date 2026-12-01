package com.zoonza.wishfy.member.internal.presentation.rest.dto

import com.zoonza.wishfy.member.internal.application.dto.UpdatePasswordCommand
import jakarta.validation.constraints.NotBlank

data class UpdatePasswordRequest(
    @field:NotBlank
    val currentPassword: String,

    @field:NotBlank
    val newPassword: String
) {
    fun toCommand(memberId: Long): UpdatePasswordCommand = UpdatePasswordCommand(
        memberId = memberId,
        currentPassword = currentPassword,
        newPassword = newPassword
    )
}
