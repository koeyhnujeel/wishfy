package com.zoonza.wishfy.auth.internal.infrastructure.security

import com.zoonza.wishfy.auth.internal.config.JwtConfig
import com.zoonza.wishfy.auth.internal.config.TokenProperties
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class JwtAccessTokenProviderTest {

    private val tokenProperties = TokenProperties(
        secretKey = "dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtaHMyNTYtMDE=",
        accessTokenTtl = Duration.ofMinutes(30),
        refreshTokenTtl = Duration.ofDays(14),
    )
    private val jwtConfig = JwtConfig(tokenProperties)

    // 디코더가 만료 여부를 현재 시각으로 검사하므로, 지금 시각으로 고정한다. JWT 시각은 초 단위로 저장된다.
    private val now: Instant = Instant.now().truncatedTo(ChronoUnit.SECONDS)
    private val clock: Clock = Clock.fixed(now, ZoneId.of("Asia/Seoul"))

    private val provider = JwtAccessTokenProvider(clock, jwtConfig.jwtEncoder(), tokenProperties)

    @Test
    fun `액세스 토큰의 subject는 회원 id다`() {
        val token = provider.generateAccessToken(memberId = 1L, role = "MEMBER")

        jwtConfig.jwtDecoder().decode(token).subject shouldBe "1"
    }

    @Test
    fun `액세스 토큰에 역할이 담긴다`() {
        val token = provider.generateAccessToken(memberId = 1L, role = "ADMIN")

        jwtConfig.jwtDecoder().decode(token).getClaimAsString("role") shouldBe "ADMIN"
    }

    @Test
    fun `액세스 토큰은 발급 시각부터 설정한 유효기간 뒤에 만료된다`() {
        val token = provider.generateAccessToken(memberId = 1L, role = "MEMBER")

        val jwt = jwtConfig.jwtDecoder().decode(token)

        jwt.issuedAt shouldBe now
        jwt.expiresAt shouldBe now.plus(Duration.ofMinutes(30))
    }

    @Test
    fun `액세스 토큰은 HS256으로 서명된다`() {
        val token = provider.generateAccessToken(memberId = 1L, role = "MEMBER")

        jwtConfig.jwtDecoder().decode(token).headers["alg"].toString() shouldBe "HS256"
    }
}
