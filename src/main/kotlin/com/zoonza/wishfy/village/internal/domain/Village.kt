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
    uniqueConstraints = [UniqueConstraint(name = "uk_villages_owner_id", columnNames = ["owner_id"])]
)
class Village(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Column(nullable = false)
    val ownerId: Long,

    @Embedded
    var villageName: VillageName,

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

        this.visibility = visibility
    }

    fun isOwner(memberId: Long): Boolean = this.ownerId == memberId

    private fun requireOwner(memberId: Long) {
        if (!isOwner(memberId)) {
            throw BusinessException(VillageErrorCode.NOT_OWNER)
        }
    }

    companion object {
        fun create(ownerId: Long, villageName: VillageName, visibility: VillageVisibility): Village = Village(
            ownerId = ownerId,
            villageName = villageName,
            visibility = visibility,
        )
    }
}
