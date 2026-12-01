package com.zoonza.wishfy.member.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(
    name = "members",
    uniqueConstraints = [UniqueConstraint(name = "uk_members_login_id", columnNames = ["login_id"])]
)
class Member(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Embedded
    val loginId: LoginId,

    @Column(nullable = false)
    var encodedPassword: String,

    @Embedded
    var nickname: Nickname,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    val role: MemberRole,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant,

    @Column(nullable = false)
    var updatedAt: Instant
) {
    fun changeNickname(newNickname: Nickname) {
        this.nickname = newNickname
        this.updatedAt = Instant.now()
    }

    fun changePassword(
        currentPassword: String,
        newPassword: RawPassword,
        passwordEncoder: PasswordEncoder
    ) {
        if (!verifyPassword(currentPassword, passwordEncoder)) {
            throw BusinessException(MemberErrorCode.CURRENT_PASSWORD_MISMATCH)
        }

        this.encodedPassword = passwordEncoder.encode(newPassword.value)
        this.updatedAt = Instant.now()
    }

    fun verifyPassword(input: String, passwordEncoder: PasswordEncoder): Boolean =
        passwordEncoder.matches(input, this.encodedPassword)

    companion object {
        fun register(
            loginId: LoginId,
            rawPassword: RawPassword,
            nickname: Nickname,
            passwordEncoder: PasswordEncoder
        ): Member {
            val now = Instant.now()
            return Member(
                loginId = loginId,
                encodedPassword = passwordEncoder.encode(rawPassword.value),
                nickname = nickname,
                role = MemberRole.MEMBER,
                createdAt = now,
                updatedAt = now
            )
        }
    }
}