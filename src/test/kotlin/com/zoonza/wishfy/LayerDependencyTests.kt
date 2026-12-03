package com.zoonza.wishfy

import com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage
import com.tngtech.archunit.core.domain.properties.CanBeAnnotated.Predicates.annotatedWith
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import com.tngtech.archunit.library.Architectures.layeredArchitecture
import org.junit.jupiter.api.Test
import org.springframework.stereotype.Service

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

    @Test
    fun `presentation은 응용 서비스 구현체가 아닌 in 포트에 의존한다`() {
        noClasses()
            .that().resideInAPackage("..internal.presentation..")
            .should().dependOnClassesThat(
                resideInAPackage("..internal.application..").and(annotatedWith(Service::class.java))
            )
            .because("컨트롤러는 application/port/in의 -UseCase 인터페이스로만 응용 서비스를 호출한다")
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
