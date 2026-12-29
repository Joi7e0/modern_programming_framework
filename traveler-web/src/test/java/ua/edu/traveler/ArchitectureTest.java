package ua.edu.traveler;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

/** Межі шарів: представлення -> бізнес-логіка -> доступ до даних. */
class ArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("ua.edu.traveler");

    @Test
    void layersDependOnlyDownwards() {
        layeredArchitecture().consideringOnlyDependenciesInLayers()
                .layer("web").definedBy("ua.edu.traveler.web..")
                .layer("service").definedBy("ua.edu.traveler.service..")
                .layer("repository").definedBy("ua.edu.traveler.repository..")
                .layer("domain").definedBy("ua.edu.traveler.domain..")
                .whereLayer("web").mayNotBeAccessedByAnyLayer()
                .whereLayer("service").mayOnlyBeAccessedByLayers("web")
                .whereLayer("repository").mayOnlyBeAccessedByLayers("service", "web")
                .check(classes);
    }

    @Test
    void controllersDoNotUseRepositories() {
        noClasses().that().haveSimpleNameEndingWith("Controller")
                .should().dependOnClassesThat().resideInAPackage("ua.edu.traveler.repository..")
                .check(classes);
    }
}
