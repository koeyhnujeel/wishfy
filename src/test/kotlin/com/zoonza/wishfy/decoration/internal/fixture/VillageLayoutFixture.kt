package com.zoonza.wishfy.decoration.internal.fixture

import com.zoonza.wishfy.decoration.internal.domain.MapSize
import com.zoonza.wishfy.decoration.internal.domain.VillageLayout

object VillageLayoutFixture {
    /** 경계를 확인하기 쉽도록 실제 지도(VillageLayout.MAP_SIZE)보다 작은 지도의 빈 배치 */
    fun villageLayout(
        villageId: Long = 1L,
        width: Int = 10,
        height: Int = 8,
    ): VillageLayout = VillageLayout(villageId = villageId, mapSize = MapSize(width, height))
}
