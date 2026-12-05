package com.zoonza.wishfy.village.internal.application.dto

data class CreateOfficialVillageCommand(
    val operatorId: Long,
    val villageName: String,
    val visibility: String,
)
