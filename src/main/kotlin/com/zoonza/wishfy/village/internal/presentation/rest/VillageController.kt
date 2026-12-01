package com.zoonza.wishfy.village.internal.presentation.rest

import com.zoonza.wishfy.common.web.CurrentMemberId
import com.zoonza.wishfy.village.internal.application.VillageCommandService
import com.zoonza.wishfy.village.internal.application.dto.LeaveVillageCommand
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateVillageRequest
import com.zoonza.wishfy.village.internal.presentation.rest.dto.CreateVillageResponse
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/villages")
class VillageController(
    private val villageCommandService: VillageCommandService
) {
    @PostMapping
    fun create(
        @CurrentMemberId memberId: Long,
        @Valid @RequestBody request: CreateVillageRequest
    ): ResponseEntity<CreateVillageResponse> {
        val villageId = villageCommandService.create(request.toCommand(memberId))

        return ResponseEntity.created(URI.create("/api/villages/$villageId"))
            .body(CreateVillageResponse(villageId))
    }

    @DeleteMapping("/{villageId}/residents/me")
    fun leave(
        @CurrentMemberId memberId: Long,
        @PathVariable villageId: Long
    ): ResponseEntity<Unit> {
        villageCommandService.leave(LeaveVillageCommand(villageId = villageId, memberId = memberId))

        return ResponseEntity.noContent().build()
    }
}
