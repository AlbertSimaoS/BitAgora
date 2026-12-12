package com.ifsp.plataforma;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/**
 * Testes de arquitetura (fronteiras entre Bounded Contexts).
 * O Forum so pode ser acessado por outros modulos via forum.api (ForumFacade + DTOs).
 */
@AnalyzeClasses(packages = "com.ifsp.plataforma", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaTest {

    /** Regra principal: nada fora do Forum pode importar forum.internal. */
    @ArchTest
    static final ArchRule ninguemForaDoForumAcessaForumInternal = noClasses()
            .that().resideOutsideOfPackage("com.ifsp.plataforma.forum..")
            .should().dependOnClassesThat().resideInAPackage("com.ifsp.plataforma.forum.internal..")
            .because("outros modulos devem usar apenas forum.api (ForumFacade), preparando a extracao para microsservico");

    /** A API publica do Forum nao pode vazar classes internas (entities, repositories...). */
    @ArchTest
    static final ArchRule forumApiNaoDependeDeInternal = noClasses()
            .that().resideInAPackage("com.ifsp.plataforma.forum.api..")
            .should().dependOnClassesThat().resideInAPackage("com.ifsp.plataforma.forum.internal..")
            .because("o contrato publico deve ser independente da implementacao");

    /** O Forum (core) nao depende de nenhum outro modulo de negocio. */
    @ArchTest
    static final ArchRule forumNaoDependeDeOutrosModulos = noClasses()
            .that().resideInAPackage("com.ifsp.plataforma.forum..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.ifsp.plataforma.notificacoes..", "com.ifsp.plataforma.gamificacao..",
                    "com.ifsp.plataforma.moderacao..", "com.ifsp.plataforma.identidade..",
                    "com.ifsp.plataforma.suporte..", "com.ifsp.plataforma.algoritmos..")
            .because("o Forum sera extraido e nao pode levar dependencias dos consumidores");

    /** Regra generica: nenhum modulo acessa o pacote internal de OUTRO modulo. */
    @ArchTest
    static final ArchRule nenhumModuloAcessaInternalDeOutro = noClasses()
            .should(acessarInternalDeOutroModulo())
            .because("cada Bounded Context so expoe seu pacote api");

    private static ArchCondition<JavaClass> acessarInternalDeOutroModulo() {
        return new ArchCondition<>("acessar o pacote internal de outro modulo") {
            @Override
            public void check(JavaClass origem, ConditionEvents events) {
                String moduloOrigem = modulo(origem.getPackageName());
                origem.getDirectDependenciesFromSelf().forEach(dep -> {
                    String pkg = dep.getTargetClass().getPackageName();
                    String moduloDestino = modulo(pkg);
                    if (moduloDestino != null && pkg.contains(".internal")
                            && !moduloDestino.equals(moduloOrigem)) {
                        events.add(SimpleConditionEvent.satisfied(dep, dep.getDescription()));
                    }
                });
            }
        };
    }

    private static String modulo(String pkg) {
        String base = "com.ifsp.plataforma.";
        if (!pkg.startsWith(base)) {
            return null;
        }
        String resto = pkg.substring(base.length());
        int i = resto.indexOf('.');
        return i < 0 ? resto : resto.substring(0, i);
    }
}
