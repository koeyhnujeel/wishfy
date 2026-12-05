package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class ItemSize(
    @Column(name = "width", nullable = false)
    val width: Int,

    @Column(name = "height", nullable = false)
    val height: Int,
) {
    init {
        if (width < 1 || height < 1) {
            throw BusinessException(CommonErrorCode.INVALID_INPUT, "아이템 크기는 1칸 이상이어야 함: ${width}x$height")
        }
    }
}
