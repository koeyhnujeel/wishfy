package com.zoonza.wishfy.auth.internal.application.port.out

interface RefreshTokenStore {
    fun issue(memberId: Long): String

    fun consume(refreshToken: String): Long?

    fun revoke(refreshToken: String)

    fun revokeAll(memberId: Long)
}