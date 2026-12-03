package com.zoonza.wishfy.village.internal.domain

interface VillageRepository {
    fun existsByOwnerId(ownerId: Long): Boolean

    fun save(village: Village): Village

    fun findById(id: Long): Village?
}