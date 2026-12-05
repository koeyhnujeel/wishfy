package com.zoonza.wishfy.village.internal.presentation.rest

import com.zoonza.wishfy.common.web.CurrentMemberId
import com.zoonza.wishfy.village.internal.application.port.`in`.VillageCommandUseCase
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateOfficialVillageRequest
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateVillageResponse
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/admin/villages")
class AdminVillageController(
    private val villageCommandUseCase: VillageCommandUseCase
) {
    @PostMapping
    fun createOfficial(
        @CurrentMemberId operatorId: Long,
        @Valid @RequestBody request: CreateOfficialVillageRequest
    ): ResponseEntity<CreateVillageResponse> {
        val villageId = villageCommandUseCase.createOfficial(request.toCommand(operatorId))

        return ResponseEntity.created(URI.create("/api/villages/$villageId"))
            .body(CreateVillageResponse(villageId))
    }
}
