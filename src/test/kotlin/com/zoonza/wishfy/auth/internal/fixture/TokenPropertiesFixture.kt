package com.zoonza.wishfy.auth.internal.fixture

import com.zoonza.wishfy.auth.internal.config.TokenProperties
import java.time.Duration

object TokenPropertiesFixture {
    // 테스트 전용 키 (32바이트를 Base64로 인코딩한 값). application-test.yml과 같은 값이다.
    const val SECRET_KEY = "dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtaHMyNTYtMDE="

    fun tokenProperties(
        secretKey: String = SECRET_KEY,
        accessTokenTtl: Duration = Duration.ofMinutes(30),
        refreshTokenTtl: Duration = Duration.ofDays(14),
    ): TokenProperties = TokenProperties(
        secretKey = secretKey,
        accessTokenTtl = accessTokenTtl,
        refreshTokenTtl = refreshTokenTtl,
    )
}
