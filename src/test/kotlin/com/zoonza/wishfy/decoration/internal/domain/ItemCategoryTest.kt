package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.decoration.internal.fixture.ItemCategoryFixture.itemCategory
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ItemCategoryTest {

    @Nested
    @DisplayName("생성")
    inner class Create {
        @Test
        fun `카테고리를 만들면 이름과 탭 순서를 가진다`() {
            val category = ItemCategory.create(ItemCategoryName("건물"), displayOrder = 3)

            category.name shouldBe ItemCategoryName("건물")
            category.displayOrder shouldBe 3
        }
    }

    @Nested
    @DisplayName("수정")
    inner class Modify {
        @Test
        fun `이름을 바꾼다`() {
            val category = itemCategory(name = "조명")

            category.rename(ItemCategoryName("불빛"))

            category.name shouldBe ItemCategoryName("불빛")
        }

        @Test
        fun `탭 순서를 바꾼다`() {
            val category = itemCategory(displayOrder = 1)

            category.reorder(5)

            category.displayOrder shouldBe 5
        }
    }
}
