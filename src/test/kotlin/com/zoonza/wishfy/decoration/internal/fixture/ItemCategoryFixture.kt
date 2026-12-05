package com.zoonza.wishfy.decoration.internal.fixture

import com.zoonza.wishfy.decoration.internal.domain.ItemCategory
import com.zoonza.wishfy.decoration.internal.domain.ItemCategoryName

object ItemCategoryFixture {
    fun itemCategory(
        name: String = "조명",
        displayOrder: Int = 1,
    ): ItemCategory = ItemCategory.create(ItemCategoryName(name), displayOrder)
}
