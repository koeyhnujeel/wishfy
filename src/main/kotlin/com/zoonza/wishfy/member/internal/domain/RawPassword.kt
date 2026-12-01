package com.zoonza.wishfy.member.internal.domain

import com.zoonza.wishfy.common.error.BusinessException

data class RawPassword(val value: String) {
    init {
        if (!PATTERN.matches(value)) {
            throw BusinessException(MemberErrorCode.INVALID_PASSWORD)
        }
    }

    override fun toString(): String = "RawPassword(****)"

    companion object {
        private const val MIN_LENGTH = 6
        private const val MAX_LENGTH = 21
        private val PATTERN = Regex("^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{$MIN_LENGTH,$MAX_LENGTH}$")
    }
}
