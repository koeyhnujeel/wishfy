package com.zoonza.wishfy.village.internal.application.dto

import com.zoonza.wishfy.village.internal.domain.Village

data class MyVillageResult(
    val villageId: Long,
    val name: String,
    val visibility: String
) {
    companion object {
        fun from(village: Village): MyVillageResult = MyVillageResult(
            villageId = village.id,
            name = village.villageName.value,
            visibility = village.visibility.name
        )
    }
}
