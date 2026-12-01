package com.zoonza.wishfy.config.web

import com.zoonza.wishfy.common.error.ErrorCode

enum class CommonErrorCode(
    override val code: String,
    override val message: String,
    override val status: Int
) : ErrorCode {
    INVALID_INPUT("COMMON-001", "요청 값이 올바르지 않습니다.", 400),
}
