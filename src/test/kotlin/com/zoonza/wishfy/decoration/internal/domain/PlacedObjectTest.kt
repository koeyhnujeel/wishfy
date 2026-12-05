package com.zoonza.wishfy.decoration.internal.domain

import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.BENCH
import com.zoonza.wishfy.decoration.internal.fixture.ItemFixture.TOWNHOUSE
import com.zoonza.wishfy.decoration.internal.fixture.PlacedObjectFixture.placedObject
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

class PlacedObjectTest {

    @Nested
    @DisplayName("점유 영역")
    inner class FootprintOf {
        @ParameterizedTest
        @EnumSource(value = Rotation::class, names = ["DEG_0", "DEG_180"])
        fun `0도나 180도로 놓으면 아이템의 가로 세로 그대로 왼쪽 위 칸부터 차지한다`(rotation: Rotation) {
            val bench = placedObject(item = BENCH, x = 5, y = 8, rotation = rotation)

            bench.footprint(BENCH.size) shouldBe Footprint(x = 5, y = 8, width = 2, height = 1)
        }

        @ParameterizedTest
        @EnumSource(value = Rotation::class, names = ["DEG_90", "DEG_270"])
        fun `90도나 270도로 놓으면 가로와 세로가 바뀐다`(rotation: Rotation) {
            val bench = placedObject(item = BENCH, x = 5, y = 8, rotation = rotation)

            bench.footprint(BENCH.size) shouldBe Footprint(x = 5, y = 8, width = 1, height = 2)
        }

        @Test
        fun `점유 영역의 칸을 모두 구한다`() {
            val house = placedObject(item = TOWNHOUSE, x = 1, y = 2)

            house.footprint(TOWNHOUSE.size).cells() shouldContainExactly listOf(
                Position(1, 2), Position(2, 2), Position(3, 2),
                Position(1, 3), Position(2, 3), Position(3, 3),
                Position(1, 4), Position(2, 4), Position(3, 4),
            )
        }
    }
}
