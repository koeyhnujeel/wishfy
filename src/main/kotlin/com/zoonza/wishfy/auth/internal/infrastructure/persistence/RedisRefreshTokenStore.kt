package com.zoonza.wishfy.auth.internal.infrastructure.persistence

import com.zoonza.wishfy.auth.internal.application.port.out.RefreshTokenStore
import com.zoonza.wishfy.auth.internal.config.TokenProperties
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*

@Component
class RedisRefreshTokenStore(
    private val redisTemplate: StringRedisTemplate,
    private val tokenProperties: TokenProperties
) : RefreshTokenStore {

    private val secureRandom = SecureRandom()

    override fun issue(memberId: Long): String {
        val refreshToken = generateToken()
        val tokenHash = hash(refreshToken)
        val timeToLive = tokenProperties.refreshTokenTtl

        redisTemplate.opsForValue()
            .set(tokenKey(tokenHash), memberId.toString(), timeToLive)

        redisTemplate.opsForSet()
            .add(memberKey(memberId), tokenHash)

        redisTemplate.expire(memberKey(memberId), timeToLive)

        return refreshToken
    }

    override fun consume(refreshToken: String): Long? {
        val tokenHash = hash(refreshToken)
        val memberId = redisTemplate.opsForValue()
            .getAndDelete(tokenKey(tokenHash))
            ?.toLong()
            ?: return null

        redisTemplate.opsForSet()
            .remove(memberKey(memberId), tokenHash)

        return memberId
    }

    override fun revoke(refreshToken: String) {
        consume(refreshToken)
    }

    override fun revokeAll(memberId: Long) {
        val tokenHashes = redisTemplate.opsForSet()
            .members(memberKey(memberId)).orEmpty()

        redisTemplate.delete(tokenHashes.map(::tokenKey) + memberKey(memberId))
    }

    private fun generateToken(): String {
        val bytes = ByteArray(TOKEN_BYTES).also(secureRandom::nextBytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun hash(refreshToken: String): String {
        val digest = MessageDigest.getInstance(HASH_ALGORITHM)
            .digest(refreshToken.toByteArray())
        return HexFormat.of().formatHex(digest)
    }

    private fun tokenKey(tokenHash: String): String = "$TOKEN_KEY_PREFIX$tokenHash"

    private fun memberKey(memberId: Long): String = "$MEMBER_KEY_PREFIX$memberId"

    companion object {
        private const val TOKEN_BYTES = 32
        private const val HASH_ALGORITHM = "SHA-256"
        private const val TOKEN_KEY_PREFIX = "auth:refresh:token:"
        private const val MEMBER_KEY_PREFIX = "auth:refresh:member:"
    }
}