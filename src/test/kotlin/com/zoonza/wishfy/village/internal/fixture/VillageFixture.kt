package com.zoonza.wishfy.village.internal.fixture

import com.zoonza.wishfy.village.internal.domain.Village
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.domain.VillageVisibility

object VillageFixture {
    fun village(
        id: Long = 1L,
        ownerId: Long = 1L,
        name: String = "행복마을",
        visibility: VillageVisibility = VillageVisibility.PUBLIC,
    ): Village = Village(
        id = id,
        ownerId = ownerId,
        villageName = VillageName(name),
        visibility = visibility,
    )
}
