package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.village.internal.application.dto.MyVillageResult
import com.zoonza.wishfy.village.internal.application.port.`in`.VillageQueryUseCase
import com.zoonza.wishfy.village.internal.domain.VillageRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class VillageQueryService(
    private val villageRepository: VillageRepository,
) : VillageQueryUseCase {

    override fun findMyVillage(ownerId: Long): MyVillageResult? =
        villageRepository.findByPersonalOwnerId(ownerId)?.let(MyVillageResult::from)
}
