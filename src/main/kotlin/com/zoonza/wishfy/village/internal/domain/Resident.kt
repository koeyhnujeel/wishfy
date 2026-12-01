package com.zoonza.wishfy.village.internal.domain

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import java.time.Instant

@Embeddable
data class Resident(
    @Column(nullable = false)
    val memberId: Long,

    @Column(nullable = false)
    val joinedAt: Instant
) {
    fun isSameMember(memberId: Long): Boolean = this.memberId == memberId
}
