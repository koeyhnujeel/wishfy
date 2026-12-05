package com.zoonza.wishfy.village.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class VillageNameTest {

    @Nested
    @DisplayName("생성할 수 있는 이름")
    inner class Valid {
        @ParameterizedTest
        @ValueSource(strings = ["행복마을", "Happy", "마을1", "Village123", "우리Village1"])
        fun `한글, 영문, 숫자로 된 이름`(value: String) {
            VillageName(value).value shouldBe value
        }

        @ParameterizedTest
        @ValueSource(strings = ["행복 마을", "즐거운 운때 마을", "Happy 마을 1", " 행복마을", "행복마을 ", "행복  마을"])
        fun `공백이 있는 이름은 공백을 그대로 둔다`(value: String) {
            VillageName(value).value shouldBe value
        }

        @ParameterizedTest
        @ValueSource(strings = ["집", "가가가가가가가가가가가", "가나다라마 바사아자차"])
        fun `공백을 포함해 1자부터 11자까지`(value: String) {
            VillageName(value).value shouldBe value
        }

        @Test
        fun `값이 같은 이름은 동등하다`() {
            VillageName("행복마을") shouldBe VillageName("행복마을")
        }
    }

    @Nested
    @DisplayName("빈 이름")
    inner class Blank {
        @ParameterizedTest
        @ValueSource(strings = ["", " ", "   "])
        fun `비어 있거나 공백만 있는 이름은 생성할 수 없다`(value: String) {
            shouldThrow<BusinessException> { VillageName(value) }.errorCode shouldBe VillageErrorCode.BLANK_VILLAGE_NAME
        }
    }

    @Nested
    @DisplayName("길이")
    inner class Length {
        @ParameterizedTest
        @ValueSource(strings = ["가가가가가가가가가가가가", "가나다라마 바사아자차카"])
        fun `공백을 포함해 12자 이상인 이름은 생성할 수 없다`(value: String) {
            shouldThrow<BusinessException> { VillageName(value) }.errorCode shouldBe VillageErrorCode.TOO_LONG_VILLAGE_NAME
        }
    }

    @Nested
    @DisplayName("문자")
    inner class Character {
        @ParameterizedTest
        @ValueSource(strings = ["행복_마을", "행복마을!", "행복-마을", "마을🏠"])
        fun `특수문자나 이모지가 있는 이름은 생성할 수 없다`(value: String) {
            shouldThrow<BusinessException> { VillageName(value) }.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_NAME_CHARACTER
        }

        @ParameterizedTest
        @ValueSource(strings = ["행복\n마을", "행복\t마을", "행복　마을"])
        fun `일반 공백이 아닌 줄바꿈, 탭, 전각 공백이 있는 이름은 생성할 수 없다`(value: String) {
            shouldThrow<BusinessException> { VillageName(value) }.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_NAME_CHARACTER
        }

        @ParameterizedTest
        @ValueSource(strings = ["ㅎㅂ", "행ㅂ마을", "ㅋㅋㅋ"])
        fun `완성되지 않은 한글 자모가 있는 이름은 생성할 수 없다`(value: String) {
            shouldThrow<BusinessException> { VillageName(value) }.errorCode shouldBe VillageErrorCode.INVALID_VILLAGE_NAME_CHARACTER
        }
    }

    @Nested
    @DisplayName("검사 순서")
    inner class Order {
        @Test
        fun `공백만으로 12자 이상이면 빈 이름 오류를 알린다`() {
            shouldThrow<BusinessException> { VillageName(" ".repeat(12)) }.errorCode shouldBe VillageErrorCode.BLANK_VILLAGE_NAME
        }

        @Test
        fun `12자 이상이고 특수문자도 있으면 길이 오류를 알린다`() {
            shouldThrow<BusinessException> { VillageName("가나다라마바사아자차카!") }.errorCode shouldBe VillageErrorCode.TOO_LONG_VILLAGE_NAME
        }
    }
}
