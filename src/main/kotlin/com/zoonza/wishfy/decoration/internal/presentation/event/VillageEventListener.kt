package com.zoonza.wishfy.decoration.internal.presentation.event

import com.zoonza.wishfy.decoration.internal.application.port.`in`.VillageLayoutCommandUseCase
import com.zoonza.wishfy.village.event.VillageCreated
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class VillageEventListener(
    private val villageLayoutCommandUseCase: VillageLayoutCommandUseCase
) {
    @EventListener
    fun onVillageCreated(event: VillageCreated) {
        villageLayoutCommandUseCase.createEmpty(event.villageId)
    }
}