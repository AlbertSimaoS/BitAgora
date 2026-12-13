package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ifsp.plataforma.forum.internal.dto.ForumDtos.*;
import com.ifsp.plataforma.forum.internal.exception.ForumExceptions.RegraNegocioException;
import com.ifsp.plataforma.forum.internal.service.ForumServiceImpl;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Comportamentos que HOJE nao sao bloqueados pelo Forum (lacunas de regra de negocio).
 *
 * - Os testes "caracterizacao_*" fixam o comportamento ATUAL (passam hoje). Se alguem corrigir a
 *   lacuna, eles quebram de proposito, avisando que a regra mudou.
 * - Os testes "@Disabled" descrevem o comportamento DESEJADO. Para usa-los, corrija o codigo,
 *   remova o @Disabled e apague a caracterizacao correspondente.
 */
@SpringBootTest
@Transactional
class ForumRegrasPendentesTest {

    @Autowired ForumServiceImpl forum;

    private RespostaResponse novaResposta(long autorTopico, long autorResposta) {
        TopicoResponse t = forum.criarTopico(new CriarTopicoRequest("T", "C", autorTopico, null));
        return forum.responder(t.id(), new CriarRespostaRequest(autorResposta, "R"));
    }

    // ------------------------------------------------ voto repetido do mesmo usuario

    @Test
    void caracterizacao_mesmoUsuarioPodeVotarVariasVezesNaMesmaResposta() {
        RespostaResponse r = novaResposta(1L, 2L);

        forum.votar(r.id(), new VotoRequest(3L, true));
        forum.votar(r.id(), new VotoRequest(3L, true));
        RespostaResponse apos = forum.votar(r.id(), new VotoRequest(3L, true));

        assertThat(apos.votos()).isEqualTo(3); // hoje: 3 votos do mesmo usuario contam 3x
    }

    @Test
    @Disabled("Lacuna conhecida: entidade Voto/VotoRepository nao sao usados por ForumServiceImpl.votar")
    void desejado_usuarioNaoPodeVotarDuasVezesNaMesmaResposta() {
        RespostaResponse r = novaResposta(1L, 2L);
        forum.votar(r.id(), new VotoRequest(3L, true));

        assertThatThrownBy(() -> forum.votar(r.id(), new VotoRequest(3L, true)))
                .isInstanceOf(RegraNegocioException.class);
    }

    // ------------------------------------------- votar / aceitar em topico fechado

    @Test
    void caracterizacao_votarEmRespostaDeTopicoFechadoEhPermitido() {
        TopicoResponse t = forum.criarTopico(new CriarTopicoRequest("T", "C", 1L, null));
        RespostaResponse r = forum.responder(t.id(), new CriarRespostaRequest(2L, "R"));
        forum.fecharTopico(t.id(), 1L);

        assertThat(forum.votar(r.id(), new VotoRequest(3L, true)).votos()).isEqualTo(1);
    }

    @Test
    void caracterizacao_aceitarRespostaEmTopicoFechadoEhPermitido() {
        TopicoResponse t = forum.criarTopico(new CriarTopicoRequest("T", "C", 1L, null));
        RespostaResponse r = forum.responder(t.id(), new CriarRespostaRequest(2L, "R"));
        forum.fecharTopico(t.id(), 1L);

        assertThat(forum.aceitarResposta(t.id(), r.id(), 1L).aceita()).isTrue();
    }

    @Test
    @Disabled("Lacuna conhecida: votar nao verifica se o topico esta fechado")
    void desejado_naoPodeVotarEmTopicoFechado() {
        TopicoResponse t = forum.criarTopico(new CriarTopicoRequest("T", "C", 1L, null));
        RespostaResponse r = forum.responder(t.id(), new CriarRespostaRequest(2L, "R"));
        forum.fecharTopico(t.id(), 1L);

        assertThatThrownBy(() -> forum.votar(r.id(), new VotoRequest(3L, true)))
                .isInstanceOf(RegraNegocioException.class);
    }
}
