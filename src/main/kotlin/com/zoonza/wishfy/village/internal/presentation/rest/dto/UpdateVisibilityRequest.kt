package com.zoonza.wishfy.village.internal.presentation.rest.dto

import com.zoonza.wishfy.village.internal.application.dto.UpdateVisibilityCommand
import jakarta.validation.constraints.NotBlank

data class UpdateVisibilityRequest(
    @field:NotBlank
    val visibility: String
) {
    fun toCommand(requesterId: Long, villageId: Long): UpdateVisibilityCommand = UpdateVisibilityCommand(
        requesterId = requesterId,
        villageId = villageId,
        visibility = visibility
    )
}
