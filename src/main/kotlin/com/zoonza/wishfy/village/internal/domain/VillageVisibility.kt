package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.BusinessException

enum class VillageVisibility {
    PUBLIC,
    FRIENDS_ONLY,
    PRIVATE;

    companion object {
        fun from(value: String): VillageVisibility =
            entries.find { it.name == value }
                ?: throw BusinessException(VillageErrorCode.INVALID_VILLAGE_VISIBILITY)
    }
}
