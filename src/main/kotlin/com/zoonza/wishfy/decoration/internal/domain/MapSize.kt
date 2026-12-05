package com.zoonza.wishfy.decoration.internal.domain

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class MapSize(
    @Column(name = "map_width", nullable = false)
    val width: Int,

    @Column(name = "map_height", nullable = false)
    val height: Int,
) {
    init {
        require(width > 0 && height > 0) { "지도 크기는 1칸 이상이어야 합니다: ${width}x$height" }
    }

    fun contains(footprint: Footprint): Boolean =
        footprint.x >= 0 && footprint.y >= 0 &&
            footprint.x + footprint.width <= width &&
            footprint.y + footprint.height <= height
}
