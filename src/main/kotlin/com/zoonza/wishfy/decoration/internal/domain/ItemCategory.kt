package com.zoonza.wishfy.decoration.internal.domain

import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant

@Entity
@EntityListeners(AuditingEntityListener::class)
@Table(
    name = "item_categories",
    uniqueConstraints = [UniqueConstraint(name = "uk_item_categories_name", columnNames = ["name"])]
)
class ItemCategory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Embedded
    var name: ItemCategoryName,

    @Column(nullable = false)
    var displayOrder: Int,
) {
    @CreatedDate
    @Column(nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @LastModifiedDate
    @Column(nullable = false)
    lateinit var updatedAt: Instant
        protected set

    fun rename(name: ItemCategoryName) {
        this.name = name
    }

    fun reorder(displayOrder: Int) {
        this.displayOrder = displayOrder
    }

    companion object {
        fun create(name: ItemCategoryName, displayOrder: Int): ItemCategory =
            ItemCategory(name = name, displayOrder = displayOrder)
    }
}
