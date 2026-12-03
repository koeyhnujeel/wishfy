package com.zoonza.wishfy.auth.internal.application.port.`in`

import com.zoonza.wishfy.auth.internal.application.dto.IssuedTokens
import com.zoonza.wishfy.auth.internal.application.dto.LoginCommand

interface AuthUseCase {
    fun login(command: LoginCommand): IssuedTokens

    fun reissue(refreshToken: String?): IssuedTokens

    fun logout(refreshToken: String?)
}
