package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.item
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class ItemTest {

    @Nested
    @DisplayName("등록")
    inner class Register {
        @Test
        fun `아이템을 등록하면 이름, 카테고리, 크기, 파일 키를 가진다`() {
            val item = Item.register(
                name = ItemName("주택"),
                categoryId = 1L,
                size = ItemSize(3, 3),
                modelKey = "items/a1.glb",
                thumbnailKey = "items/a1.webp",
            )

            item.name shouldBe ItemName("주택")
            item.categoryId shouldBe 1L
            item.size shouldBe ItemSize(3, 3)
            item.modelKey shouldBe "items/a1.glb"
            item.thumbnailKey shouldBe "items/a1.webp"
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "\t"])
        fun `모델 파일 키가 비어 있으면 등록할 수 없다`(modelKey: String) {
            val exception = shouldThrow<BusinessException> { item(modelKey = modelKey) }

            exception.errorCode shouldBe CommonErrorCode.INVALID_INPUT
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "\t"])
        fun `썸네일 키가 비어 있으면 등록할 수 없다`(thumbnailKey: String) {
            val exception = shouldThrow<BusinessException> { item(thumbnailKey = thumbnailKey) }

            exception.errorCode shouldBe CommonErrorCode.INVALID_INPUT
        }
    }

    @Nested
    @DisplayName("수정")
    inner class Modify {
        @Test
        fun `이름을 바꾼다`() {
            val item = item(name = "가로등")

            item.rename(ItemName("옛날 가로등"))

            item.name shouldBe ItemName("옛날 가로등")
        }

        @Test
        fun `카테고리를 바꾼다`() {
            val item = item(categoryId = 4L)

            item.changeCategory(5L)

            item.categoryId shouldBe 5L
        }

        @Test
        fun `모델 파일을 바꿔도 크기는 그대로다`() {
            val item = item(width = 2, height = 1)

            item.replaceModel(modelKey = "items/new.glb", thumbnailKey = "items/new.webp")

            item.modelKey shouldBe "items/new.glb"
            item.thumbnailKey shouldBe "items/new.webp"
            item.size shouldBe ItemSize(2, 1)
        }

        @Test
        fun `빈 파일 키로는 모델을 바꿀 수 없고 기존 파일 키가 유지된다`() {
            val item = item(modelKey = "items/old.glb", thumbnailKey = "items/old.webp")

            val exception = shouldThrow<BusinessException> {
                item.replaceModel(modelKey = " ", thumbnailKey = "items/new.webp")
            }

            exception.errorCode shouldBe CommonErrorCode.INVALID_INPUT
            item.modelKey shouldBe "items/old.glb"
            item.thumbnailKey shouldBe "items/old.webp"
        }
    }
}
