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
        if (!PATTERN.matches(value)) {
            throw BusinessException(VillageErrorCode.INVALID_VILLAGE_NAME)
        }
    }

    companion object {
        private const val MIN_LENGTH = 1
        private const val MAX_LENGTH = 11
        private val PATTERN = Regex("^[가-힣a-zA-Z0-9]{$MIN_LENGTH,$MAX_LENGTH}$")
    }
}
