package com.zoonza.wishfy.village

import org.springframework.modulith.ApplicationModule

@ApplicationModule(
    allowedDependencies = [
        "common::error",
        "common::web"
    ]
)
class ModuleMetadata {
}