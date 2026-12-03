package com.zoonza.wishfy.village.internal.infrastructure.persistence

import com.zoonza.wishfy.village.internal.domain.Village
import org.springframework.data.jpa.repository.JpaRepository

interface VillageJpaRepository : JpaRepository<Village, Long> {
    fun existsByOwnerId(ownerId: Long): Boolean

    fun findByOwnerId(ownerId: Long): Village?
}