package com.zoonza.wishfy.village.internal.domain

interface VillageRepository {
    fun existsByPersonalOwnerId(ownerId: Long): Boolean

    fun save(village: Village): Village

    fun findById(id: Long): Village?

    fun findByPersonalOwnerId(ownerId: Long): Village?
}