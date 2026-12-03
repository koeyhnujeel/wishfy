package com.zoonza.wishfy.member.internal.infrastructure.persistence

import com.zoonza.wishfy.member.internal.domain.LoginId
import com.zoonza.wishfy.member.internal.domain.Member
import com.zoonza.wishfy.member.internal.domain.Nickname
import org.springframework.data.jpa.repository.JpaRepository

interface MemberJpaRepository : JpaRepository<Member, Long> {
    fun existsByLoginId(loginId: LoginId): Boolean

    fun existsByNickname(nickname: Nickname): Boolean

    fun findByLoginId(loginId: LoginId): Member?
}