package com.zoonza.wishfy.village.internal.fixture

import com.zoonza.wishfy.village.internal.domain.Village
import com.zoonza.wishfy.village.internal.domain.VillageName
import com.zoonza.wishfy.village.internal.domain.VillageType
import com.zoonza.wishfy.village.internal.domain.VillageVisibility

object VillageFixture {
    fun village(
        id: Long = 1L,
        ownerId: Long = 1L,
        name: String = "행복마을",
        visibility: VillageVisibility = VillageVisibility.PUBLIC,
        type: VillageType = VillageType.PERSONAL,
    ): Village = Village(
        id = id,
        ownerId = ownerId,
        personalOwnerId = if (type == VillageType.PERSONAL) ownerId else null,
        villageName = VillageName(name),
        type = type,
        visibility = visibility,
    )
}
