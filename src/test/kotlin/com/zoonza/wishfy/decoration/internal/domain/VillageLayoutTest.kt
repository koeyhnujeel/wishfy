package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.BENCH
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.CATALOG
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.MARKET_STALL
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.SNOWMAN
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.STREET_LAMP
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.TOWNHOUSE
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.catalogItem
import com.zoonza.wishfy.decoration.internal.fixture.PlacedObjectFixture.placedObject
import com.zoonza.wishfy.decoration.internal.fixture.VillageLayoutFixture.villageLayout
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class VillageLayoutTest {

    @Nested
    @DisplayName("빈 배치 생성")
    inner class CreateEmpty {
        @Test
        fun `빈 배치를 만들면 마을 id와 지도 크기를 가지고 오브젝트는 없다`() {
            val layout = VillageLayout.createEmpty(villageId = 1L, mapSize = MapSize(22, 18))

            layout.villageId shouldBe 1L
            layout.mapSize shouldBe MapSize(22, 18)
            layout.objects.shouldBeEmpty()
        }
    }

    @Nested
    @DisplayName("배치 저장")
    inner class Rearrange {
        @Test
        fun `규칙을 지킨 목록으로 배치하면 그 목록으로 바뀐다`() {
            val layout = villageLayout(width = 10, height = 8)
            val objects = listOf(
                placedObject(item = TOWNHOUSE, x = 0, y = 0),
                placedObject(item = BENCH, x = 3, y = 0, rotation = Rotation.DEG_90),
                placedObject(item = STREET_LAMP, x = 9, y = 7),
            )

            layout.rearrange(objects, CATALOG)

            layout.objects shouldContainExactly objects
        }

        @Test
        fun `다시 배치하면 기존 목록은 사라지고 새 목록으로 통째로 바뀐다`() {
            val layout = villageLayout()
            layout.rearrange(listOf(placedObject(x = 0, y = 0), placedObject(x = 1, y = 0)), CATALOG)

            val newObjects = listOf(placedObject(item = SNOWMAN, x = 5, y = 5))
            layout.rearrange(newObjects, CATALOG)

            layout.objects shouldContainExactly newObjects
        }

        @Test
        fun `빈 목록으로 배치하면 오브젝트가 모두 지워진다`() {
            val layout = villageLayout()
            layout.rearrange(listOf(placedObject(x = 0, y = 0)), CATALOG)

            layout.rearrange(emptyList(), CATALOG)

            layout.objects.shouldBeEmpty()
        }

        @Test
        fun `바로 옆 칸에 붙여 놓는 것은 겹침이 아니다`() {
            val layout = villageLayout()
            val objects = listOf(
                placedObject(item = MARKET_STALL, x = 0, y = 0),
                placedObject(item = MARKET_STALL, x = 2, y = 0),
                placedObject(item = MARKET_STALL, x = 0, y = 2),
            )

            layout.rearrange(objects, CATALOG)

            layout.objects shouldContainExactly objects
        }

        @Test
        fun `지도 오른쪽 아래 끝 칸까지 꽉 차게 놓을 수 있다`() {
            val layout = villageLayout(width = 10, height = 8)
            val house = placedObject(item = TOWNHOUSE, x = 7, y = 5)

            layout.rearrange(listOf(house), CATALOG)

            layout.objects shouldContainExactly listOf(house)
        }
    }

    @Nested
    @DisplayName("배치 저장 실패")
    inner class RearrangeFailure {
        private val original = listOf(placedObject(item = SNOWMAN, x = 4, y = 4))

        private fun layoutWithOriginal(): VillageLayout =
            villageLayout(width = 10, height = 8).also { it.rearrange(original, CATALOG) }

        @Test
        fun `지도 오른쪽으로 벗어나면 배치할 수 없고 기존 배치가 그대로 유지된다`() {
            val layout = layoutWithOriginal()

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(listOf(placedObject(item = TOWNHOUSE, x = 8, y = 0)), CATALOG)
            }

            exception.errorCode shouldBe DecorationErrorCode.OUT_OF_MAP
            layout.objects shouldContainExactly original
        }

        @Test
        fun `지도 아래로 벗어나면 배치할 수 없고 기존 배치가 그대로 유지된다`() {
            val layout = layoutWithOriginal()

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(listOf(placedObject(item = TOWNHOUSE, x = 0, y = 6)), CATALOG)
            }

            exception.errorCode shouldBe DecorationErrorCode.OUT_OF_MAP
            layout.objects shouldContainExactly original
        }

        @ParameterizedTest
        @CsvSource("-1, 0", "0, -1")
        fun `좌표가 음수이면 배치할 수 없고 기존 배치가 그대로 유지된다`(x: Int, y: Int) {
            val layout = layoutWithOriginal()

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(listOf(placedObject(x = x, y = y)), CATALOG)
            }

            exception.errorCode shouldBe DecorationErrorCode.OUT_OF_MAP
            layout.objects shouldContainExactly original
        }

        @Test
        fun `회전해서 가로 세로가 바뀐 뒤 지도를 벗어나면 배치할 수 없고 기존 배치가 그대로 유지된다`() {
            val layout = layoutWithOriginal()

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(listOf(placedObject(item = BENCH, x = 0, y = 7, rotation = Rotation.DEG_90)), CATALOG)
            }

            exception.errorCode shouldBe DecorationErrorCode.OUT_OF_MAP
            layout.objects shouldContainExactly original
        }

        @Test
        fun `여러 칸 오브젝트끼리 한 칸이라도 겹치면 배치할 수 없고 기존 배치가 그대로 유지된다`() {
            val layout = layoutWithOriginal()

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(
                    listOf(
                        placedObject(item = TOWNHOUSE, x = 0, y = 0),
                        placedObject(item = MARKET_STALL, x = 2, y = 2),
                    ),
                    CATALOG,
                )
            }

            exception.errorCode shouldBe DecorationErrorCode.OVERLAPPING_OBJECTS
            layout.objects shouldContainExactly original
        }

        @Test
        fun `회전해서 늘어난 칸이 다른 오브젝트와 겹치면 배치할 수 없고 기존 배치가 그대로 유지된다`() {
            val layout = layoutWithOriginal()

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(
                    listOf(
                        placedObject(item = BENCH, x = 0, y = 0, rotation = Rotation.DEG_90),
                        placedObject(item = STREET_LAMP, x = 0, y = 1),
                    ),
                    CATALOG,
                )
            }

            exception.errorCode shouldBe DecorationErrorCode.OVERLAPPING_OBJECTS
            layout.objects shouldContainExactly original
        }

        @Test
        fun `같은 칸에 두 오브젝트를 놓으면 배치할 수 없고 기존 배치가 그대로 유지된다`() {
            val layout = layoutWithOriginal()

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(listOf(placedObject(x = 3, y = 3), placedObject(item = SNOWMAN, x = 3, y = 3)), CATALOG)
            }

            exception.errorCode shouldBe DecorationErrorCode.OVERLAPPING_OBJECTS
            layout.objects shouldContainExactly original
        }

        @Test
        fun `카탈로그에 없는 아이템이 있으면 배치할 수 없고 기존 배치가 그대로 유지된다`() {
            val layout = layoutWithOriginal()
            val unregistered = catalogItem(id = 999L, name = "없는 아이템", width = 1, height = 1)

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(listOf(placedObject(x = 0, y = 0), placedObject(item = unregistered, x = 5, y = 5)), CATALOG)
            }

            exception.errorCode shouldBe DecorationErrorCode.UNKNOWN_ITEM
            layout.objects shouldContainExactly original
        }

        @Test
        fun `기존에 놓인 아이템도 카탈로그 조회 결과에 없으면 배치할 수 없다`() {
            val layout = layoutWithOriginal()

            val exception = shouldThrow<BusinessException> {
                layout.rearrange(original, listOf(STREET_LAMP))
            }

            exception.errorCode shouldBe DecorationErrorCode.UNKNOWN_ITEM
            layout.objects shouldContainExactly original
        }
    }
}
