package com.zoonza.wishfy.decoration.internal.infrastructure.persistence

import com.zoonza.wishfy.decoration.internal.domain.Item
import org.springframework.data.jpa.repository.JpaRepository

interface ItemJpaRepository : JpaRepository<Item, Long>
