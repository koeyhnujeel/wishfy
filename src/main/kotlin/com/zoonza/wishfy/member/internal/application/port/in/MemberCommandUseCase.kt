package com.zoonza.wishfy.member.internal.application.port.`in`

import com.zoonza.wishfy.member.internal.application.dto.RegisterMemberCommand
import com.zoonza.wishfy.member.internal.application.dto.UpdateNicknameCommand
import com.zoonza.wishfy.member.internal.application.dto.UpdatePasswordCommand

interface MemberCommandUseCase {
    fun register(command: RegisterMemberCommand)

    fun updateNickname(command: UpdateNicknameCommand)

    fun updatePassword(command: UpdatePasswordCommand)
}
