package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.village.internal.fixture.VillageFixture.village
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

class VillageTest {

    @Nested
    @DisplayName("개인 마을 생성")
    inner class Create {
        @Test
        fun `마을을 생성하면 입력한 주인과 이름과 공개 범위를 가진 마을이 만들어진다`() {
            val village = Village.create(
                ownerId = 1L,
                villageName = VillageName("행복마을"),
                visibility = VillageVisibility.FRIENDS_ONLY,
            )

            village.ownerId shouldBe 1L
            village.villageName shouldBe VillageName("행복마을")
            village.visibility shouldBe VillageVisibility.FRIENDS_ONLY
        }

        @Test
        fun `개인 마을을 생성하면 종류는 개인 마을이고 개인 마을 주인 id는 주인 id다`() {
            val village = Village.create(ownerId = 1L, villageName = VillageName("행복마을"), visibility = VillageVisibility.PUBLIC)

            village.type shouldBe VillageType.PERSONAL
            village.personalOwnerId shouldBe 1L
        }
    }

    @Nested
    @DisplayName("공식 마을 생성")
    inner class CreateOfficial {
        @ParameterizedTest
        @EnumSource(value = VillageVisibility::class, names = ["PUBLIC", "PRIVATE"])
        fun `공개나 비공개 공식 마을을 만들면 운영 계정이 주인이고 개인 마을 주인 id는 비어 있다`(visibility: VillageVisibility) {
            val village = Village.createOfficial(ownerId = 99L, villageName = VillageName("공식마을"), visibility = visibility)

            village.ownerId shouldBe 99L
            village.villageName shouldBe VillageName("공식마을")
            village.type shouldBe VillageType.OFFICIAL
            village.personalOwnerId.shouldBeNull()
            village.visibility shouldBe visibility
        }

        @Test
        fun `친구 공개 공식 마을은 만들 수 없다`() {
            val exception = shouldThrow<BusinessException> {
                Village.createOfficial(ownerId = 99L, villageName = VillageName("공식마을"), visibility = VillageVisibility.FRIENDS_ONLY)
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_OFFICIAL_VILLAGE_VISIBILITY
        }
    }

    @Nested
    @DisplayName("주인 확인")
    inner class IsOwner {
        @Test
        fun `마을을 만든 회원은 주인이다`() {
            village(ownerId = 1L).isOwner(1L) shouldBe true
        }

        @Test
        fun `다른 회원은 주인이 아니다`() {
            village(ownerId = 1L).isOwner(2L) shouldBe false
        }
    }

    @Nested
    @DisplayName("이름 변경")
    inner class ChangeName {
        @Test
        fun `주인이 이름을 변경하면 바뀐다`() {
            val village = village(ownerId = 1L, name = "행복마을")

            village.changeName(requesterId = 1L, villageName = VillageName("새마을"))

            village.villageName shouldBe VillageName("새마을")
        }

        @Test
        fun `주인이 아니면 이름을 변경할 수 없고 이름이 그대로 유지된다`() {
            val village = village(ownerId = 1L, name = "행복마을")

            val exception = shouldThrow<BusinessException> {
                village.changeName(requesterId = 2L, villageName = VillageName("새마을"))
            }

            exception.errorCode shouldBe VillageErrorCode.NOT_OWNER
            village.villageName shouldBe VillageName("행복마을")
        }
    }

    @Nested
    @DisplayName("공개 범위 변경")
    inner class ChangeVisibility {
        @Test
        fun `주인이 공개 범위를 변경하면 바뀐다`() {
            val village = village(ownerId = 1L, visibility = VillageVisibility.PUBLIC)

            village.changeVisibility(requesterId = 1L, visibility = VillageVisibility.PRIVATE)

            village.visibility shouldBe VillageVisibility.PRIVATE
        }

        @Test
        fun `주인이 아니면 공개 범위를 변경할 수 없고 공개 범위가 그대로 유지된다`() {
            val village = village(ownerId = 1L, visibility = VillageVisibility.PUBLIC)

            val exception = shouldThrow<BusinessException> {
                village.changeVisibility(requesterId = 2L, visibility = VillageVisibility.PRIVATE)
            }

            exception.errorCode shouldBe VillageErrorCode.NOT_OWNER
            village.visibility shouldBe VillageVisibility.PUBLIC
        }

        @Test
        fun `개인 마을은 친구 공개로 바꿀 수 있다`() {
            val village = village(ownerId = 1L, visibility = VillageVisibility.PUBLIC, type = VillageType.PERSONAL)

            village.changeVisibility(requesterId = 1L, visibility = VillageVisibility.FRIENDS_ONLY)

            village.visibility shouldBe VillageVisibility.FRIENDS_ONLY
        }

        @Test
        fun `공식 마을은 비공개로 바꿀 수 있다`() {
            val village = village(ownerId = 99L, visibility = VillageVisibility.PUBLIC, type = VillageType.OFFICIAL)

            village.changeVisibility(requesterId = 99L, visibility = VillageVisibility.PRIVATE)

            village.visibility shouldBe VillageVisibility.PRIVATE
        }

        @Test
        fun `공식 마을은 친구 공개로 바꿀 수 없고 공개 범위가 그대로 유지된다`() {
            val village = village(ownerId = 99L, visibility = VillageVisibility.PUBLIC, type = VillageType.OFFICIAL)

            val exception = shouldThrow<BusinessException> {
                village.changeVisibility(requesterId = 99L, visibility = VillageVisibility.FRIENDS_ONLY)
            }

            exception.errorCode shouldBe VillageErrorCode.INVALID_OFFICIAL_VILLAGE_VISIBILITY
            village.visibility shouldBe VillageVisibility.PUBLIC
        }
    }
}
