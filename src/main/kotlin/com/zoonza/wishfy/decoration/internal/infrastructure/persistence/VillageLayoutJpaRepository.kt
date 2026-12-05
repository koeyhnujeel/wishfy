package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.decoration.internal.domain.VillageLayout
import org.springframework.data.jpa.repository.JpaRepository

interface VillageLayoutJpaRepository : JpaRepository<VillageLayout, Long> {
    fun findByVillageId(villageId: Long): VillageLayout?
}
