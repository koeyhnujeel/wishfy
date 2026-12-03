package com.zoonza.wishfy.village.internal.fixture

import com.zoonza.wishfy.village.internal.application.dto.UpdateVisibilityCommand

object UpdateVisibilityCommandFixture {
    fun updateVisibilityCommand(
        requesterId: Long = 1L,
        villageId: Long = 1L,
        visibility: String = "PRIVATE",
    ): UpdateVisibilityCommand = UpdateVisibilityCommand(
        requesterId = requesterId,
        villageId = villageId,
        visibility = visibility,
    )
}
