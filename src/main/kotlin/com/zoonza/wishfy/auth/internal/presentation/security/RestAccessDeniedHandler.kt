package com.zoonza.wishfy.auth.internal.presentation.security

import com.zoonza.wishfy.auth.internal.application.AuthErrorCode
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component

@Component
class RestAccessDeniedHandler(
    private val errorResponseWriter: ErrorResponseWriter
) : AccessDeniedHandler {
    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) = errorResponseWriter.write(response, AuthErrorCode.ACCESS_DENIED)
}
