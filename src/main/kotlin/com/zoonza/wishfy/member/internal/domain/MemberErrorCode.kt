package com.zoonza.wishfy.member.internal.domain

import com.zoonza.wishfy.common.error.ErrorCode

enum class MemberErrorCode(
    override val code: String,
    override val message: String,
    override val status: Int
) : ErrorCode {
    LOGIN_ID_ALREADY_EXISTS("MEMBER-001", "이미 사용 중인 아이디입니다.", 409),
    NOT_FOUND("MEMBER-002", "사용자 정보를 찾을 수 없습니다.", 404),
    CURRENT_PASSWORD_MISMATCH("MEMBER-003", "현재 비밀번호가 올바르지 않습니다.", 400),
    INVALID_LOGIN_ID("MEMBER-004", "아이디는 영문자를 하나 이상 포함하고, 영문자와 숫자로 구성된 4~20자여야 합니다.", 400),
    INVALID_PASSWORD("MEMBER-005", "비밀번호는 영문자와 숫자를 각각 하나 이상 포함한 6~21자여야 합니다.", 400),
    INVALID_NICKNAME("MEMBER-006", "닉네임은 한글, 영문, 숫자, 언더바(_)로 구성된 1~21자여야 합니다.", 400),
    NICKNAME_ALREADY_EXISTS("MEMBER-007", "이미 사용 중인 닉네임입니다.", 409),
}