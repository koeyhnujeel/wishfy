package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ItemSizeTest {

    @Test
    fun `1칸짜리 크기는 생성할 수 있다`() {
        ItemSize(1, 1) shouldBe ItemSize(width = 1, height = 1)
    }

    @ParameterizedTest
    @CsvSource("0, 1", "1, 0", "-1, 1", "1, -1")
    fun `가로나 세로가 1칸보다 작은 크기는 생성할 수 없다`(width: Int, height: Int) {
        shouldThrow<BusinessException> { ItemSize(width, height) }.errorCode shouldBe CommonErrorCode.INVALID_INPUT
    }
}
