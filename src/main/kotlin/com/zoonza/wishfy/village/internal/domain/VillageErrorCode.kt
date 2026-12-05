package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.ErrorCode

enum class VillageErrorCode(
    override val code: String,
    override val message: String,
    override val status: Int
) : ErrorCode {
    ALREADY_OWNS_VILLAGE("VILLAGE-001", "마을은 한 개만 만들 수 있습니다.", 409),
    NOT_FOUND("VILLAGE-002", "마을 정보를 찾을 수 없습니다.", 404),
    BLANK_VILLAGE_NAME("VILLAGE-003", "마을 이름을 입력해 주세요.", 400),
    NOT_OWNER("VILLAGE-004", "내 마을만 관리할 수 있습니다.", 403),
    INVALID_OFFICIAL_VILLAGE_VISIBILITY("VILLAGE-005", "공식 마을은 공개 또는 비공개만 선택할 수 있습니다.", 400),
    TOO_LONG_VILLAGE_NAME("VILLAGE-006", "마을 이름은 11자까지 쓸 수 있습니다.", 400),
    INVALID_VILLAGE_NAME_CHARACTER("VILLAGE-007", "마을 이름에는 한글, 영문, 숫자, 공백만 쓸 수 있습니다.", 400),
}