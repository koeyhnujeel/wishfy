package com.zoonza.wishfy.auth.internal.fake

import com.zoonza.wishfy.auth.internal.application.port.out.RefreshTokenStore

class FakeRefreshTokenStore : RefreshTokenStore {
    private val tokens = mutableMapOf<String, Long>()
    private var sequence = 0L

    override fun issue(memberId: Long): String {
        val refreshToken = "refresh:${++sequence}"
        tokens[refreshToken] = memberId
        return refreshToken
    }

    override fun consume(refreshToken: String): Long? = tokens.remove(refreshToken)

    override fun revoke(refreshToken: String) {
        tokens.remove(refreshToken)
    }

    override fun revokeAll(memberId: Long) {
        tokens.values.removeIf { it == memberId }
    }

    fun contains(refreshToken: String): Boolean = refreshToken in tokens

    fun clear() {
        tokens.clear()
    }
}
