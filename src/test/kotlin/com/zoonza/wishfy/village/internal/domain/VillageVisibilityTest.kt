package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.ValueSource

class VillageVisibilityTest {

    @ParameterizedTest
    @EnumSource(VillageVisibility::class)
    fun `공개 범위 이름으로 공개 범위를 만든다`(visibility: VillageVisibility) {
        VillageVisibility.from(visibility.name) shouldBe visibility
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "public", "FRIENDS", " PUBLIC"])
    fun `정해진 공개 범위가 아니면 만들 수 없다`(value: String) {
        shouldThrow<BusinessException> { VillageVisibility.from(value) }
            .errorCode shouldBe CommonErrorCode.INVALID_INPUT
    }
}
