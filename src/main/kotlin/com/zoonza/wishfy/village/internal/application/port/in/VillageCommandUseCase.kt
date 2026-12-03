package com.zoonza.wishfy.village.internal.application.port.`in`

import com.zoonza.wishfy.village.internal.application.dto.CreateVillageCommand
import com.zoonza.wishfy.village.internal.application.dto.UpdateVillageNameCommand
import com.zoonza.wishfy.village.internal.application.dto.UpdateVisibilityCommand

interface VillageCommandUseCase {
    fun create(command: CreateVillageCommand): Long

    fun updateName(command: UpdateVillageNameCommand)

    fun updateVisibility(command: UpdateVisibilityCommand)
}