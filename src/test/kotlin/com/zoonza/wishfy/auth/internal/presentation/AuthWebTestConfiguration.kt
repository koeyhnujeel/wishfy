package com.zoonza.wishfy.auth.internal.presentation

import com.zoonza.wishfy.auth.internal.config.JwtConfig
import com.zoonza.wishfy.auth.internal.config.SecurityConfig
import com.zoonza.wishfy.auth.internal.config.TokenProperties
import com.zoonza.wishfy.auth.internal.presentation.security.ErrorResponseWriter
import com.zoonza.wishfy.auth.internal.presentation.security.RestAccessDeniedHandler
import com.zoonza.wishfy.auth.internal.presentation.security.RestAuthenticationEntryPoint
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Import

/**
 * auth 모듈의 컨트롤러 테스트(@WebMvcTest)에서 실제 시큐리티 설정을 띄운다.
 * 토큰 설정 값은 test 프로필(application-test.yml)에서 읽는다.
 */
@TestConfiguration(proxyBeanMethods = false)
@EnableConfigurationProperties(TokenProperties::class)
@Import(
    SecurityConfig::class,
    JwtConfig::class,
    ErrorResponseWriter::class,
    RestAuthenticationEntryPoint::class,
    RestAccessDeniedHandler::class,
)
class AuthWebTestConfiguration
