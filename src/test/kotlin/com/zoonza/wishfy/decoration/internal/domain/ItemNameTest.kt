package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class ItemNameTest {

    @ParameterizedTest
    @ValueSource(strings = ["가로등", "옛날 가로등", "Street Lamp", "크리스마스 트리 (대)"])
    fun `가운데 공백이나 기호가 있는 이름을 생성할 수 있다`(value: String) {
        ItemName(value).value shouldBe value
    }

    @Test
    fun `30자 이름은 생성할 수 있다`() {
        val value = "가".repeat(30)

        ItemName(value).value shouldBe value
    }

    @Test
    fun `31자 이상 이름은 생성할 수 없다`() {
        shouldThrow<BusinessException> { ItemName("가".repeat(31)) }.errorCode shouldBe CommonErrorCode.INVALID_INPUT
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", " 가로등", "가로등 "])
    fun `비어 있거나 앞뒤에 공백이 있는 이름은 생성할 수 없다`(value: String) {
        shouldThrow<BusinessException> { ItemName(value) }.errorCode shouldBe CommonErrorCode.INVALID_INPUT
    }
}
