package com.zoonza.wishfy.village.internal.infrastructure.persistence

import com.zoonza.wishfy.village.internal.domain.Village
import com.zoonza.wishfy.village.internal.domain.VillageRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class JpaVillageRepository(
    private val jpaRepository: VillageJpaRepository
) : VillageRepository {

    override fun existsByPersonalOwnerId(ownerId: Long): Boolean {
        return jpaRepository.existsByPersonalOwnerId(ownerId)
    }

    override fun save(village: Village): Village {
        return jpaRepository.save(village)
    }

    override fun findById(id: Long): Village? {
        return jpaRepository.findByIdOrNull(id)
    }

    override fun findByPersonalOwnerId(ownerId: Long): Village? {
        return jpaRepository.findByPersonalOwnerId(ownerId)
    }
}