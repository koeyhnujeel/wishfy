package com.zoonza.wishfy.auth.internal.config

import com.nimbusds.jose.jwk.source.ImmutableSecret
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import java.util.*
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

@Configuration(proxyBeanMethods = false)
class JwtConfig(
    private val tokenProperties: TokenProperties
) {
    private val secretKey: SecretKey =
        Base64.getDecoder().decode(tokenProperties.secretKey).let { keyBytes ->
            require(keyBytes.size >= MIN_KEY_BYTES) { "HS256 키는 256비트(32바이트) 이상이어야 합니다." }

            SecretKeySpec(keyBytes, ALGORITHM)
        }

    @Bean
    fun jwtEncoder(): JwtEncoder =
        NimbusJwtEncoder(ImmutableSecret(secretKey))

    @Bean
    fun jwtDecoder(): JwtDecoder =
        NimbusJwtDecoder.withSecretKey(secretKey)
            .macAlgorithm(MacAlgorithm.HS256)
            .build()

    companion object {
        private const val MIN_KEY_BYTES: Int = 32
        private const val ALGORITHM: String = "HmacSHA256"
    }
}
