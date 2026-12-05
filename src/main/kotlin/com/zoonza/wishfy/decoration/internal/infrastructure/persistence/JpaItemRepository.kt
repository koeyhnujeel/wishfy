package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.decoration.internal.domain.Item
import com.zoonza.wishfy.decoration.internal.domain.ItemRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class JpaItemRepository(
    private val itemJpaRepository: ItemJpaRepository
) : ItemRepository {
    override fun save(item: Item): Item = itemJpaRepository.save(item)

    override fun findById(id: Long): Item? = itemJpaRepository.findByIdOrNull(id)

    override fun findAllByIdIn(ids: Collection<Long>): List<Item> =
        if (ids.isEmpty()) emptyList() else itemJpaRepository.findAllById(ids)
}
