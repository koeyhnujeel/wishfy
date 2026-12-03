package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.village.internal.application.dto.CreateVillageCommand
import com.zoonza.wishfy.village.internal.domain.*
import org.springframework.stereotype.Service

@Service
class VillageCommandService(
    private val villageRepository: VillageRepository,
) {
    fun create(command: CreateVillageCommand): Long {
        val villageName = VillageName(command.villageName)
        val visibility = VillageVisibility.from(command.visibility)

        if (villageRepository.existsByOwnerId(command.ownerId)) {
            throw BusinessException(VillageErrorCode.ALREADY_OWNS_VILLAGE)
        }

        val village = Village.create(command.ownerId, villageName, visibility)

        return villageRepository.save(village).id
    }
}
