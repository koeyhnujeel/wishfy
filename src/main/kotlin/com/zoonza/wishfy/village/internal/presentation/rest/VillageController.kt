package com.zoonza.wishfy.village.internal.presentation.rest

import com.zoonza.wishfy.common.web.CurrentMemberId
import com.zoonza.wishfy.village.internal.application.port.`in`.VillageCommandUseCase
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateVillageRequest
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateVillageResponse
import com.zoonza.wishfy.village.internal.presentation.rest.dto.UpdateVisibilityRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URI

@RestController
@RequestMapping("/api/villages")
class VillageController(
    private val villageCommandUseCase: VillageCommandUseCase
) {
    @PostMapping
    fun create(
        @CurrentMemberId memberId: Long,
        @Valid @RequestBody request: CreateVillageRequest
    ): ResponseEntity<CreateVillageResponse> {
        val villageId = villageCommandUseCase.create(request.toCommand(memberId))

        return ResponseEntity.created(URI.create("/api/villages/$villageId"))
            .body(CreateVillageResponse(villageId))
    }

    @PatchMapping("/{villageId}/visibility")
    fun updateVisibility(
        @CurrentMemberId memberId: Long,
        @PathVariable villageId: Long,
        @Valid @RequestBody request: UpdateVisibilityRequest
    ): ResponseEntity<Unit> {
        villageCommandUseCase.updateVisibility(request.toCommand(memberId, villageId))

        return ResponseEntity.noContent().build()
    }
}
