package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant

@Entity
@EntityListeners(AuditingEntityListener::class)
@Table(
    name = "village_layouts",
    uniqueConstraints = [UniqueConstraint(name = "uk_village_layouts_village_id", columnNames = ["village_id"])]
)
class VillageLayout(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Column(nullable = false)
    val villageId: Long,

    @Embedded
    val mapSize: MapSize,
) {
    @ElementCollection
    @CollectionTable(name = "village_layout_objects", joinColumns = [JoinColumn(name = "village_layout_id")])
    private val placedObjects: MutableList<PlacedObject> = mutableListOf()

    @Version
    @Column(nullable = false)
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

    val objects: List<PlacedObject>
        get() = placedObjects.toList()

    fun rearrange(objects: List<PlacedObject>, items: Collection<Item>) {
        requireArrangeable(objects, items.associate { it.id to it.size })

        placedObjects.clear()
        placedObjects.addAll(objects)
    }

    private fun requireArrangeable(objects: List<PlacedObject>, sizes: Map<Long, ItemSize>) {
        val occupiedBy = IntArray(mapSize.width * mapSize.height) { EMPTY }

        objects.forEachIndexed { index, placedObject ->
            val size = sizes[placedObject.itemId]
                ?: throw BusinessException(DecorationErrorCode.UNKNOWN_ITEM, "objects[$index] itemId=${placedObject.itemId}")
            val footprint = placedObject.footprint(size)

            if (!mapSize.contains(footprint)) {
                throw BusinessException(DecorationErrorCode.OUT_OF_MAP, "objects[$index] $footprint, map $mapSize")
            }

            for (cell in footprint.cells()) {
                val cellIndex = cell.y * mapSize.width + cell.x
                val occupant = occupiedBy[cellIndex]

                if (occupant != EMPTY) {
                    throw BusinessException(
                        DecorationErrorCode.OVERLAPPING_OBJECTS,
                        "objects[$index]와 objects[$occupant]가 (${cell.x}, ${cell.y})에서 겹침"
                    )
                }

                occupiedBy[cellIndex] = index
            }
        }
    }

    companion object {
        private const val EMPTY = -1
        val MAP_SIZE = MapSize(100, 100)

        fun createEmpty(villageId: Long): VillageLayout =
            VillageLayout(villageId = villageId, mapSize = MAP_SIZE)
    }
}
