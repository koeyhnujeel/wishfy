package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class ItemCategoryName(
    @Column(name = "name", nullable = false, length = MAX_LENGTH)
    val value: String
) {
    init {
        if (value.isBlank() || value != value.trim() || value.length > MAX_LENGTH) {
            throw BusinessException(CommonErrorCode.INVALID_INPUT, "카테고리 이름 형식이 아님: '$value'")
        }
    }

    companion object {
        const val MAX_LENGTH = 20
    }
}
