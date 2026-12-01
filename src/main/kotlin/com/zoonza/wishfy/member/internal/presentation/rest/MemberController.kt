package com.zoonza.wishfy.member.internal.presentation.rest

import com.zoonza.wishfy.member.internal.application.MemberCommandService
import com.zoonza.wishfy.member.internal.presentation.rest.dto.RegisterMemberRequest
import com.zoonza.wishfy.member.internal.presentation.rest.dto.UpdateNicknameRequest
import com.zoonza.wishfy.member.internal.presentation.rest.dto.UpdatePasswordRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.security.Principal

@RestController
@RequestMapping("/api/members")
class MemberController(
    private val memberCommandService: MemberCommandService
) {
    @PostMapping
    fun register(@Valid @RequestBody request: RegisterMemberRequest): ResponseEntity<Unit> {
        memberCommandService.register(request.toCommand())

        return ResponseEntity.status(201).build()
    }

    @PatchMapping("/me/nickname")
    fun updateNickname(
        principal: Principal,
        @Valid @RequestBody request: UpdateNicknameRequest
    ): ResponseEntity<Unit> {
        memberCommandService.updateNickname(request.toCommand(principal.memberId()))

        return ResponseEntity.noContent().build()
    }

    @PatchMapping("/me/password")
    fun updatePassword(
        principal: Principal,
        @Valid @RequestBody request: UpdatePasswordRequest
    ): ResponseEntity<Unit> {
        memberCommandService.updatePassword(request.toCommand(principal.memberId()))

        return ResponseEntity.noContent().build()
    }

    private fun Principal.memberId(): Long = name.toLong()
}
