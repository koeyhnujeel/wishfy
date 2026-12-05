package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.village.internal.application.dto.CreateOfficialVillageCommand
import com.zoonza.wishfy.village.internal.application.dto.CreateVillageCommand
import com.zoonza.wishfy.village.internal.application.dto.UpdateVillageNameCommand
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

        if (villageRepository.existsByPersonalOwnerId(command.ownerId)) {
            throw BusinessException(VillageErrorCode.ALREADY_OWNS_VILLAGE)
        }

        val village = Village.create(command.ownerId, villageName, visibility)

        return villageRepository.save(village).id
    }

    override fun createOfficial(command: CreateOfficialVillageCommand): Long {
        val villageName = VillageName(command.villageName)
        val visibility = VillageVisibility.from(command.visibility)

        val village = Village.createOfficial(command.operatorId, villageName, visibility)

        return villageRepository.save(village).id
    }

    @Transactional
    override fun updateName(command: UpdateVillageNameCommand) {
        val villageName = VillageName(command.villageName)
        val village = getVillageBy(command.villageId)

        village.changeName(command.requesterId, villageName)
    }

    @Transactional
    override fun updateVisibility(command: UpdateVisibilityCommand) {
        val visibility = VillageVisibility.from(command.visibility)
        val village = getVillageBy(command.villageId)

        village.changeVisibility(command.requesterId, visibility)
    }

    private fun getVillageBy(villageId: Long): Village =
        villageRepository.findById(villageId)
            ?: throw BusinessException(VillageErrorCode.NOT_FOUND)
}
