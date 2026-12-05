package com.zoonza.wishfy.decoration.internal.application

import com.zoonza.wishfy.decoration.internal.application.port.`in`.VillageLayoutCommandUseCase
import com.zoonza.wishfy.decoration.internal.domain.VillageLayout
import com.zoonza.wishfy.decoration.internal.domain.VillageLayoutRepository
import org.springframework.stereotype.Service

@Service
class VillageLayoutCommandService(
    private val villageLayoutRepository: VillageLayoutRepository
) : VillageLayoutCommandUseCase {

    override fun createEmpty(villageId: Long) {
        val villageLayout = VillageLayout.createEmpty(villageId)

        villageLayoutRepository.save(villageLayout)
    }
}