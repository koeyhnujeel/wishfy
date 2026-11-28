package com.zoonza.wishfy.auth.internal.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties("auth.token")
data class TokenProperties(
    val secretKey: String,
    val accessTokenTtl: Duration,
    val refreshTokenTtl: Duration,
)
