package com.zoonza.wishfy.village.internal.application.dto

data class UpdateVillageNameCommand(
    val requesterId: Long,
    val villageId: Long,
    val villageName: String
)
