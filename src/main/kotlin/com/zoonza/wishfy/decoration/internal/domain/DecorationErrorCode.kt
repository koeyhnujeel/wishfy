package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.ErrorCode

enum class DecorationErrorCode(
    override val code: String,
    override val message: String,
    override val status: Int
) : ErrorCode {
    OUT_OF_MAP("DECORATION-001", "오브젝트를 지도 밖에 놓을 수 없습니다.", 400),
    OVERLAPPING_OBJECTS("DECORATION-002", "오브젝트끼리 겹치게 놓을 수 없습니다.", 400),
    UNKNOWN_ITEM("DECORATION-003", "존재하지 않는 아이템입니다.", 400),
}
