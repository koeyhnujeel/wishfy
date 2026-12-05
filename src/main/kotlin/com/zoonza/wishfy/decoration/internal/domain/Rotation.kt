package com.zoonza.wishfy.decoration.internal.domain

enum class Rotation(
    val degrees: Int,
) {
    DEG_0(0),
    DEG_90(90),
    DEG_180(180),
    DEG_270(270);

    val swapsAxes: Boolean
        get() = this == DEG_90 || this == DEG_270
}
