package com.zoonza.wishfy.village.internal.application.dto

data class UpdateVisibilityCommand(
    val requesterId: Long,
    val villageId: Long,
    val visibility: String
)
