package com.zoonza.wishfy.config

import org.springframework.modulith.ApplicationModule

/**
 * 애플리케이션 전역 설정. 다른 모듈은 이 모듈에 의존하지 않는다.
 */
@ApplicationModule(
    allowedDependencies = [
        "common::error",
        "common::web"
    ]
)
class ModuleMetadata {
}
