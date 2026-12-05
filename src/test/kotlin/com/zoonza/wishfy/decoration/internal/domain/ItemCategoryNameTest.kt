package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class ItemCategoryNameTest {

    @ParameterizedTest
    @ValueSource(strings = ["건물", "눈 장식", "Lights"])
    fun `가운데 공백이 있는 이름을 생성할 수 있다`(value: String) {
        ItemCategoryName(value).value shouldBe value
    }

    @Test
    fun `20자 이름은 생성할 수 있다`() {
        val value = "가".repeat(20)

        ItemCategoryName(value).value shouldBe value
    }

    @Test
    fun `21자 이상 이름은 생성할 수 없다`() {
        shouldThrow<BusinessException> { ItemCategoryName("가".repeat(21)) }.errorCode shouldBe CommonErrorCode.INVALID_INPUT
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", " 건물", "건물 "])
    fun `비어 있거나 앞뒤에 공백이 있는 이름은 생성할 수 없다`(value: String) {
        shouldThrow<BusinessException> { ItemCategoryName(value) }.errorCode shouldBe CommonErrorCode.INVALID_INPUT
    }
}
