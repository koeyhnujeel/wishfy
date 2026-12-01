package com.zoonza.wishfy.auth.internal.presentation.security

import jakarta.servlet.http.HttpServletRequest
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver
import org.springframework.security.web.util.matcher.RequestMatcher

class PublicEndpointBearerTokenResolver(
    private val publicEndpoints: RequestMatcher,
    private val delegate: BearerTokenResolver = DefaultBearerTokenResolver()
) : BearerTokenResolver {
    override fun resolve(request: HttpServletRequest): String? =
        if (publicEndpoints.matches(request)) null else delegate.resolve(request)
}
