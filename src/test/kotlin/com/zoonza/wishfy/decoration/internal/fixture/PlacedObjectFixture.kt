package com.zoonza.wishfy.decoration.internal.fixture

import com.zoonza.wishfy.decoration.internal.domain.Item
import com.zoonza.wishfy.decoration.internal.domain.PlacedObject
import com.zoonza.wishfy.decoration.internal.domain.Position
import com.zoonza.wishfy.decoration.internal.domain.Rotation

object PlacedObjectFixture {
    fun placedObject(
        item: Item = ItemFixture.STREET_LAMP,
        x: Int = 0,
        y: Int = 0,
        rotation: Rotation = Rotation.DEG_0,
    ): PlacedObject = PlacedObject(item.id, Position(x, y), rotation)
}
