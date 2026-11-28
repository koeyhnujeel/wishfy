package com.zoonza.wishfy.auth

import org.springframework.modulith.ApplicationModule

@ApplicationModule(
    allowedDependencies = [
        "common::error",
        "member::api"
    ]
)
class ModuleMetadata {
}