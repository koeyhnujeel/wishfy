package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.decoration.internal.domain.ItemCategory
import com.zoonza.wishfy.decoration.internal.domain.ItemCategoryName
import org.springframework.data.jpa.repository.JpaRepository

interface ItemCategoryJpaRepository : JpaRepository<ItemCategory, Long> {
    fun existsByName(name: ItemCategoryName): Boolean

    fun findAllByOrderByDisplayOrderAscIdAsc(): List<ItemCategory>
}
