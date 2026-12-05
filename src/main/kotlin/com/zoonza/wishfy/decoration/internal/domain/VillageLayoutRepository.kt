package com.zoonza.wishfy.decoration.internal.domain

interface VillageLayoutRepository {
    fun save(layout: VillageLayout): VillageLayout

    fun findByVillageId(villageId: Long): VillageLayout?
}
