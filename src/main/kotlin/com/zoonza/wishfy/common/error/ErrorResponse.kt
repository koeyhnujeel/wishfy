package com.zoonza.wishfy.common.error

data class ErrorResponse(
    val code: String,
    val message: String
) {
    companion object {
        fun from(errorCode: ErrorCode): ErrorResponse = ErrorResponse(errorCode.code, errorCode.message)
    }
}
