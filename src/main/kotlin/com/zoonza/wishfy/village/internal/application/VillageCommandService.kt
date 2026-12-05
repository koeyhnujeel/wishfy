package com.zoonza.wishfy.village.internal.application

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.village.event.VillageCreated
import com.zoonza.wishfy.village.internal.application.dto.CreateOfficialVillageCommand
import com.zoonza.wishfy.village.internal.application.dto.CreateVillageCommand
import com.zoonza.wishfy.village.internal.application.dto.UpdateVillageNameCommand
import com.zoonza.wishfy.village.internal.application.dto.UpdateVisibilityCommand
import com.zoonza.wishfy.village.internal.application.port.`in`.VillageCommandUseCase
import com.zoonza.wishfy.village.internal.domain.*
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class VillageCommandService(
    private val villageRepository: VillageRepository,
    private val eventPublisher: ApplicationEventPublisher
) : VillageCommandUseCase {

    @Transactional
    override fun create(command: CreateVillageCommand): Long {
        val villageName = VillageName(command.villageName)
        val visibility = VillageVisibility.from(command.visibility)

        if (villageRepository.existsByPersonalOwnerId(command.ownerId)) {
            throw BusinessException(VillageErrorCode.ALREADY_OWNS_VILLAGE)
        }

        val village = Village.create(command.ownerId, villageName, visibility)
        val savedVillage = villageRepository.save(village)

        publishVillageCreatedEvent(savedVillage.id)

        return savedVillage.id
    }

    @Transactional
    override fun createOfficial(command: CreateOfficialVillageCommand): Long {
        val villageName = VillageName(command.villageName)
        val visibility = VillageVisibility.from(command.visibility)

        val village = Village.createOfficial(command.operatorId, villageName, visibility)
        val savedVillage = villageRepository.save(village)

        publishVillageCreatedEvent(savedVillage.id)

        return savedVillage.id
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

    private fun publishVillageCreatedEvent(villageId: Long) =
        eventPublisher.publishEvent(VillageCreated(villageId))

}
