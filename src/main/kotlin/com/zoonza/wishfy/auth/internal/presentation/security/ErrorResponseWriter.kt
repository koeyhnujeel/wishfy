package com.zoonza.wishfy.auth.internal.presentation.security

import com.zoonza.wishfy.common.error.ErrorCode
import com.zoonza.wishfy.common.error.ErrorResponse
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

@Component
class ErrorResponseWriter(
    private val objectMapper: ObjectMapper
) {
    fun write(response: HttpServletResponse, errorCode: ErrorCode) {
        response.status = errorCode.status
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = Charsets.UTF_8.name()
        objectMapper.writeValue(response.outputStream, ErrorResponse.from(errorCode))
    }
}
