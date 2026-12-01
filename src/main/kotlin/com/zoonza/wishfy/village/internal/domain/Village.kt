package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import jakarta.persistence.*
import java.time.Instant

@Entity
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

    @Column(nullable = false, updatable = false)
    val createdAt: Instant,

    @Column(nullable = false)
    var updatedAt: Instant,
) {
    @Version
    var version: Long = 0L
        protected set

    fun join(memberId: Long, joinedAt: Instant = Instant.now()) {
        if (this.residents.any { it.isSameMember(memberId) }) {
            throw BusinessException(VillageErrorCode.ALREADY_RESIDENT)
        }

        if (residents.size >= MAX_RESIDENTS) {
            throw BusinessException(VillageErrorCode.RESIDENT_LIMIT_REACHED)
        }

        this.residents.add(Resident(memberId, joinedAt))
        this.updatedAt = joinedAt
    }

    fun leave(memberId: Long, leaveAt: Instant = Instant.now()) {
        if (ownerId == memberId) {
            throw BusinessException(VillageErrorCode.OWNER_CANNOT_LEAVE)
        }

        this.residents.removeIf { it.isSameMember(memberId) }
        this.updatedAt = leaveAt
    }

    companion object {
        private const val MAX_VILLAGES_PER_OWNER = 3
        private const val MAX_RESIDENTS = 5

        fun create(
            ownerId: Long,
            villageName: VillageName,
            ownedVillageCount: Long,
            createdAt: Instant = Instant.now(),
        ): Village {
            if (ownedVillageCount >= MAX_VILLAGES_PER_OWNER) {
                throw BusinessException(VillageErrorCode.CREATION_LIMIT_REACHED)
            }

            return Village(
                ownerId = ownerId,
                villageName = villageName,
                residents = mutableSetOf(Resident(ownerId, createdAt)),
                createdAt = createdAt,
                updatedAt = createdAt
            )
        }
    }
}