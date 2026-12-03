package com.zoonza.wishfy.member.internal.presentation.rest

import com.zoonza.wishfy.common.web.CurrentMemberId
import com.zoonza.wishfy.member.internal.application.port.`in`.MemberCommandUseCase
import com.zoonza.wishfy.member.internal.presentation.rest.dto.RegisterMemberRequest
import com.zoonza.wishfy.member.internal.presentation.rest.dto.UpdateNicknameRequest
import com.zoonza.wishfy.member.internal.presentation.rest.dto.UpdatePasswordRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/members")
class MemberController(
    private val memberCommandUseCase: MemberCommandUseCase
) {
    @PostMapping
    fun register(@Valid @RequestBody request: RegisterMemberRequest): ResponseEntity<Unit> {
        memberCommandUseCase.register(request.toCommand())

        return ResponseEntity.status(201).build()
    }

    @PatchMapping("/me/nickname")
    fun updateNickname(
        @CurrentMemberId memberId: Long,
        @Valid @RequestBody request: UpdateNicknameRequest
    ): ResponseEntity<Unit> {
        memberCommandUseCase.updateNickname(request.toCommand(memberId))

        return ResponseEntity.noContent().build()
    }

    @PatchMapping("/me/password")
    fun updatePassword(
        @CurrentMemberId memberId: Long,
        @Valid @RequestBody request: UpdatePasswordRequest
    ): ResponseEntity<Unit> {
        memberCommandUseCase.updatePassword(request.toCommand(memberId))

        return ResponseEntity.noContent().build()
    }
}
