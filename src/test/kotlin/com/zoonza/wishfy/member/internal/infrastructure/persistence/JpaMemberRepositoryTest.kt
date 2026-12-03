package com.zoonza.wishfy.member.internal.infrastructure.persistence

import com.zoonza.wishfy.MySqlContainerConfiguration
import com.zoonza.wishfy.TestClock
import com.zoonza.wishfy.TestClockConfiguration
import com.zoonza.wishfy.member.internal.domain.LoginId
import com.zoonza.wishfy.member.internal.domain.MemberRole
import com.zoonza.wishfy.member.internal.domain.Nickname
import com.zoonza.wishfy.member.internal.fixture.MemberFixture
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.modulith.test.ApplicationModuleTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@ApplicationModuleTest(extraIncludes = ["config"])
@Import(MySqlContainerConfiguration::class, TestClockConfiguration::class)
@ActiveProfiles("test")
@Transactional
class JpaMemberRepositoryTest {

    @Autowired
    private lateinit var memberRepository: JpaMemberRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    @Autowired
    private lateinit var clock: TestClock

    private val now = Instant.parse("2026-12-01T00:00:00Z")

    @BeforeEach
    fun setUp() {
        clock.setTo(now)
    }

    private fun saveAndClear(loginId: String = "zoonza", nickname: String = "준자") =
        memberRepository.save(MemberFixture.member(id = 0L, loginId = loginId, nickname = nickname)).also {
            entityManager.flush()
            entityManager.clear()
        }

    @Nested
    @DisplayName("저장과 조회")
    inner class SaveAndFind {
        @Test
        fun `저장하면 id가 발급되고 다시 조회했을 때 값이 그대로 복원된다`() {
            val saved = saveAndClear()

            saved.id shouldNotBe 0L
            val found = memberRepository.findById(saved.id).shouldNotBeNull()
            found.loginId shouldBe LoginId("zoonza")
            found.nickname shouldBe Nickname("준자")
            found.encodedPassword shouldBe "encoded:password1234"
            found.role shouldBe MemberRole.MEMBER
        }
    }

    @Nested
    @DisplayName("생성 시각, 수정 시각 (JPA Auditing)")
    inner class Auditing {
        @Test
        fun `저장하면 생성 시각과 수정 시각이 현재 시각으로 입력된다`() {
            val saved = saveAndClear()

            val found = memberRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now
        }

        @Test
        fun `수정하면 수정 시각만 갱신되고 생성 시각은 그대로다`() {
            val saved = saveAndClear()
            clock.advanceSeconds(60)

            memberRepository.findById(saved.id).shouldNotBeNull().changeNickname(Nickname("새닉네임"))
            entityManager.flush()
            entityManager.clear()

            val found = memberRepository.findById(saved.id).shouldNotBeNull()
            found.createdAt shouldBe now
            found.updatedAt shouldBe now.plusSeconds(60)
        }

        @Test
        fun `변경 사항이 없으면 수정 시각이 갱신되지 않는다`() {
            val saved = saveAndClear()
            clock.advanceSeconds(60)

            memberRepository.findById(saved.id).shouldNotBeNull()
            entityManager.flush()
            entityManager.clear()

            memberRepository.findById(saved.id).shouldNotBeNull().updatedAt shouldBe now
        }

        @Test
        fun `로그인 아이디로 회원을 조회한다`() {
            val saved = saveAndClear()

            memberRepository.findByLoginId(LoginId("zoonza"))?.id shouldBe saved.id
            memberRepository.findByLoginId(LoginId("unknown")).shouldBeNull()
        }

        @Test
        fun `로그인 아이디가 이미 있는지 확인한다`() {
            saveAndClear()

            memberRepository.existsByLoginId(LoginId("zoonza")) shouldBe true
            memberRepository.existsByLoginId(LoginId("unknown")) shouldBe false
        }

        @Test
        fun `닉네임이 이미 있는지 확인한다`() {
            saveAndClear()

            memberRepository.existsByNickname(Nickname("준자")) shouldBe true
            memberRepository.existsByNickname(Nickname("다른사람")) shouldBe false
        }

        @Test
        fun `닉네임 존재 여부는 대소문자를 구분하지 않는다`() {
            saveAndClear(nickname = "Zoonza")

            memberRepository.existsByNickname(Nickname("zoonza")) shouldBe true
        }

        @Test
        fun `변경한 닉네임이 저장된다`() {
            val saved = saveAndClear()
            val member = memberRepository.findById(saved.id).shouldNotBeNull()

            member.changeNickname(Nickname("새닉네임"))
            entityManager.flush()
            entityManager.clear()

            memberRepository.findById(saved.id).shouldNotBeNull().nickname shouldBe Nickname("새닉네임")
        }

        @Test
        fun `같은 로그인 아이디로는 두 번 저장할 수 없다`() {
            saveAndClear()

            shouldThrow<DataIntegrityViolationException> {
                memberRepository.save(MemberFixture.member(id = 0L, loginId = "zoonza", nickname = "다른사람"))
                entityManager.flush()
            }
        }

        @Test
        fun `같은 닉네임으로는 두 번 저장할 수 없다`() {
            saveAndClear()

            shouldThrow<DataIntegrityViolationException> {
                memberRepository.save(MemberFixture.member(id = 0L, loginId = "another", nickname = "준자"))
                entityManager.flush()
            }
        }

        @Test
        fun `대소문자만 다른 닉네임으로는 저장할 수 없다`() {
            saveAndClear(nickname = "Zoonza")

            shouldThrow<DataIntegrityViolationException> {
                memberRepository.save(MemberFixture.member(id = 0L, loginId = "another", nickname = "zoonza"))
                entityManager.flush()
            }
        }
    }
}
