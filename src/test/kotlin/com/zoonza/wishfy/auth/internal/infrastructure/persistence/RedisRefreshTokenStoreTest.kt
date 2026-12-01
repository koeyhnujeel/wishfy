package com.zoonza.wishfy.auth.internal.infrastructure.persistence

import com.zoonza.wishfy.auth.internal.config.TokenProperties
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain
import org.junit.jupiter.api.*
import org.springframework.data.redis.connection.RedisStandaloneConfiguration
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.springframework.data.redis.core.StringRedisTemplate
import org.testcontainers.containers.GenericContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName
import java.time.Duration
import java.util.concurrent.TimeUnit

@Testcontainers
class RedisRefreshTokenStoreTest {

    private lateinit var refreshTokenStore: RedisRefreshTokenStore

    private val ttl = Duration.ofDays(14)

    @BeforeEach
    fun setUp() {
        redisTemplate.connectionFactory!!.connection.use { it.serverCommands().flushAll() }
        refreshTokenStore = RedisRefreshTokenStore(
            redisTemplate,
            TokenProperties(secretKey = "unused", accessTokenTtl = Duration.ofMinutes(30), refreshTokenTtl = ttl),
        )
    }

    private fun keys(): Set<String> = redisTemplate.keys("auth:refresh:*")

    @Nested
    @DisplayName("발급")
    inner class Issue {
        @Test
        fun `발급한 토큰은 매번 다르다`() {
            val first = refreshTokenStore.issue(1L)
            val second = refreshTokenStore.issue(1L)

            first shouldNotBe second
        }

        @Test
        fun `토큰 원문은 Redis에 저장되지 않는다`() {
            val refreshToken = refreshTokenStore.issue(1L)

            keys() shouldHaveSize 2
            keys().forEach { it shouldNotContain refreshToken }
            redisTemplate.opsForSet().members("auth:refresh:member:1").orEmpty().forEach { it shouldNotContain refreshToken }
        }

        @Test
        fun `토큰과 회원별 인덱스에 유효기간이 걸린다`() {
            refreshTokenStore.issue(1L)

            keys() shouldHaveSize 2
            keys().forEach { key ->
                redisTemplate.getExpire(key, TimeUnit.SECONDS) shouldBeInRange (ttl.seconds - 5)..ttl.seconds
            }
        }
    }

    @Nested
    @DisplayName("사용")
    inner class Consume {
        @Test
        fun `토큰을 사용하면 회원 id를 돌려준다`() {
            val refreshToken = refreshTokenStore.issue(1L)

            refreshTokenStore.consume(refreshToken) shouldBe 1L
        }

        @Test
        fun `한 번 사용한 토큰은 다시 사용할 수 없다`() {
            val refreshToken = refreshTokenStore.issue(1L)
            refreshTokenStore.consume(refreshToken)

            refreshTokenStore.consume(refreshToken).shouldBeNull()
        }

        @Test
        fun `토큰을 사용하면 회원별 인덱스에서도 빠진다`() {
            val refreshToken = refreshTokenStore.issue(1L)

            refreshTokenStore.consume(refreshToken)

            redisTemplate.opsForSet().members("auth:refresh:member:1").orEmpty().shouldBeEmpty()
        }

        @Test
        fun `발급하지 않은 토큰은 사용할 수 없다`() {
            refreshTokenStore.consume("unknown-token").shouldBeNull()
        }
    }

    @Nested
    @DisplayName("폐기")
    inner class Revoke {
        @Test
        fun `폐기한 토큰은 사용할 수 없다`() {
            val refreshToken = refreshTokenStore.issue(1L)

            refreshTokenStore.revoke(refreshToken)

            refreshTokenStore.consume(refreshToken).shouldBeNull()
        }

        @Test
        fun `없는 토큰을 폐기해도 예외가 나지 않는다`() {
            refreshTokenStore.revoke("unknown-token")
        }

        @Test
        fun `회원의 토큰을 모두 폐기하면 그 회원의 토큰은 하나도 사용할 수 없다`() {
            val first = refreshTokenStore.issue(1L)
            val second = refreshTokenStore.issue(1L)

            refreshTokenStore.revokeAll(1L)

            refreshTokenStore.consume(first).shouldBeNull()
            refreshTokenStore.consume(second).shouldBeNull()
            keys().shouldBeEmpty()
        }

        @Test
        fun `회원의 토큰을 모두 폐기해도 다른 회원의 토큰은 그대로다`() {
            refreshTokenStore.issue(1L)
            val otherMemberToken = refreshTokenStore.issue(2L)

            refreshTokenStore.revokeAll(1L)

            refreshTokenStore.consume(otherMemberToken) shouldBe 2L
        }

        @Test
        fun `토큰이 없는 회원의 토큰을 모두 폐기해도 예외가 나지 않는다`() {
            refreshTokenStore.revokeAll(999L)

            keys().shouldBeEmpty()
        }
    }

    companion object {
        @Container
        @JvmStatic
        private val redis = GenericContainer<Nothing>(DockerImageName.parse("redis:8.10.2-trixie")).apply {
            withExposedPorts(6379)
        }

        private lateinit var connectionFactory: LettuceConnectionFactory
        private lateinit var redisTemplate: StringRedisTemplate

        @BeforeAll
        @JvmStatic
        fun startRedisClient() {
            connectionFactory = LettuceConnectionFactory(
                RedisStandaloneConfiguration(redis.host, redis.getMappedPort(6379))
            ).apply { afterPropertiesSet(); start() }
            redisTemplate = StringRedisTemplate(connectionFactory)
        }

        @AfterAll
        @JvmStatic
        fun stopRedisClient() {
            connectionFactory.destroy()
        }
    }
}
