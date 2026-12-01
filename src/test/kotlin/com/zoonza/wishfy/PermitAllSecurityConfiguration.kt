package com.zoonza.wishfy

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.web.SecurityFilterChain

/**
 * 각 모듈의 컨트롤러 테스트(@WebMvcTest)에서 쓰는 시큐리티 설정.
 *
 * 경로별 인증 규칙은 auth 모듈의 SecurityConfig가 책임지므로, 컨트롤러 테스트에서는 모든 요청을 허용한다.
 * 시큐리티 필터는 그대로 두어서 jwt()로 넣은 인증이 컨트롤러의 Principal로 전달되게 한다.
 */
@TestConfiguration(proxyBeanMethods = false)
@EnableWebSecurity
class PermitAllSecurityConfiguration {

    @Bean
    fun permitAllSecurityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            authorizeHttpRequests { authorize(anyRequest, permitAll) }
        }
        return http.build()
    }
}
