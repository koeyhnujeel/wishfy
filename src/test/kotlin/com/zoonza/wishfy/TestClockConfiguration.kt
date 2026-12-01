package com.zoonza.wishfy

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@TestConfiguration(proxyBeanMethods = false)
class TestClockConfiguration {

    @Bean
    @Primary
    fun testClock(): TestClock = TestClock(Instant.parse("2026-12-01T00:00:00Z"))
}

class TestClock(
    private var instant: Instant,
    private val zone: ZoneId = ZoneId.of("Asia/Seoul"),
) : Clock() {
    fun setTo(instant: Instant) {
        this.instant = instant
    }

    fun advanceSeconds(seconds: Long) {
        instant = instant.plusSeconds(seconds)
    }

    override fun instant(): Instant = instant

    override fun getZone(): ZoneId = zone

    override fun withZone(zone: ZoneId): Clock = TestClock(instant, zone)
}
