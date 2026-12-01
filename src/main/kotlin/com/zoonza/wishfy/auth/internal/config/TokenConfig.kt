package com.zoonza.wishfy.auth.internal.config

import com.zoonza.wishfy.auth.internal.application.port.out.AccessTokenProvider
import com.zoonza.wishfy.auth.internal.application.port.out.RefreshTokenStore
import com.zoonza.wishfy.auth.internal.infrastructure.persistence.RedisRefreshTokenStore
import com.zoonza.wishfy.auth.internal.infrastructure.security.JwtAccessTokenProvider
import com.zoonza.wishfy.auth.internal.presentation.rest.RefreshTokenCookieFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.security.oauth2.jwt.JwtEncoder
import java.time.Clock

@Configuration(proxyBeanMethods = false)
class TokenConfig(
    private val tokenProperties: TokenProperties
) {
    @Bean
    fun accessTokenProvider(clock: Clock, jwtEncoder: JwtEncoder): AccessTokenProvider =
        JwtAccessTokenProvider(clock, jwtEncoder, tokenProperties.accessTokenTtl)

    @Bean
    fun refreshTokenStore(redisTemplate: StringRedisTemplate): RefreshTokenStore =
        RedisRefreshTokenStore(redisTemplate, tokenProperties.refreshTokenTtl)

    @Bean
    fun refreshTokenCookieFactory(): RefreshTokenCookieFactory =
        RefreshTokenCookieFactory(tokenProperties.refreshTokenTtl)
}
