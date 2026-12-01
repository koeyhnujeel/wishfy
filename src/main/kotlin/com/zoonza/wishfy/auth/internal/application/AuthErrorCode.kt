package com.zoonza.wishfy.auth.internal.application

import com.zoonza.wishfy.common.error.ErrorCode

enum class AuthErrorCode(
    override val code: String,
    override val message: String,
    override val status: Int
) : ErrorCode {
    INVALID_CREDENTIALS("AUTH-001", "아이디 또는 비밀번호가 올바르지 않습니다.", 401),
    INVALID_REFRESH_TOKEN("AUTH-002", "로그인이 만료되었습니다. 다시 로그인해 주세요.", 401),
    UNAUTHORIZED("AUTH-003", "로그인이 필요합니다.", 401),
    ACCESS_DENIED("AUTH-004", "접근 권한이 없습니다.", 403),
}