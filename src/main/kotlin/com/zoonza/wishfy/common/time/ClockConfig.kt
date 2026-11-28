package com.zoonza.wishfy.common.time

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.ZoneId

@Configuration(proxyBeanMethods = false)
class ClockConfig {

    @Bean
    fun clock(): Clock = Clock.system(SERVICE_ZONE)

    companion object {
        private val SERVICE_ZONE: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
