package com.zoonza.wishfy.common.error

enum class CommonErrorCode(
    override val code: String,
    override val message: String,
    override val status: Int
) : ErrorCode {
    INVALID_INPUT("COMMON-001", "요청 값이 올바르지 않습니다.", 400),
    RELOGIN_REQUIRED("COMMON-002", "로그인 정보가 유효하지 않습니다. 다시 로그인해 주세요.", 401),
}
