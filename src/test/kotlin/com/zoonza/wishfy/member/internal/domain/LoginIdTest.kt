package com.zoonza.wishfy.member.internal.domain

import com.zoonza.wishfy.common.error.BusinessException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class LoginIdTest {

    @Nested
    @DisplayName("생성")
    inner class Create {
        @Test
        fun `영문 소문자와 숫자로 된 아이디를 생성할 수 있다`() {
            LoginId("zoonza123").value shouldBe "zoonza123"
        }

        @Test
        fun `영문자가 포함되어 있으면 숫자로 시작하는 아이디도 생성할 수 있다`() {
            LoginId("123abc").value shouldBe "123abc"
        }

        @ParameterizedTest
        @ValueSource(strings = ["1234", "01012345678", "20261123"])
        fun `숫자로만 된 아이디는 생성할 수 없다`(value: String) {
            shouldThrow<BusinessException> { LoginId(value) }.errorCode shouldBe MemberErrorCode.INVALID_LOGIN_ID
        }

        @Test
        fun `4자 아이디는 생성할 수 있다`() {
            LoginId("abcd").value shouldBe "abcd"
        }

        @Test
        fun `20자 아이디는 생성할 수 있다`() {
            val value = "a".repeat(20)

            LoginId(value).value shouldBe value
        }

        @Test
        fun `3자 이하 아이디는 생성할 수 없다`() {
            shouldThrow<BusinessException> { LoginId("abc") }.errorCode shouldBe MemberErrorCode.INVALID_LOGIN_ID
        }

        @Test
        fun `21자 이상 아이디는 생성할 수 없다`() {
            shouldThrow<BusinessException> { LoginId("a".repeat(21)) }.errorCode shouldBe MemberErrorCode.INVALID_LOGIN_ID
        }

        @Test
        fun `빈 문자열로는 아이디를 생성할 수 없다`() {
            shouldThrow<BusinessException> { LoginId("") }.errorCode shouldBe MemberErrorCode.INVALID_LOGIN_ID
        }

        @ParameterizedTest
        @ValueSource(strings = ["Zoonza", "ZOONZA", "zoonzA"])
        fun `영문 대문자가 포함된 아이디는 소문자로 바뀌어 생성된다`(value: String) {
            LoginId(value).value shouldBe "zoonza"
        }

        @Test
        fun `대소문자만 다른 아이디는 동등하다`() {
            LoginId("ZoonZa") shouldBe LoginId("zoonza")
        }

        @ParameterizedTest
        @ValueSource(strings = ["준자zoonza", "zoon_za", "zoon-za", "zoon.za", "zoon za", "zoonza!"])
        fun `한글이나 특수문자 공백이 포함된 아이디는 생성할 수 없다`(value: String) {
            shouldThrow<BusinessException> { LoginId(value) }.errorCode shouldBe MemberErrorCode.INVALID_LOGIN_ID
        }

        @Test
        fun `값이 같은 아이디는 동등하다`() {
            LoginId("zoonza") shouldBe LoginId("zoonza")
        }
    }

    @Nested
    @DisplayName("parseOrNull")
    inner class ParseOrNull {
        @Test
        fun `형식에 맞는 값은 아이디로 변환된다`() {
            LoginId.parseOrNull("zoonza123") shouldBe LoginId("zoonza123")
        }

        @Test
        fun `대문자가 포함된 값은 소문자로 바뀌어 변환된다`() {
            LoginId.parseOrNull("ZoonZa")?.value shouldBe "zoonza"
        }

        @ParameterizedTest
        @ValueSource(strings = ["", "abc", "1234", "zoon_za", "준자zoonza", "abcdefghijklmnopqrstu"])
        fun `형식에 맞지 않는 값은 예외 없이 null을 반환한다`(value: String) {
            LoginId.parseOrNull(value).shouldBeNull()
        }
    }
}
