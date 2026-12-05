package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.decoration.internal.domain.VillageLayout
import com.zoonza.wishfy.decoration.internal.domain.VillageLayoutRepository
import org.springframework.stereotype.Repository

@Repository
class JpaVillageLayoutRepository(
    private val jpaRepository: VillageLayoutJpaRepository
) : VillageLayoutRepository {

    override fun save(layout: VillageLayout): VillageLayout {
        return jpaRepository.save(layout)
    }

    override fun findByVillageId(villageId: Long): VillageLayout? {
        return jpaRepository.findByVillageId(villageId)
    }
}
