package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode

enum class VillageVisibility {
    PUBLIC,
    FRIENDS_ONLY,
    PRIVATE;

    companion object {
        fun from(value: String): VillageVisibility =
            entries.find { it.name == value }
                ?: throw BusinessException(CommonErrorCode.INVALID_INPUT, "Unknown village visibility: $value")
    }
}
