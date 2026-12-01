package com.zoonza.wishfy.member.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class Nickname(
    @Column(name = "nickname", nullable = false, length = MAX_LENGTH)
    val value: String
) {
    init {
        if (!PATTERN.matches(value)) {
            throw BusinessException(MemberErrorCode.INVALID_NICKNAME)
        }
    }

    companion object {
        private const val MAX_LENGTH = 21
        private val PATTERN = Regex("^[가-힣a-zA-Z0-9_]{1,$MAX_LENGTH}$")
    }
}

