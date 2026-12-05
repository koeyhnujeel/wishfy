package com.zoonza.wishfy.village.internal.infrastructure.persistence

import com.zoonza.wishfy.village.internal.domain.Village
import org.springframework.data.jpa.repository.JpaRepository

interface VillageJpaRepository : JpaRepository<Village, Long> {
    fun existsByPersonalOwnerId(ownerId: Long): Boolean

    fun findByPersonalOwnerId(ownerId: Long): Village?
}