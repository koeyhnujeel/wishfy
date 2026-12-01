package com.zoonza.wishfy.member.internal.presentation.rest.dto

import com.zoonza.wishfy.member.internal.application.dto.UpdateNicknameCommand
import jakarta.validation.constraints.NotBlank

data class UpdateNicknameRequest(
    @field:NotBlank
    val nickname: String
) {
    fun toCommand(memberId: Long): UpdateNicknameCommand = UpdateNicknameCommand(
        memberId = memberId,
        newNickname = nickname
    )
}
