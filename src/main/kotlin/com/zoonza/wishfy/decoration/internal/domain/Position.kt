package com.zoonza.wishfy.decoration.internal.domain

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class Position(
    @Column(name = "x", nullable = false)
    val x: Int,

    @Column(name = "y", nullable = false)
    val y: Int,
)
