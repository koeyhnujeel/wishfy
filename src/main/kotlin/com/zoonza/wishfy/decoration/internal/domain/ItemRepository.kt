package com.zoonza.wishfy.decoration.internal.domain

interface ItemRepository {
    fun save(item: Item): Item

    fun findById(id: Long): Item?

    fun findAllByIdIn(ids: Collection<Long>): List<Item>
}
