package com.zoonza.wishfy

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.library.Architectures.layeredArchitecture
import org.junit.jupiter.api.Test

class LayerDependencyTests {

    private val classes = ClassFileImporter()
        .withImportOption(ImportOption.DoNotIncludeTests())
        .importPackages("com.zoonza.wishfy")

    @Test
    fun `모듈 내부 계층 의존 규칙을 지킨다`() {
        layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer(PRESENTATION).definedBy("..internal.presentation..")
            .layer(APPLICATION).definedBy("..internal.application..")
            .layer(DOMAIN).definedBy("..internal.domain..")
            .layer(INFRASTRUCTURE).definedBy("..internal.infrastructure..")
            .layer(CONFIG).definedBy("..internal.config..")
            .whereLayer(PRESENTATION).mayOnlyAccessLayers(APPLICATION)
            .whereLayer(INFRASTRUCTURE).mayOnlyAccessLayers(APPLICATION, DOMAIN)
            .whereLayer(APPLICATION).mayOnlyAccessLayers(DOMAIN)
            .whereLayer(DOMAIN).mayNotAccessAnyLayer()
            .whereLayer(CONFIG).mayNotBeAccessedByAnyLayer()
            .check(classes)
    }

    companion object {
        private const val PRESENTATION = "Presentation"
        private const val APPLICATION = "Application"
        private const val DOMAIN = "Domain"
        private const val INFRASTRUCTURE = "Infrastructure"
        private const val CONFIG = "Config"
    }
}
