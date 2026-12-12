package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Valida os consumidores de Fórum através da fachada pública e as regras de serviço. */
@SpringBootTest
@Transactional
class FluxoForumIntegracaoTest {

    @Autowired ForumServiceImpl forum;
    @Autowired ForumFacade forumFacade;
    @Autowired SeguimentoService seguimento;
    @Autowired GamificacaoService gamificacao;

    @Test
    void fluxoCompleto() {
        TopicoResponse t = forum.criarTopico(new CriarTopicoRequest("Dijkstra", "Duvida", "grafos"), 1L);
        RespostaResponse r = forum.responder(t.id(), new CriarRespostaRequest("Use heap"), 2L);
        forum.votar(r.id(), 3L, new VotoRequest(true));
        forum.votar(r.id(), 3L, new VotoRequest(true));
        forum.aceitarResposta(t.id(), r.id(), 1L);

        Map<String, Object> s = seguimento.seguir(4L, t.id());
        assertThat(s).containsKey("seguindo");
        assertThat(seguimento.feed(4L)).hasSize(1);
        assertThat((List<Object>) seguimento.notificarParticipantes(t.id(), null).get("destinatarios"))
                .containsExactly(1L, 2L);
        assertThrows(ResponseStatusException.class, () -> seguimento.seguir(4L, 999L));

        // 1 resposta (2) + resposta aceita (15) + um voto recebido (1) = 18.
        assertThat(gamificacao.calcularPontuacao(2L).get("pontos")).isEqualTo(18L);
        assertThat(r.id()).isNotNull();

        assertThrows(RegraNegocioException.class, () -> forum.votar(r.id(), 2L, new VotoRequest(true)));
        forum.votar(r.id(), 3L, new VotoRequest(false));
        assertThat(forum.buscarTopico(t.id()).totalRespostas()).isEqualTo(1L);
        assertThat(gamificacao.calcularPontuacao(2L).get("pontos")).isEqualTo(16L);
        assertThat(forumFacade.buscarResumoTopico(t.id())).isPresent();

        seguimento.deixarDeSeguir(5L, t.id());
        seguimento.deixarDeSeguir(5L, t.id());
        seguimento.deixarDeSeguir(4L, t.id());
        assertThat(seguimento.feed(4L)).isEmpty();
    }
}
