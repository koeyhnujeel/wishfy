package com.zoonza.wishfy.auth.internal.config

import com.zoonza.wishfy.auth.internal.presentation.security.PublicEndpointBearerTokenResolver
import com.zoonza.wishfy.auth.internal.presentation.security.RestAccessDeniedHandler
import com.zoonza.wishfy.auth.internal.presentation.security.RestAuthenticationEntryPoint
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher
import org.springframework.security.web.util.matcher.OrRequestMatcher
import org.springframework.security.web.util.matcher.RequestMatcher

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
class SecurityConfig(
    private val authenticationEntryPoint: RestAuthenticationEntryPoint,
    private val accessDeniedHandler: RestAccessDeniedHandler
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http {
            csrf { disable() }
            formLogin { disable() }
            httpBasic { disable() }
            logout { disable() }

            sessionManagement {
                sessionCreationPolicy = SessionCreationPolicy.STATELESS
            }

            authorizeHttpRequests {
                authorize(PUBLIC_ENDPOINTS, permitAll)
                authorize(ADMIN_ENDPOINTS, hasRole(ADMIN_ROLE))
                authorize(anyRequest, authenticated)
            }

            exceptionHandling {
                authenticationEntryPoint = this@SecurityConfig.authenticationEntryPoint
                accessDeniedHandler = this@SecurityConfig.accessDeniedHandler
            }

            oauth2ResourceServer {
                bearerTokenResolver = PublicEndpointBearerTokenResolver(PUBLIC_ENDPOINTS)
                jwt {
                    jwtAuthenticationConverter = jwtAuthenticationConverter()
                }
                authenticationEntryPoint = this@SecurityConfig.authenticationEntryPoint
                accessDeniedHandler = this@SecurityConfig.accessDeniedHandler
            }
        }

        return http.build()
    }

    private fun jwtAuthenticationConverter(): JwtAuthenticationConverter {
        val authoritiesConverter = JwtGrantedAuthoritiesConverter().apply {
            setAuthoritiesClaimName(ROLE_CLAIM)
            setAuthorityPrefix(ROLE_PREFIX)
        }

        return JwtAuthenticationConverter().apply {
            setJwtGrantedAuthoritiesConverter(authoritiesConverter)
        }
    }

    companion object {
        private val PUBLIC_ENDPOINTS: RequestMatcher = PathPatternRequestMatcher.withDefaults().let { matcher ->
            OrRequestMatcher(
                matcher.matcher(HttpMethod.POST, "/api/members"),
                matcher.matcher(HttpMethod.POST, "/api/auth/login"),
                matcher.matcher(HttpMethod.POST, "/api/auth/reissue"),
                matcher.matcher(HttpMethod.POST, "/api/auth/logout"),
            )
        }

        private const val ADMIN_ENDPOINTS = "/api/admin/**"
        private const val ADMIN_ROLE = "ADMIN"

        private const val ROLE_CLAIM = "role"
        private const val ROLE_PREFIX = "ROLE_"
    }
}
