package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import com.ifsp.plataforma.notificacoes.internal.service.SeguimentoService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Testes unitarios do SeguimentoService (Notificacoes) com ForumFacade falso. */
class SeguimentoServiceTest {

    FakeForumFacade forum;
    SeguimentoService service;

    @BeforeEach
    void setUp() {
        forum = new FakeForumFacade()
                .comTopico(10L, "Dijkstra", 1L, "ABERTO", 2)
                .comTopico(11L, "Prim", 1L, "FECHADO", 0)
                .comParticipantes(10L, 1L, 2L, 3L);
        service = new SeguimentoService(forum);
    }

    @Test
    void seguirTopicoExistenteRetornaOResumo() {
        Map<String, Object> r = service.seguir(5L, 10L);

        assertThat(r.get("usuarioId")).isEqualTo(5L);
        assertThat(r.get("seguindo")).isEqualTo(new TopicoResumoDto(10L, "Dijkstra", 1L, "ABERTO", 2));
    }

    @Test
    void seguirTopicoInexistenteLanca404() {
        assertThatThrownBy(() -> service.seguir(5L, 999L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND))
                .hasMessageContaining("999");
    }

    @Test
    void seguirTopicoInexistenteNaoAlteraOFeed() {
        assertThatThrownBy(() -> service.seguir(5L, 999L)).isInstanceOf(ResponseStatusException.class);

        assertThat(service.feed(5L)).isEmpty();
    }

    @Test
    void feedListaTopicosSeguidos() {
        service.seguir(5L, 10L);
        service.seguir(5L, 11L);

        assertThat(service.feed(5L)).extracting(TopicoResumoDto::id).containsExactlyInAnyOrder(10L, 11L);
    }

    @Test
    void seguirDuasVezesNaoDuplicaNoFeed() {
        service.seguir(5L, 10L);
        service.seguir(5L, 10L);

        assertThat(service.feed(5L)).hasSize(1);
    }

    @Test
    void feedEhIndependentePorUsuario() {
        service.seguir(5L, 10L);
        service.seguir(6L, 11L);

        assertThat(service.feed(5L)).extracting(TopicoResumoDto::id).containsExactly(10L);
        assertThat(service.feed(6L)).extracting(TopicoResumoDto::id).containsExactly(11L);
    }

    @Test
    void feedDeUsuarioQueNaoSegueNadaEhVazio() {
        assertThat(service.feed(12345L)).isEmpty();
    }

    @Test
    void feedReflitaDadosAtualizadosDoForum() {
        service.seguir(5L, 10L);
        forum.comTopico(10L, "Dijkstra", 1L, "FECHADO", 7);

        TopicoResumoDto item = service.feed(5L).get(0);

        assertThat(item.status()).isEqualTo("FECHADO");
        assertThat(item.totalRespostas()).isEqualTo(7);
    }

    @Test
    void feedIgnoraTopicosQueDeixaramDeExistirNoForum() {
        service.seguir(5L, 10L);
        service.seguir(5L, 11L);
        forum.topicos.remove(10L);

        assertThat(service.feed(5L)).extracting(TopicoResumoDto::id).containsExactly(11L);
    }

    @Test
    void deixarDeSeguirRemoveDoFeed() {
        service.seguir(5L, 10L);
        service.seguir(5L, 11L);

        service.deixarDeSeguir(5L, 10L);

        assertThat(service.feed(5L)).extracting(TopicoResumoDto::id).containsExactly(11L);
    }

    @Test
    void deixarDeSeguirQuemNaoSegueNaoLancaErro() {
        assertThatCode(() -> service.deixarDeSeguir(404L, 10L)).doesNotThrowAnyException();
        assertThatCode(() -> {
            service.seguir(5L, 10L);
            service.deixarDeSeguir(5L, 11L);
        }).doesNotThrowAnyException();
    }

    @Test
    void notificarUsaMensagemPadraoQuandoNula() {
        Map<String, Object> r = service.notificarParticipantes(10L, null);

        assertThat(r.get("topico")).isEqualTo("Dijkstra");
        assertThat(r.get("mensagem")).isEqualTo("Novidade no topico");
        assertThat((List<Long>) r.get("destinatarios")).containsExactly(1L, 2L, 3L);
    }

    @Test
    void notificarUsaMensagemInformada() {
        assertThat(service.notificarParticipantes(10L, "Resposta nova!").get("mensagem"))
                .isEqualTo("Resposta nova!");
    }

    @Test
    void notificarTopicoInexistenteLanca404() {
        assertThatThrownBy(() -> service.notificarParticipantes(999L, null))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void notificarNaoDependeDeQuemSegueOTopico() {
        // hoje os destinatarios sao os participantes (autor + respondentes), nao os seguidores
        service.seguir(50L, 10L);

        assertThat((List<Long>) service.notificarParticipantes(10L, null).get("destinatarios"))
                .containsExactly(1L, 2L, 3L)
                .doesNotContain(50L);
    }
}
