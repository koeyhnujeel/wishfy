package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant

@Entity
@EntityListeners(AuditingEntityListener::class)
@Table(
    name = "villages",
    uniqueConstraints = [UniqueConstraint(name = "uk_villages_personal_owner_id", columnNames = ["personal_owner_id"])]
)
class Village(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Column(nullable = false)
    val ownerId: Long,

    @Column(nullable = true)
    val personalOwnerId: Long?,

    @Embedded
    var villageName: VillageName,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    val type: VillageType,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var visibility: VillageVisibility,
) {
    @CreatedDate
    @Column(nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @LastModifiedDate
    @Column(nullable = false)
    lateinit var updatedAt: Instant
        protected set

    fun changeName(requesterId: Long, villageName: VillageName) {
        requireOwner(requesterId)

        this.villageName = villageName
    }

    fun changeVisibility(requesterId: Long, visibility: VillageVisibility) {
        requireOwner(requesterId)
        requireAllowedVisibility(type, visibility)

        this.visibility = visibility
    }

    fun isOwner(memberId: Long): Boolean = this.ownerId == memberId

    private fun requireOwner(memberId: Long) {
        if (!isOwner(memberId)) {
            throw BusinessException(VillageErrorCode.NOT_OWNER)
        }
    }

    companion object {
        fun createOfficial(ownerId: Long, villageName: VillageName, visibility: VillageVisibility): Village {
            requireAllowedVisibility(VillageType.OFFICIAL, visibility)

            return Village(
                ownerId = ownerId,
                personalOwnerId = null,
                villageName = villageName,
                type = VillageType.OFFICIAL,
                visibility = visibility,
            )
        }

        fun create(ownerId: Long, villageName: VillageName, visibility: VillageVisibility): Village = Village(
            ownerId = ownerId,
            personalOwnerId = ownerId,
            villageName = villageName,
            type = VillageType.PERSONAL,
            visibility = visibility,
        )

        private fun requireAllowedVisibility(type: VillageType, visibility: VillageVisibility) {
            if (!type.allows(visibility)) {
                throw BusinessException(VillageErrorCode.INVALID_OFFICIAL_VILLAGE_VISIBILITY)
            }
        }
    }
}
