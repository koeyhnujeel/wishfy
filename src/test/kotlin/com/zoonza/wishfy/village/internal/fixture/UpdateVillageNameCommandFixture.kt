package com.zoonza.wishfy.village.internal.fixture

import com.zoonza.wishfy.village.internal.application.dto.UpdateVillageNameCommand

object UpdateVillageNameCommandFixture {
    fun updateVillageNameCommand(
        requesterId: Long = 1L,
        villageId: Long = 1L,
        villageName: String = "새마을",
    ): UpdateVillageNameCommand = UpdateVillageNameCommand(
        requesterId = requesterId,
        villageId = villageId,
        villageName = villageName,
    )
}
