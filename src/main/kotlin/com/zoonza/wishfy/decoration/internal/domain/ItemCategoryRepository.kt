package com.zoonza.wishfy.decoration.internal.domain

interface ItemCategoryRepository {
    fun save(category: ItemCategory): ItemCategory

    fun findById(id: Long): ItemCategory?

    fun existsById(id: Long): Boolean

    fun existsByName(name: ItemCategoryName): Boolean

    fun findAllOrdered(): List<ItemCategory>
}
