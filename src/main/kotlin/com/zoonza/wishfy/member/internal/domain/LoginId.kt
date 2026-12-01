package com.zoonza.wishfy.member.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
@ConsistentCopyVisibility
data class LoginId private constructor(
    @Column(name = "login_id", nullable = false, length = MAX_LENGTH)
    val value: String
) {
    init {
        if (!PATTERN.matches(value)) {
            throw BusinessException(MemberErrorCode.INVALID_LOGIN_ID)
        }
    }

    companion object {
        private const val MIN_LENGTH = 4
        private const val MAX_LENGTH = 20
        private val PATTERN = Regex("^(?=.*[a-z])[a-z0-9]{${MIN_LENGTH},${MAX_LENGTH}}$")

        private fun from(value: String): LoginId = LoginId(value.lowercase())

        operator fun invoke(value: String): LoginId = from(value)

        fun parseOrNull(value: String): LoginId? {
            val normalized = value.lowercase()
            return if (PATTERN.matches(normalized)) LoginId(normalized) else null
        }
    }
}
