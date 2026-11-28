package com.zoonza.wishfy.auth.internal.application

import com.zoonza.wishfy.common.error.ErrorCode

enum class AuthErrorCode(
    override val code: String,
    override val message: String,
    override val status: Int
) : ErrorCode {
    INVALID_CREDENTIALS("AUTH-001", "아이디 또는 비밀번호가 올바르지 않습니다.", 401),
    INVALID_REFRESH_TOKEN("AUTH-002", "로그인이 만료되었습니다. 다시 로그인해 주세요.", 401),
}