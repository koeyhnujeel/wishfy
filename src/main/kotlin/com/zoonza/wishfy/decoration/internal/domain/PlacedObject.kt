package com.zoonza.wishfy.decoration.internal.domain

import jakarta.persistence.*

@Embeddable
data class PlacedObject(
    @Column(name = "item_id", nullable = false)
    val itemId: Long,

    @Embedded
    val position: Position,

    @Enumerated(EnumType.STRING)
    @Column(name = "rotation", nullable = false, length = 10)
    val rotation: Rotation,
) {
    fun footprint(size: ItemSize): Footprint {
        val width = if (rotation.swapsAxes) size.height else size.width
        val height = if (rotation.swapsAxes) size.width else size.height

        return Footprint(position.x, position.y, width, height)
    }
}
