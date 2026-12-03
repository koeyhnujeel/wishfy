package com.zoonza.wishfy.config.web

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import com.zoonza.wishfy.common.error.ErrorCode
import com.zoonza.wishfy.common.error.ErrorResponse
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(
        exception: BusinessException,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {
        if (exception.errorCode == CommonErrorCode.INVALID_INPUT) {
            logInvalidInput(request, exception)
        }

        return toResponse(exception.errorCode)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class, HttpMessageNotReadableException::class)
    fun handleInvalidInput(exception: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        logInvalidInput(request, exception)

        return toResponse(CommonErrorCode.INVALID_INPUT)
    }

    private fun logInvalidInput(request: HttpServletRequest, exception: Exception) {
        log.warn("Invalid input: {} {} - {}", request.method, request.requestURI, exception.message)
    }

    private fun toResponse(errorCode: ErrorCode): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(errorCode.status).body(ErrorResponse.from(errorCode))
}
