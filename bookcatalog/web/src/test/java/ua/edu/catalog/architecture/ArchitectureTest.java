package ua.edu.catalog.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.servlet.http.HttpServlet;
import ua.edu.catalog.core.port.CatalogRepositoryPort;
import ua.edu.catalog.core.port.CommentRepositoryPort;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * Архітектурні правила проєкту. Аналізуються класи всіх трьох модулів
 * (core і persistence потрапляють у classpath тестів web як залежності).
 * Лаба 3: версія на Javalin (пакет sumdu.edu.ua.web) теж належить до шару web.
 */
@AnalyzeClasses(packages = {"ua.edu.catalog", "sumdu.edu.ua"}, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String CORE = "ua.edu.catalog.core..";
    private static final String PERSISTENCE = "ua.edu.catalog.persistence..";
    private static final String WEB = "ua.edu.catalog.web..";
    private static final String JAVALIN_WEB = "sumdu.edu.ua.web..";

    @ArchTest
    static final ArchRule web_does_not_depend_on_persistence =
            noClasses().that().resideInAnyPackage(WEB, JAVALIN_WEB)
                    .should().dependOnClassesThat().resideInAPackage(PERSISTENCE)
                    .because("web працює з даними лише через порти core");

    @ArchTest
    static final ArchRule core_does_not_depend_on_servlet_or_jdbc =
            noClasses().that().resideInAPackage(CORE)
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "jakarta.servlet..", "javax.servlet..", "java.sql..", "javax.sql..", "org.h2..")
                    .because("доменний шар не повинен знати про HTTP чи конкретну БД");

    @ArchTest
    static final ArchRule controllers_reside_only_in_web =
            classes().that().haveSimpleNameEndingWith("Controller")
                    .or().areAssignableTo(HttpServlet.class)
                    .should().resideInAnyPackage(WEB, JAVALIN_WEB);

    @ArchTest
    static final ArchRule repositories_reside_only_in_persistence =
            classes().that().haveSimpleNameEndingWith("Repository")
                    .or().haveSimpleNameEndingWith("Dao")
                    .or().implement(CatalogRepositoryPort.class)
                    .or().implement(CommentRepositoryPort.class)
                    .should().resideInAPackage(PERSISTENCE);

    @ArchTest
    static final ArchRule layers_are_respected =
            layeredArchitecture().consideringOnlyDependenciesInLayers()
                    .layer("Core").definedBy(CORE)
                    .layer("Persistence").definedBy(PERSISTENCE)
                    .layer("Web").definedBy(WEB, JAVALIN_WEB)
                    .whereLayer("Web").mayNotBeAccessedByAnyLayer()
                    .whereLayer("Persistence").mayNotBeAccessedByAnyLayer()
                    .whereLayer("Core").mayOnlyBeAccessedByLayers("Persistence", "Web");

    /** Додаткове правило (контрольне питання 4): усі конструктори класів core — публічні. */
    @ArchTest
    static final ArchRule core_classes_have_public_constructors =
            constructors().that().areDeclaredInClassesThat().resideInAPackage(CORE)
                    .and().areDeclaredInClassesThat().areNotEnums()
                    .should().bePublic();
}
