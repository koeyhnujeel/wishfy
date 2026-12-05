package com.zoonza.wishfy.decoration.internal.fixture

import com.zoonza.wishfy.decoration.internal.domain.Item
import com.zoonza.wishfy.decoration.internal.domain.ItemName
import com.zoonza.wishfy.decoration.internal.domain.ItemSize

object ItemFixture {
    /** 아직 저장하지 않은(id가 없는) 아이템. 등록 검사를 거친다. */
    fun item(
        name: String = "가로등",
        categoryId: Long = 1L,
        width: Int = 1,
        height: Int = 1,
        modelKey: String = "items/model.glb",
        thumbnailKey: String = "items/thumbnail.webp",
    ): Item = Item.register(
        name = ItemName(name),
        categoryId = categoryId,
        size = ItemSize(width, height),
        modelKey = modelKey,
        thumbnailKey = thumbnailKey,
    )

    /** 카탈로그에 저장된 것처럼 id가 있는 아이템. 배치 테스트에서 쓴다. */
    fun catalogItem(id: Long, name: String, width: Int, height: Int): Item = Item(
        id = id,
        name = ItemName(name),
        categoryId = 1L,
        size = ItemSize(width, height),
        modelKey = "items/$id.glb",
        thumbnailKey = "items/$id.webp",
    )

    /*
     * 배치 테스트에서 쓰는 카탈로그. Item은 수정할 수 있는 엔티티라, 테스트끼리 상태를 나누지 않도록 꺼낼 때마다 새로 만든다.
     */
    val STREET_LAMP: Item get() = catalogItem(id = 1L, name = "가로등", width = 1, height = 1)
    val SNOWMAN: Item get() = catalogItem(id = 2L, name = "눈사람", width = 1, height = 1)
    val BENCH: Item get() = catalogItem(id = 3L, name = "벤치", width = 2, height = 1)
    val MARKET_STALL: Item get() = catalogItem(id = 4L, name = "노점", width = 2, height = 2)
    val TOWNHOUSE: Item get() = catalogItem(id = 5L, name = "주택", width = 3, height = 3)

    val CATALOG: List<Item> get() = listOf(STREET_LAMP, SNOWMAN, BENCH, MARKET_STALL, TOWNHOUSE)
}
