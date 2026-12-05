package com.zoonza.wishfy.decoration.internal.domain

data class Footprint(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
) {
    fun cells(): List<Position> =
        (y until y + height)
            .flatMap { cy -> (x until x + width)
            .map { cx -> Position(cx, cy) } }
}
