package com.zoonza.wishfy.member.internal.infrastructure.persistence

import com.zoonza.wishfy.TestcontainersConfiguration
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
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Import
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.modulith.test.ApplicationModuleTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional

@ApplicationModuleTest
@Import(TestcontainersConfiguration::class, JpaMemberRepository::class)
@ActiveProfiles("test")
@Transactional
class JpaMemberRepositoryTest {

    @Autowired
    private lateinit var memberRepository: JpaMemberRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    private fun saveAndClear(loginId: String = "zoonza", nickname: String = "준자") =
        memberRepository.save(MemberFixture.member(id = 0L, loginId = loginId, nickname = nickname)).also {
            entityManager.flush()
            entityManager.clear()
        }

    @Test
    fun `저장하면 id가 발급되고 다시 조회했을 때 값이 그대로 복원된다`() {
        val saved = saveAndClear()

        saved.id shouldNotBe 0L
        val found = memberRepository.findById(saved.id).shouldNotBeNull()
        found.loginId shouldBe LoginId("zoonza")
        found.nickname shouldBe Nickname("준자")
        found.encodedPassword shouldBe "encoded:password1234"
        found.role shouldBe MemberRole.MEMBER
        found.createdAt shouldBe saved.createdAt
        found.updatedAt shouldBe saved.updatedAt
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
    fun `변경한 닉네임이 저장된다`() {
        val saved = saveAndClear()
        val member = memberRepository.findById(saved.id)!!

        member.changeNickname(Nickname("새닉네임"))
        entityManager.flush()
        entityManager.clear()

        memberRepository.findById(saved.id)!!.nickname shouldBe Nickname("새닉네임")
    }

    @Test
    fun `같은 로그인 아이디로는 두 번 저장할 수 없다`() {
        saveAndClear()

        shouldThrow<DataIntegrityViolationException> {
            memberRepository.save(MemberFixture.member(id = 0L, loginId = "zoonza", nickname = "다른사람"))
            entityManager.flush()
        }
    }
}
