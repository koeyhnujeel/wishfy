package com.zoonza.wishfy.village.internal.fake

import com.zoonza.wishfy.village.internal.domain.Village
import com.zoonza.wishfy.village.internal.domain.VillageRepository

class FakeVillageRepository : VillageRepository {
    private val villages = mutableMapOf<Long, Village>()
    private var sequence = 0L

    override fun existsByPersonalOwnerId(ownerId: Long): Boolean =
        villages.values.any { it.personalOwnerId == ownerId }

    override fun save(village: Village): Village {
        val saved = if (village.id == 0L) village.withId(++sequence) else village
        sequence = maxOf(sequence, saved.id)
        villages[saved.id] = saved
        return saved
    }

    override fun findById(id: Long): Village? = villages[id]

    override fun findByPersonalOwnerId(ownerId: Long): Village? =
        villages.values.find { it.personalOwnerId == ownerId }

    fun count(): Int = villages.size

    fun clear() {
        villages.clear()
        sequence = 0L
    }

    private fun Village.withId(id: Long): Village = Village(
        id = id,
        ownerId = ownerId,
        personalOwnerId = personalOwnerId,
        villageName = villageName,
        type = type,
        visibility = visibility,
    )
}
