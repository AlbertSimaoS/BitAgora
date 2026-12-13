package com.ifsp.plataforma;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.web.bind.annotation.RestController;

/** Regras de arquitetura do monólito após a extração do fórum. */
@AnalyzeClasses(packages = "com.ifsp.plataforma", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaExtraTest {

    @ArchTest
    static final ArchRule modulosNaoTemCiclos = slices()
            .matching("com.ifsp.plataforma.(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule controllersFicamEmInternalController = classes()
            .that().areAnnotatedWith(RestController.class)
            .should().resideInAPackage("..internal.controller..");

    @ArchTest
    static final ArchRule servicesNaoDependemDeControllers = noClasses()
            .that().resideInAPackage("..internal.service..")
            .should().dependOnClassesThat().resideInAPackage("..internal.controller..");

    @ArchTest
    static final ArchRule contratoPublicoDoForumSoTemInterfacesERecords = classes()
            .that().resideInAPackage("com.ifsp.plataforma.forum.api..")
            .should().beInterfaces().orShould().beRecords();

    @ArchTest
    static final ArchRule modulosConsumidoresNaoUsamJpa = noClasses()
            .that().resideInAnyPackage("com.ifsp.plataforma.gamificacao..", "com.ifsp.plataforma.notificacoes..",
                    "com.ifsp.plataforma.moderacao..", "com.ifsp.plataforma.suporte..", "com.ifsp.plataforma.algoritmos..")
            .should().dependOnClassesThat().resideInAPackage("jakarta.persistence..");
}
