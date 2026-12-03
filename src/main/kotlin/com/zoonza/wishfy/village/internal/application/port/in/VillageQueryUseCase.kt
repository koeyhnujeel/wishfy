package com.zoonza.wishfy.village.internal.application.port.`in`

import com.zoonza.wishfy.village.internal.application.dto.MyVillageResult

interface VillageQueryUseCase {
    /**
     * 아직 마을을 만들지 않은 회원이면 null을 돌려준다. 오류가 아니라 정상 상태다.
     */
    fun findMyVillage(ownerId: Long): MyVillageResult?
}
