package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.village.internal.application.dto.CreateVillageCommand
import com.zoonza.wishfy.village.internal.application.dto.UpdateVisibilityCommand
import com.zoonza.wishfy.village.internal.application.port.`in`.VillageCommandUseCase
import com.zoonza.wishfy.village.internal.domain.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class VillageCommandService(
    private val villageRepository: VillageRepository,
) : VillageCommandUseCase {

    override fun create(command: CreateVillageCommand): Long {
        val villageName = VillageName(command.villageName)
        val visibility = VillageVisibility.from(command.visibility)

        if (villageRepository.existsByOwnerId(command.ownerId)) {
            throw BusinessException(VillageErrorCode.ALREADY_OWNS_VILLAGE)
        }

        val village = Village.create(command.ownerId, villageName, visibility)

        return villageRepository.save(village).id
    }

    @Transactional
    override fun updateVisibility(command: UpdateVisibilityCommand) {
        val visibility = VillageVisibility.from(command.visibility)

        val village = villageRepository.findById(command.villageId)
            ?: throw BusinessException(VillageErrorCode.NOT_FOUND)

        village.changeVisibility(command.requesterId, visibility)
    }
}
