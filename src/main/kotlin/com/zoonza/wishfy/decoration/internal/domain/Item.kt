package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.common.error.CommonErrorCode
import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant

@Entity
@EntityListeners(AuditingEntityListener::class)
@Table(name = "items")
class Item(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,

    @Embedded
    var name: ItemName,

    @Column(nullable = false)
    var categoryId: Long,

    @Embedded
    val size: ItemSize,

    @Column(nullable = false)
    var modelKey: String,

    @Column(nullable = false)
    var thumbnailKey: String,
) {
    @CreatedDate
    @Column(nullable = false, updatable = false)
    lateinit var createdAt: Instant
        protected set

    @LastModifiedDate
    @Column(nullable = false)
    lateinit var updatedAt: Instant
        protected set

    fun rename(name: ItemName) {
        this.name = name
    }

    fun changeCategory(categoryId: Long) {
        this.categoryId = categoryId
    }

    fun replaceModel(modelKey: String, thumbnailKey: String) {
        requireFileKeys(modelKey, thumbnailKey)

        this.modelKey = modelKey
        this.thumbnailKey = thumbnailKey
    }

    companion object {
        fun register(
            name: ItemName,
            categoryId: Long,
            size: ItemSize,
            modelKey: String,
            thumbnailKey: String,
        ): Item {
            requireFileKeys(modelKey, thumbnailKey)

            return Item(
                name = name,
                categoryId = categoryId,
                size = size,
                modelKey = modelKey,
                thumbnailKey = thumbnailKey,
            )
        }

        private fun requireFileKeys(modelKey: String, thumbnailKey: String) {
            if (modelKey.isBlank() || thumbnailKey.isBlank()) {
                throw BusinessException(CommonErrorCode.INVALID_INPUT, "파일 키가 비어 있음")
            }
        }
    }
}
