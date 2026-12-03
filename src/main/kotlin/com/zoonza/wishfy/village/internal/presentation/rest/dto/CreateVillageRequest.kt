package com.zoonza.wishfy.village.internal.presentation.rest.dto

import com.zoonza.wishfy.village.internal.application.dto.CreateVillageCommand
import jakarta.validation.constraints.NotBlank

data class CreateVillageRequest(
    @field:NotBlank
    val name: String,

    @field:NotBlank
    val visibility: String
) {
    fun toCommand(ownerId: Long): CreateVillageCommand = CreateVillageCommand(
        ownerId = ownerId,
        villageName = name,
        visibility = visibility
    )
}
