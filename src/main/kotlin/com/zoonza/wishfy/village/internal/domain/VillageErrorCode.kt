package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.ErrorCode

enum class VillageErrorCode(
    override val code: String,
    override val message: String,
    override val status: Int
) : ErrorCode {
    ALREADY_OWNS_VILLAGE("VILLAGE-001", "마을은 한 개만 만들 수 있습니다.", 409),
    NOT_FOUND("VILLAGE-004", "마을 정보를 찾을 수 없습니다.", 404),
    INVALID_VILLAGE_NAME("VILLAGE-006", "마을 이름은 한글, 영문, 숫자로 구성된 1~11자여야 합니다.", 400),
    INVALID_VILLAGE_VISIBILITY("VILLAGE-007", "마을 공개 범위는 PUBLIC, FRIENDS_ONLY, PRIVATE 중 하나여야 합니다.", 400),
}