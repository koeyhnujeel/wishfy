package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class VillageName(
    @Column(name = "name", nullable = false, length = MAX_LENGTH)
    val value: String
) {
    init {
        if (value.isBlank()) {
            throw BusinessException(VillageErrorCode.BLANK_VILLAGE_NAME)
        }

        if (value.length > MAX_LENGTH) {
            throw BusinessException(VillageErrorCode.TOO_LONG_VILLAGE_NAME)
        }

        if (SPECIAL_CHARACTER.containsMatchIn(value)) {
            throw BusinessException(VillageErrorCode.INVALID_VILLAGE_NAME_CHARACTER)
        }
    }

    companion object {
        private const val MAX_LENGTH = 11
        private val SPECIAL_CHARACTER = Regex("[^가-힣a-zA-Z0-9 ]")
    }
}
