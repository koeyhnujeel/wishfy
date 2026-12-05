package com.zoonza.wishfy.village.internal.fixture

import com.zoonza.wishfy.village.internal.application.dto.CreateOfficialVillageCommand

object CreateOfficialVillageCommandFixture {
    fun createOfficialVillageCommand(
        operatorId: Long = 99L,
        villageName: String = "공식마을",
        visibility: String = "PUBLIC",
    ): CreateOfficialVillageCommand = CreateOfficialVillageCommand(
        operatorId = operatorId,
        villageName = villageName,
        visibility = visibility,
    )
}
