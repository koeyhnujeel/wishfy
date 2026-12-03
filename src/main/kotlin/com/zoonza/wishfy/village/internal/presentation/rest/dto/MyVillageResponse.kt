package com.zoonza.wishfy.village.internal.presentation.rest.dto

import com.zoonza.wishfy.village.internal.application.dto.MyVillageResult

/**
 * 마을이 없으면 village는 null이다.
 */
data class MyVillageResponse(
    val village: VillageResponse?
) {
    data class VillageResponse(
        val villageId: Long,
        val name: String,
        val visibility: String
    )

    companion object {
        fun from(result: MyVillageResult?): MyVillageResponse = MyVillageResponse(
            village = result?.let { VillageResponse(it.villageId, it.name, it.visibility) }
        )
    }
}
