package com.zoonza.wishfy

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Import

/**
 * 애플리케이션 전체를 띄우는 테스트용. 필요한 컨테이너만 쓰는 테스트는 각 설정을 직접 import한다.
 */
@TestConfiguration(proxyBeanMethods = false)
@Import(MySqlContainerConfiguration::class, RedisContainerConfiguration::class)
class TestcontainersConfiguration
