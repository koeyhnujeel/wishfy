package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.decoration.internal.domain.ItemCategory
import com.zoonza.wishfy.decoration.internal.domain.ItemCategoryName
import com.zoonza.wishfy.decoration.internal.domain.ItemCategoryRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class JpaItemCategoryRepository(
    private val itemCategoryJpaRepository: ItemCategoryJpaRepository
) : ItemCategoryRepository {
    override fun save(category: ItemCategory): ItemCategory = itemCategoryJpaRepository.save(category)

    override fun findById(id: Long): ItemCategory? = itemCategoryJpaRepository.findByIdOrNull(id)

    override fun existsById(id: Long): Boolean = itemCategoryJpaRepository.existsById(id)

    override fun existsByName(name: ItemCategoryName): Boolean = itemCategoryJpaRepository.existsByName(name)

    override fun findAllOrdered(): List<ItemCategory> = itemCategoryJpaRepository.findAllByOrderByDisplayOrderAscIdAsc()
}
