package com.zoonza.wishfy.decoration

import org.springframework.modulith.ApplicationModule

@ApplicationModule(
    allowedDependencies = [
        "common::error",
    ]
)
class ModuleMetadata {
}
