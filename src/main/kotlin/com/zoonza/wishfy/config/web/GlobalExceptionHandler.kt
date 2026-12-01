package com.zoonza.wishfy.config.web

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.ErrorCode
import com.zoonza.wishfy.common.error.ErrorResponse
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(exception: BusinessException): ResponseEntity<ErrorResponse> =
        toResponse(exception.errorCode)

    @ExceptionHandler(MethodArgumentNotValidException::class, HttpMessageNotReadableException::class)
    fun handleInvalidInput(exception: Exception): ResponseEntity<ErrorResponse> =
        toResponse(CommonErrorCode.INVALID_INPUT)

    private fun toResponse(errorCode: ErrorCode): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(errorCode.status).body(ErrorResponse.from(errorCode))
}
