package com.ifsp.plataforma;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Garante que os consumidores dependem do contrato, e não do cliente HTTP concreto. */
@AnalyzeClasses(packages = "com.ifsp.plataforma", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaTest {

    @ArchTest
    static final ArchRule consumidoresNaoAcessamClienteHttp = noClasses()
            .that().resideInAnyPackage("com.ifsp.plataforma.gamificacao..", "com.ifsp.plataforma.notificacoes..")
            .should().dependOnClassesThat().resideInAPackage("com.ifsp.plataforma.integracao.forum..");

    @ArchTest
    static final ArchRule contratoPublicoDoForumNaoDependeDaIntegracao = noClasses()
            .that().resideInAPackage("com.ifsp.plataforma.forum.api..")
            .should().dependOnClassesThat().resideInAPackage("com.ifsp.plataforma.integracao.forum..");

    @ArchTest
    static final ArchRule contratoPublicoDoForumSoTemInterfacesERecords = classes()
            .that().resideInAPackage("com.ifsp.plataforma.forum.api..")
            .should().beInterfaces().orShould().beRecords();
}
