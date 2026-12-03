package com.zoonza.wishfy.village.internal.presentation.rest.dto

import com.zoonza.wishfy.village.internal.application.dto.UpdateVillageNameCommand
import jakarta.validation.constraints.NotBlank

data class UpdateVillageNameRequest(
    @field:NotBlank
    val name: String
) {
    fun toCommand(requesterId: Long, villageId: Long): UpdateVillageNameCommand = UpdateVillageNameCommand(
        requesterId = requesterId,
        villageId = villageId,
        villageName = name
    )
}
