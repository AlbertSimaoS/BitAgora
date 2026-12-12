package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;

import com.ifsp.plataforma.forum.api.ForumFacade;
import com.ifsp.plataforma.forum.internal.dto.ForumDtos.*;
import com.ifsp.plataforma.forum.internal.exception.ForumExceptions.RegraNegocioException;
import com.ifsp.plataforma.forum.internal.service.ForumServiceImpl;
import com.ifsp.plataforma.gamificacao.internal.service.GamificacaoService;
import com.ifsp.plataforma.notificacoes.internal.service.SeguimentoService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

/**
 * Valida o fluxo de extracao: Notificacao e Gamificacao chamando o Forum pela ForumFacade.
 */
@SpringBootTest
class FluxoForumIntegracaoTest {

    @Autowired ForumServiceImpl forum;
    @Autowired ForumFacade forumFacade;
    @Autowired SeguimentoService seguimento;
    @Autowired GamificacaoService gamificacao;

    @Test
    void fluxoCompleto() {
        TopicoResponse t = forum.criarTopico(new CriarTopicoRequest("Dijkstra", "Duvida", 1L, "grafos"));
        RespostaResponse r = forum.responder(t.id(), new CriarRespostaRequest(2L, "Use heap"));
        forum.votar(r.id(), new VotoRequest(1L, true));
        forum.aceitarResposta(t.id(), r.id(), 1L);

        // Notificacao -> Forum
        Map<String, Object> s = seguimento.seguir(3L, t.id());
        assertThat(s).containsKey("seguindo");
        assertThat(seguimento.feed(3L)).hasSize(1);
        assertThat((List<Object>) seguimento.notificarParticipantes(t.id(), null).get("destinatarios"))
                .containsExactly(1L, 2L);
        org.junit.jupiter.api.Assertions.assertThrows(ResponseStatusException.class,
                () -> seguimento.seguir(3L, 999L));

        // Gamificacao -> Forum: 1 resposta (2) + aceita (15) + 1 voto (1) = 18
        assertThat(gamificacao.calcularPontuacao(2L).get("pontos")).isEqualTo(18L);

        // regra: nao votar na propria resposta
        org.junit.jupiter.api.Assertions.assertThrows(RegraNegocioException.class,
                () -> forum.votar(r.id(), new VotoRequest(2L, true)));
        assertThat(forumFacade.buscarResumoTopico(t.id())).isPresent();
    }
}
