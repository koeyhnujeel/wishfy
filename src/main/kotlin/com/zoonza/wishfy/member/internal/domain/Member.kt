package com.zoonza.wishfy.member.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant

@Entity
@EntityListeners(AuditingEntityListener::class)
@Table(
    name = "members",
    uniqueConstraints = [
        UniqueConstraint(name = "uk_members_login_id", columnNames = ["login_id"]),
        UniqueConstraint(name = "uk_members_nickname", columnNames = ["nickname"])
    ]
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
    val role: MemberRole
) {
    @CreatedDate
    @Column(nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @LastModifiedDate
    @Column(nullable = false)
    lateinit var updatedAt: Instant
        protected set

    fun changeNickname(newNickname: Nickname) {
        this.nickname = newNickname
    }

    fun hasNicknameIgnoringCase(nickname: Nickname): Boolean =
        this.nickname.value.equals(nickname.value, ignoreCase = true)

    fun changePassword(
        currentPassword: String,
        newPassword: RawPassword,
        passwordEncoder: PasswordEncoder
    ) {
        if (!verifyPassword(currentPassword, passwordEncoder)) {
            throw BusinessException(MemberErrorCode.CURRENT_PASSWORD_MISMATCH)
        }

        this.encodedPassword = passwordEncoder.encode(newPassword.value)
    }

    fun verifyPassword(input: String, passwordEncoder: PasswordEncoder): Boolean =
        passwordEncoder.matches(input, this.encodedPassword)

    companion object {
        fun register(
            loginId: LoginId,
            rawPassword: RawPassword,
            nickname: Nickname,
            passwordEncoder: PasswordEncoder
        ): Member = Member(
            loginId = loginId,
            encodedPassword = passwordEncoder.encode(rawPassword.value),
            nickname = nickname,
            role = MemberRole.MEMBER
        )
    }
}