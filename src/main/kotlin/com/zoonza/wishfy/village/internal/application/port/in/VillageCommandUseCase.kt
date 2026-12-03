package com.zoonza.wishfy.village.internal.application.port.`in`

import com.zoonza.wishfy.village.internal.application.dto.CreateVillageCommand
import com.zoonza.wishfy.village.internal.application.dto.UpdateVisibilityCommand

interface VillageCommandUseCase {
    fun create(command: CreateVillageCommand): Long

    fun updateVisibility(command: UpdateVisibilityCommand)
}