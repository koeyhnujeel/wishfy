package com.zoonza.wishfy.auth.internal.config

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.JwtException
import java.time.Duration
import java.time.Instant

class JwtConfigTest {

    private fun jwtConfig(secretKey: String) = JwtConfig(
        TokenProperties(
            secretKey = secretKey,
            accessTokenTtl = Duration.ofMinutes(30),
            refreshTokenTtl = Duration.ofDays(14),
        )
    )

    private fun encode(config: JwtConfig, subject: String): String {
        val now = Instant.now()
        val claims = JwtClaimsSet.builder()
            .subject(subject)
            .issuedAt(now)
            .expiresAt(now.plusSeconds(60))
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        return config.jwtEncoder().encode(JwtEncoderParameters.from(header, claims)).tokenValue
    }

    @Test
    fun `인코더로 만든 토큰을 같은 키의 디코더로 검증할 수 있다`() {
        val config = jwtConfig(SECRET_KEY)

        val token = encode(config, "1")

        config.jwtDecoder().decode(token).subject shouldBe "1"
    }

    @Test
    fun `다른 키로 서명한 토큰은 검증에 실패한다`() {
        val token = encode(jwtConfig(OTHER_SECRET_KEY), "1")

        shouldThrow<JwtException> { jwtConfig(SECRET_KEY).jwtDecoder().decode(token) }
    }

    @Test
    fun `256비트보다 짧은 키는 사용할 수 없다`() {
        shouldThrow<IllegalArgumentException> { jwtConfig(SHORT_SECRET_KEY).jwtEncoder() }
    }

    companion object {
        // 테스트 전용 키 (32바이트를 Base64로 인코딩한 값)
        private const val SECRET_KEY = "dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtaHMyNTYtMDE="
        private const val OTHER_SECRET_KEY = "b3RoZXItc2VjcmV0LWtleS1mb3Itand0LWhzMjU2LTE="
        private const val SHORT_SECRET_KEY = "c2hvcnQta2V5"
    }
}
