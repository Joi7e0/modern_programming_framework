package ua.edu.catalog.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.core.port.CommentRepositoryPort;
import ua.edu.catalog.core.port.UserRepositoryPort;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * Архітектурні правила core / persistence / web.
 * Лаба 5: звичайні JUnit-тести (ClassFileImporter + check()), без окремого ArchUnit-рушія.
 */
class ArchitectureTest {

    private static final String CORE = "ua.edu.catalog.core..";
    private static final String PERSISTENCE = "ua.edu.catalog.persistence..";
    private static final String WEB = "ua.edu.catalog.web..";

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("ua.edu.catalog");
    }

    @Test
    void webDoesNotDependOnPersistence() {
        noClasses().that().resideInAPackage(WEB)
                .should().dependOnClassesThat().resideInAPackage(PERSISTENCE)
                .because("web працює з даними лише через порти і сервіси core")
                .check(classes);
    }

    @Test
    void coreDoesNotDependOnFrameworks() {
        noClasses().that().resideInAPackage(CORE)
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta.servlet..", "org.springframework..", "java.sql..", "javax.sql..", "org.h2..")
                .because("доменний шар не повинен знати про HTTP, Spring чи конкретну БД")
                .check(classes);
    }

    /** Лаба 10: аспекти (наскрізна логіка) - лише у web.aop; core про AOP не знає. */
    @Test
    void aspectsResideOnlyInWebAop() {
        classes().that().areAnnotatedWith(org.aspectj.lang.annotation.Aspect.class)
                .should().resideInAPackage("ua.edu.catalog.web.aop..")
                .check(classes);
        noClasses().that().resideInAPackage(CORE)
                .should().dependOnClassesThat().resideInAPackage("org.aspectj..")
                .check(classes);
    }

    @Test
    void controllersResideOnlyInWebController() {
        classes().that().haveSimpleNameEndingWith("Controller")
                .or().areAnnotatedWith(Controller.class)
                .or().areAnnotatedWith(RestController.class)
                .should().resideInAPackage("ua.edu.catalog.web.controller..")
                .check(classes);
    }

    @Test
    void repositoriesResideOnlyInPersistence() {
        classes().that().haveSimpleNameEndingWith("Repository")
                .or().implement(CatalogRepositoryPort.class)
                .or().implement(CommentRepositoryPort.class)
                .or().implement(UserRepositoryPort.class)
                .should().resideInAPackage(PERSISTENCE)
                .check(classes);
    }

    /** Лаба 8: JDBC-коду немає в жодному модулі - лише JPA/Hibernate і Spring Data. */
    @Test
    void noJdbcInAnyModule() {
        noClasses().that().resideInAnyPackage(CORE, PERSISTENCE, WEB)
                .should().dependOnClassesThat().resideInAnyPackage(
                        "java.sql..", "javax.sql..", "org.springframework.jdbc..", "org.h2..")
                .because("доступ до даних - лише через JPA/Hibernate (Spring Data)")
                .check(classes);
    }

    /** Лаба 8: сутності JPA не виходять за межі persistence - core і web працюють з моделями core. */
    @Test
    void jpaStaysInPersistence() {
        noClasses().that().resideInAnyPackage(CORE, WEB)
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta.persistence..", "org.springframework.data..", "org.hibernate..")
                .because("сутності і репозиторії Spring Data - деталь реалізації шару persistence")
                .check(classes);
    }

    /** Лаба 9: Spring Security - лише у web; core захищає методи стандартною анотацією RolesAllowed. */
    @Test
    void springSecurityStaysInWeb() {
        noClasses().that().resideInAnyPackage(CORE, PERSISTENCE)
                .should().dependOnClassesThat().resideInAPackage("org.springframework.security..")
                .because("автентифікація і авторизація - відповідальність шару web")
                .check(classes);
    }

    @Test
    void layersAreRespected() {
        layeredArchitecture().consideringOnlyDependenciesInLayers()
                .layer("Core").definedBy(CORE)
                .layer("Persistence").definedBy(PERSISTENCE)
                .layer("Web").definedBy(WEB)
                .whereLayer("Web").mayNotBeAccessedByAnyLayer()
                .whereLayer("Persistence").mayNotBeAccessedByAnyLayer()
                .whereLayer("Core").mayOnlyBeAccessedByLayers("Persistence", "Web")
                .check(classes);
    }

    @Test
    void coreClassesHavePublicConstructors() {
        constructors().that().areDeclaredInClassesThat().resideInAPackage(CORE)
                .and().areDeclaredInClassesThat().areNotEnums()
                .should().bePublic()
                .check(classes);
    }
}
