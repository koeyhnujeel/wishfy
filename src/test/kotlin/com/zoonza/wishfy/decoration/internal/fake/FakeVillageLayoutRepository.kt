package com.zoonza.wishfy.decoration.internal.fake

import com.zoonza.wishfy.decoration.internal.domain.VillageLayout
import com.zoonza.wishfy.decoration.internal.domain.VillageLayoutRepository

class FakeVillageLayoutRepository : VillageLayoutRepository {
    private val layouts = mutableMapOf<Long, VillageLayout>()

    override fun save(layout: VillageLayout): VillageLayout {
        layouts[layout.villageId] = layout
        return layout
    }

    override fun findByVillageId(villageId: Long): VillageLayout? = layouts[villageId]

    fun count(): Int = layouts.size
}
