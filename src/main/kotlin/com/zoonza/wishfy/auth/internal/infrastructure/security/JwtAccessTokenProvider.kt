package com.zoonza.wishfy.auth.internal.infrastructure.security

import com.zoonza.wishfy.auth.internal.application.port.out.AccessTokenProvider
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import java.time.Clock
import java.time.Duration

class JwtAccessTokenProvider(
    private val clock: Clock,
    private val jwtEncoder: JwtEncoder,
    private val accessTokenTtl: Duration
) : AccessTokenProvider {

    override fun generateAccessToken(memberId: Long, role: String): String {
        val now = clock.instant()

        val claims = JwtClaimsSet.builder()
            .subject(memberId.toString())
            .claim(ROLE_CLAIM, role)
            .issuedAt(now)
            .expiresAt(now.plus(accessTokenTtl))
            .build()

        val header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build()

        return jwtEncoder
            .encode(JwtEncoderParameters.from(header, claims))
            .tokenValue
    }

    companion object {
        private const val ROLE_CLAIM = "role"
    }
}