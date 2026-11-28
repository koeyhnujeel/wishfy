package com.zoonza.wishfy.auth.internal.infrastructure.security

import com.zoonza.wishfy.auth.internal.application.port.out.AccessTokenProvider
import com.zoonza.wishfy.auth.internal.config.TokenProperties
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Component
import java.time.Clock

@Component
class JwtAccessTokenProvider(
    private val clock: Clock,
    private val jwtEncoder: JwtEncoder,
    private val tokenProperties: TokenProperties
) : AccessTokenProvider {

    override fun generateAccessToken(memberId: Long, role: String): String {
        val now = clock.instant()

        val claims = JwtClaimsSet.builder()
            .subject(memberId.toString())
            .claim(ROLE_CLAIM, role)
            .issuedAt(now)
            .expiresAt(now.plus(tokenProperties.accessTokenTtl))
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