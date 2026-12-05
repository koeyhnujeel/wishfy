package com.zoonza.wishfy.decoration.internal.fixture

import com.zoonza.wishfy.decoration.internal.domain.MapSize
import com.zoonza.wishfy.decoration.internal.domain.VillageLayout

object VillageLayoutFixture {
    fun villageLayout(
        villageId: Long = 1L,
        width: Int = 10,
        height: Int = 8,
    ): VillageLayout = VillageLayout.createEmpty(villageId, MapSize(width, height))
}
