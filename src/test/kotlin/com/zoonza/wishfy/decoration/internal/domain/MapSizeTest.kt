package com.zoonza.wishfy.decoration.internal.domain

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class MapSizeTest {

    @Nested
    @DisplayName("생성")
    inner class Create {
        @ParameterizedTest
        @CsvSource("0, 18", "22, 0", "-1, 18")
        fun `가로나 세로가 1칸보다 작은 지도는 만들 수 없다`(width: Int, height: Int) {
            shouldThrow<IllegalArgumentException> { MapSize(width, height) }
        }
    }

    @Nested
    @DisplayName("점유 영역이 지도 안에 있는지")
    inner class Contains {
        private val mapSize = MapSize(10, 8)

        @ParameterizedTest
        @CsvSource("0, 0, 1, 1", "9, 7, 1, 1", "0, 0, 10, 8", "7, 5, 3, 3")
        fun `지도 끝 칸까지는 지도 안이다`(x: Int, y: Int, width: Int, height: Int) {
            mapSize.contains(Footprint(x, y, width, height)) shouldBe true
        }

        @ParameterizedTest
        @CsvSource("-1, 0, 1, 1", "0, -1, 1, 1", "10, 0, 1, 1", "0, 8, 1, 1", "8, 0, 3, 1", "0, 6, 1, 3")
        fun `한 칸이라도 지도 밖에 걸치면 지도 밖이다`(x: Int, y: Int, width: Int, height: Int) {
            mapSize.contains(Footprint(x, y, width, height)) shouldBe false
        }
    }
}
