package com.healthapp.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * ArchUnit tests to validate hexagonal architecture rules
 * These tests ensure that domain remains pure and dependencies flow correctly
 */
class HexagonalArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setUp() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.healthapp");
    }

    @Test
    @DisplayName("Domain layer should not depend on any framework")
    void domainShouldNotDependOnFrameworks() {
        // Exclude old JPA entities that are being phased out (domain.Food, domain.ExtractionJob)
        // Only check NEW hexagonal domain (domain.model, domain.service, domain.port)
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain.model..")
                .or().resideInAPackage("..domain.service..")
                .or().resideInAPackage("..domain.port..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "org.hibernate.."
                );

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Domain layer should not depend on Apache POI - Story 1.3 AC#9")
    void domainShouldNotDependOnApachePOI() {
        // Story 1.3: CIQUAL-ANSES Source Adapter
        // AC#9: Domain layer must remain pure - no Apache POI dependencies
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("org.apache.poi..")
                .because("Domain layer must remain pure - Apache POI is infrastructure concern (Story 1.3)");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Domain model should be pure POJOs")
    void domainModelShouldBePurePojos() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain.model..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "org.hibernate..",
                        "jakarta.validation.."
                );

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Domain services should not depend on adapters")
    void domainServicesShouldNotDependOnAdapters() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain.service..")
                .should().dependOnClassesThat()
                .resideInAPackage("..adapter..");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Domain services should only depend on ports")
    void domainServicesShouldOnlyDependOnPorts() {
        ArchRule rule = classes()
                .that().resideInAPackage("..domain.service..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "..domain.model..",
                        "..domain.port..",
                        "..domain.service..",
                        "java.."
                );

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Adapters should depend on ports, not on each other")
    void adaptersShouldDependOnPorts() {
        ArchRule rule = classes()
                .that().resideInAPackage("..adapter.outbound.persistence..")
                .and().haveSimpleNameEndingWith("Adapter")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "..domain.port..",
                        "..domain.model..",
                        "..adapter.outbound.persistence.entity..",
                        "..adapter.outbound.persistence.mapper..",
                        "org.springframework..",
                        "java.."
                );

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Entities should only exist in adapter layer")
    void entitiesShouldOnlyExistInAdapterLayer() {
        ArchRule rule = classes()
                .that().haveSimpleNameEndingWith("Entity")
                .should().resideInAPackage("..adapter.outbound.persistence.entity..");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Mappers should only exist in adapter layer")
    void mappersShouldOnlyExistInAdapterLayer() {
        ArchRule rule = classes()
                .that().haveSimpleNameEndingWith("Mapper")
                .should().resideInAPackage("..adapter..")
                .because("Mappers convert between different representations and belong in adapter layers");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Ports should be interfaces")
    void portsShouldBeInterfaces() {
        ArchRule rule = classes()
                .that().resideInAPackage("..domain.port..")
                .and().areNotMemberClasses()  // Allow nested classes (like records)
                .should().beInterfaces()
                .because("Port interfaces define contracts, but may contain nested value objects like records");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Layered architecture should be respected")
    void layeredArchitectureShouldBeRespected() {
        // Focus on NEW hexagonal packages only (exclude old domain.Food, domain.ExtractionJob)
        layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .layer("DomainModel").definedBy("..domain.model..")
                .layer("DomainService").definedBy("..domain.service..")
                .layer("DomainPort").definedBy("..domain.port..")
                .layer("Adapters").definedBy("..adapter..")
                .layer("Config").definedBy("..config..")

                .whereLayer("DomainModel").mayNotAccessAnyLayer()
                .whereLayer("DomainService").mayOnlyAccessLayers("DomainModel", "DomainPort")
                .whereLayer("DomainPort").mayOnlyAccessLayers("DomainModel")  // Ports use domain types
                .whereLayer("Adapters").mayOnlyAccessLayers("DomainModel", "DomainPort", "DomainService")  // Allow adapters to configure domain services
                .whereLayer("Config").mayOnlyAccessLayers("DomainModel", "DomainService", "DomainPort", "Adapters")

                .check(importedClasses);
    }

    @Test
    @DisplayName("Use cases should be in inbound ports package")
    void useCasesShouldBeInInboundPorts() {
        ArchRule rule = classes()
                .that().haveSimpleNameEndingWith("UseCase")
                .should().resideInAPackage("..domain.port.inbound..");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Repositories (domain ports) should be in outbound ports package")
    void repositoriesShouldBeInOutboundPorts() {
        ArchRule rule = classes()
                .that().resideInAPackage("..domain.port.outbound..")
                .and().haveSimpleNameEndingWith("Repository")
                .should().beInterfaces();

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Spring Data repositories should not be in domain")
    void springDataRepositoriesShouldNotBeInDomain() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("org.springframework.data..");

        rule.check(importedClasses);
    }
}
