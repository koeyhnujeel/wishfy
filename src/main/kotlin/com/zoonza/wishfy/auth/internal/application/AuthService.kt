package com.zoonza.wishfy.auth.internal.application

import com.zoonza.wishfy.auth.internal.application.dto.IssuedTokens
import com.zoonza.wishfy.auth.internal.application.dto.LoginCommand
import com.zoonza.wishfy.auth.internal.application.port.`in`.AuthUseCase
import com.zoonza.wishfy.auth.internal.application.port.out.AccessTokenProvider
import com.zoonza.wishfy.auth.internal.application.port.out.RefreshTokenStore
import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.member.api.AuthenticatedMember
import com.zoonza.wishfy.member.api.MemberAuthenticator
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val memberAuthenticator: MemberAuthenticator,
    private val accessTokenProvider: AccessTokenProvider,
    private val refreshTokenStore: RefreshTokenStore
) : AuthUseCase {

    override fun login(command: LoginCommand): IssuedTokens {
        val authenticatedMember = memberAuthenticator.authenticate(command.loginId, command.password)
            ?: throw BusinessException(AuthErrorCode.INVALID_CREDENTIALS)

        return issueTokens(authenticatedMember)
    }

    override fun reissue(refreshToken: String?): IssuedTokens {
        val memberId = refreshTokenStore.consume(requireRefreshToken(refreshToken))
            ?: throw BusinessException(AuthErrorCode.INVALID_REFRESH_TOKEN)

        val authenticatedMember = memberAuthenticator.findAuthenticatedMember(memberId)
            ?: throw BusinessException(AuthErrorCode.INVALID_REFRESH_TOKEN)

        return issueTokens(authenticatedMember)
    }

    override fun logout(refreshToken: String?) {
        if (refreshToken.isNullOrBlank()) {
            return
        }

        refreshTokenStore.revoke(refreshToken)
    }

    private fun requireRefreshToken(refreshToken: String?): String {
        if (refreshToken.isNullOrBlank()) {
            throw BusinessException(AuthErrorCode.INVALID_REFRESH_TOKEN)
        }

        return refreshToken
    }

    private fun issueTokens(member: AuthenticatedMember): IssuedTokens = IssuedTokens(
            accessToken = accessTokenProvider.generateAccessToken(member.memberId, member.role),
            refreshToken = refreshTokenStore.issue(member.memberId)
        )
}