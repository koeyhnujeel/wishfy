package com.zoonza.wishfy.village.internal.presentation.rest.dto

import com.zoonza.wishfy.village.internal.application.dto.CreateOfficialVillageCommand
import jakarta.validation.constraints.NotBlank

data class CreateOfficialVillageRequest(
    @field:NotBlank
    val name: String,

    @field:NotBlank
    val visibility: String
) {
    fun toCommand(operatorId: Long): CreateOfficialVillageCommand = CreateOfficialVillageCommand(
        operatorId = operatorId,
        villageName = name,
        visibility = visibility
    )
}
