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
    indexes = [Index(name = "idx_villages_owner_id", columnList = "owner_id")]
)
class Village(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Column(nullable = false)
    var ownerId: Long,

    @Embedded
    var villageName: VillageName,

    @ElementCollection
    @CollectionTable(
        name = "village_residents",
        joinColumns = [JoinColumn(name = "village_id")],
        uniqueConstraints = [
            UniqueConstraint(name = "uk_village_residents_village_member", columnNames = ["village_id", "member_id"])
        ]
    )
    val residents: MutableSet<Resident>,
) {
    @Version
    var version: Long = 0L
        protected set

    @CreatedDate
    @Column(nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @LastModifiedDate
    @Column(nullable = false)
    lateinit var updatedAt: Instant
        protected set

    fun join(memberId: Long, joinedAt: Instant = Instant.now()) {
        if (this.residents.any { it.isSameMember(memberId) }) {
            throw BusinessException(VillageErrorCode.ALREADY_RESIDENT)
        }

        if (residents.size >= MAX_RESIDENTS) {
            throw BusinessException(VillageErrorCode.RESIDENT_LIMIT_REACHED)
        }

        this.residents.add(Resident(memberId, joinedAt))
    }

    fun leave(memberId: Long) {
        if (ownerId == memberId) {
            throw BusinessException(VillageErrorCode.OWNER_CANNOT_LEAVE)
        }

        this.residents.removeIf { it.isSameMember(memberId) }
    }

    companion object {
        private const val MAX_VILLAGES_PER_OWNER = 3
        private const val MAX_RESIDENTS = 5

        fun create(
            ownerId: Long,
            villageName: VillageName,
            ownedVillageCount: Long,
            joinedAt: Instant = Instant.now(),
        ): Village {
            if (ownedVillageCount >= MAX_VILLAGES_PER_OWNER) {
                throw BusinessException(VillageErrorCode.CREATION_LIMIT_REACHED)
            }

            return Village(
                ownerId = ownerId,
                villageName = villageName,
                residents = mutableSetOf(Resident(ownerId, joinedAt))
            )
        }
    }
}