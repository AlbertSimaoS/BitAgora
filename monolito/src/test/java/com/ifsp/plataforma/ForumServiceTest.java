package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ifsp.plataforma.forum.internal.dto.ForumDtos.*;
import com.ifsp.plataforma.forum.internal.exception.ForumExceptions.*;
import com.ifsp.plataforma.forum.internal.service.ForumServiceImpl;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Regras de negocio do ForumServiceImpl contra o H2 real.
 * @Transactional na classe: cada teste faz rollback e nao contamina os outros.
 */
@SpringBootTest
@Transactional
class ForumServiceTest {

    @Autowired ForumServiceImpl forum;

    private TopicoResponse topico(long autorId) {
        return forum.criarTopico(new CriarTopicoRequest("Titulo", "Conteudo", autorId, "cat-teste"));
    }

    private RespostaResponse resposta(long topicoId, long autorId) {
        return forum.responder(topicoId, new CriarRespostaRequest(autorId, "Resposta de " + autorId));
    }

    // ---------------------------------------------------------------- topicos

    @Test
    void criarTopicoAplicaTrimNoTituloEIniciaAberto() {
        TopicoResponse t = forum.criarTopico(new CriarTopicoRequest("  Dijkstra  ", "Duvida", 1L, "grafos"));

        assertThat(t.id()).isNotNull();
        assertThat(t.titulo()).isEqualTo("Dijkstra");
        assertThat(t.status()).isEqualTo("ABERTO");
        assertThat(t.totalRespostas()).isZero();
        assertThat(t.autorId()).isEqualTo(1L);
        assertThat(t.criadoEm()).isNotNull();
        assertThat(t.atualizadoEm()).isNull();
    }

    @Test
    void criarTopicoSemCategoriaEhPermitido() {
        TopicoResponse t = forum.criarTopico(new CriarTopicoRequest("T", "C", 1L, null));

        assertThat(t.categoria()).isNull();
    }

    @Test
    void buscarTopicoInexistenteLancaNaoEncontrado() {
        assertThatThrownBy(() -> forum.buscarTopico(987_654L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("987654");
    }

    @Test
    void buscarTopicoRetornaTotalDeRespostas() {
        TopicoResponse t = topico(1L);
        resposta(t.id(), 2L);
        resposta(t.id(), 3L);

        assertThat(forum.buscarTopico(t.id()).totalRespostas()).isEqualTo(2);
    }

    @Test
    void listarTopicosFiltraPorCategoriaIgnorandoCaixa() {
        TopicoResponse a = forum.criarTopico(new CriarTopicoRequest("A", "C", 1L, "Filtro-Unico"));
        TopicoResponse b = forum.criarTopico(new CriarTopicoRequest("B", "C", 1L, "filtro-unico"));
        TopicoResponse outro = forum.criarTopico(new CriarTopicoRequest("C", "C", 1L, "outra"));

        List<TopicoResponse> filtrados = forum.listarTopicos("FILTRO-UNICO");

        assertThat(filtrados).extracting(TopicoResponse::id)
                .containsExactlyInAnyOrder(a.id(), b.id())
                .doesNotContain(outro.id());
    }

    @Test
    void listarTopicosSemFiltroOuComCategoriaEmBrancoRetornaTodos() {
        TopicoResponse a = topico(1L);
        TopicoResponse b = topico(2L);

        assertThat(forum.listarTopicos(null)).extracting(TopicoResponse::id).contains(a.id(), b.id());
        assertThat(forum.listarTopicos("   ")).extracting(TopicoResponse::id).contains(a.id(), b.id());
    }

    @Test
    void listarTopicosComCategoriaSemResultadoRetornaListaVazia() {
        topico(1L);

        assertThat(forum.listarTopicos("categoria-que-nao-existe")).isEmpty();
    }

    @Test
    void atualizarTopicoPeloAutorAlteraCamposEMarcaAtualizadoEm() {
        TopicoResponse t = topico(1L);

        TopicoResponse atualizado = forum.atualizarTopico(t.id(),
                new AtualizarTopicoRequest("  Novo titulo ", "Novo conteudo", 1L, "nova"));

        assertThat(atualizado.titulo()).isEqualTo("Novo titulo");
        assertThat(atualizado.conteudo()).isEqualTo("Novo conteudo");
        assertThat(atualizado.categoria()).isEqualTo("nova");
        assertThat(atualizado.atualizadoEm()).isNotNull();
    }

    @Test
    void atualizarTopicoPorNaoAutorLancaAcessoNegado() {
        TopicoResponse t = topico(1L);

        assertThatThrownBy(() -> forum.atualizarTopico(t.id(),
                new AtualizarTopicoRequest("X", "Y", 2L, null)))
                .isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    void atualizarTopicoFechadoLancaRegraDeNegocio() {
        TopicoResponse t = topico(1L);
        forum.fecharTopico(t.id(), 1L);

        assertThatThrownBy(() -> forum.atualizarTopico(t.id(),
                new AtualizarTopicoRequest("X", "Y", 1L, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("fechado");
    }

    @Test
    void atualizarTopicoInexistenteLancaNaoEncontrado() {
        assertThatThrownBy(() -> forum.atualizarTopico(987_654L,
                new AtualizarTopicoRequest("X", "Y", 1L, null)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void excluirTopicoRemoveTopicoEAsRespostas() {
        TopicoResponse t = topico(1L);
        resposta(t.id(), 2L);
        resposta(t.id(), 3L);

        forum.excluirTopico(t.id(), 1L);

        assertThatThrownBy(() -> forum.buscarTopico(t.id())).isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(forum.buscarResumoTopico(t.id())).isEmpty();
    }

    @Test
    void excluirTopicoPorNaoAutorLancaAcessoNegadoENaoRemove() {
        TopicoResponse t = topico(1L);

        assertThatThrownBy(() -> forum.excluirTopico(t.id(), 2L)).isInstanceOf(AcessoNegadoException.class);
        assertThatThrownBy(() -> forum.excluirTopico(t.id(), null)).isInstanceOf(AcessoNegadoException.class);

        assertThat(forum.buscarTopico(t.id())).isNotNull();
    }

    @Test
    void fecharTopicoPeloAutor() {
        TopicoResponse t = topico(1L);

        TopicoResponse fechado = forum.fecharTopico(t.id(), 1L);

        assertThat(fechado.status()).isEqualTo("FECHADO");
        assertThat(fechado.atualizadoEm()).isNotNull();
    }

    @Test
    void fecharTopicoDuasVezesLancaRegraDeNegocio() {
        TopicoResponse t = topico(1L);
        forum.fecharTopico(t.id(), 1L);

        assertThatThrownBy(() -> forum.fecharTopico(t.id(), 1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("ja esta fechado");
    }

    @Test
    void fecharTopicoPorNaoAutorLancaAcessoNegado() {
        TopicoResponse t = topico(1L);

        assertThatThrownBy(() -> forum.fecharTopico(t.id(), 2L)).isInstanceOf(AcessoNegadoException.class);
    }

    // -------------------------------------------------------------- respostas

    @Test
    void responderCriaRespostaNaoAceitaSemVotos() {
        TopicoResponse t = topico(1L);

        RespostaResponse r = forum.responder(t.id(), new CriarRespostaRequest(2L, "Use heap"));

        assertThat(r.id()).isNotNull();
        assertThat(r.topicoId()).isEqualTo(t.id());
        assertThat(r.autorId()).isEqualTo(2L);
        assertThat(r.conteudo()).isEqualTo("Use heap");
        assertThat(r.aceita()).isFalse();
        assertThat(r.votos()).isZero();
    }

    @Test
    void responderTopicoFechadoLancaRegraDeNegocio() {
        TopicoResponse t = topico(1L);
        forum.fecharTopico(t.id(), 1L);

        assertThatThrownBy(() -> resposta(t.id(), 2L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("fechado");
    }

    @Test
    void responderTopicoInexistenteLancaNaoEncontrado() {
        assertThatThrownBy(() -> resposta(987_654L, 2L)).isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void autorDoTopicoPodeResponderOProprioTopico() {
        TopicoResponse t = topico(1L);

        assertThat(resposta(t.id(), 1L).autorId()).isEqualTo(1L);
    }

    @Test
    void listarRespostasRetornaSomenteDoTopico() {
        TopicoResponse t1 = topico(1L);
        TopicoResponse t2 = topico(1L);
        RespostaResponse r1 = resposta(t1.id(), 2L);
        RespostaResponse r2 = resposta(t1.id(), 3L);
        resposta(t2.id(), 4L);

        assertThat(forum.listarRespostas(t1.id())).extracting(RespostaResponse::id)
                .containsExactlyInAnyOrder(r1.id(), r2.id());
    }

    @Test
    void listarRespostasDeTopicoInexistenteLancaNaoEncontrado() {
        assertThatThrownBy(() -> forum.listarRespostas(987_654L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void listarRespostasDeTopicoSemRespostasRetornaVazio() {
        TopicoResponse t = topico(1L);

        assertThat(forum.listarRespostas(t.id())).isEmpty();
    }

    // ------------------------------------------------------- aceitar resposta

    @Test
    void aceitarRespostaMarcaComoAceita() {
        TopicoResponse t = topico(1L);
        RespostaResponse r = resposta(t.id(), 2L);

        assertThat(forum.aceitarResposta(t.id(), r.id(), 1L).aceita()).isTrue();
    }

    @Test
    void aceitarOutraRespostaDesmarcaAAnterior() {
        TopicoResponse t = topico(1L);
        RespostaResponse r1 = resposta(t.id(), 2L);
        RespostaResponse r2 = resposta(t.id(), 3L);

        forum.aceitarResposta(t.id(), r1.id(), 1L);
        forum.aceitarResposta(t.id(), r2.id(), 1L);

        List<RespostaResponse> todas = forum.listarRespostas(t.id());
        assertThat(todas).filteredOn(RespostaResponse::aceita).extracting(RespostaResponse::id)
                .containsExactly(r2.id());
    }

    @Test
    void aceitarMesmaRespostaDuasVezesContinuaAceita() {
        TopicoResponse t = topico(1L);
        RespostaResponse r = resposta(t.id(), 2L);

        forum.aceitarResposta(t.id(), r.id(), 1L);
        RespostaResponse segunda = forum.aceitarResposta(t.id(), r.id(), 1L);

        assertThat(segunda.aceita()).isTrue();
    }

    @Test
    void aceitarRespostaPorNaoAutorDoTopicoLancaAcessoNegado() {
        TopicoResponse t = topico(1L);
        RespostaResponse r = resposta(t.id(), 2L);

        // nem o autor da resposta pode aceitar a propria resposta
        assertThatThrownBy(() -> forum.aceitarResposta(t.id(), r.id(), 2L))
                .isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    void aceitarRespostaDeOutroTopicoLancaRegraDeNegocio() {
        TopicoResponse t1 = topico(1L);
        TopicoResponse t2 = topico(1L);
        RespostaResponse deT2 = resposta(t2.id(), 2L);

        assertThatThrownBy(() -> forum.aceitarResposta(t1.id(), deT2.id(), 1L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("nao pertence");
    }

    @Test
    void aceitarRespostaInexistenteLancaNaoEncontrado() {
        TopicoResponse t = topico(1L);

        assertThatThrownBy(() -> forum.aceitarResposta(t.id(), 987_654L, 1L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    // ------------------------------------------------------------------ votos

    @Test
    void votoPositivoIncrementaENegativoDecrementa() {
        TopicoResponse t = topico(1L);
        RespostaResponse r = resposta(t.id(), 2L);

        assertThat(forum.votar(r.id(), new VotoRequest(3L, true)).votos()).isEqualTo(1);
        assertThat(forum.votar(r.id(), new VotoRequest(4L, true)).votos()).isEqualTo(2);
        assertThat(forum.votar(r.id(), new VotoRequest(5L, false)).votos()).isEqualTo(1);
    }

    @Test
    void votoNegativoPodeDeixarOPlacarNegativo() {
        TopicoResponse t = topico(1L);
        RespostaResponse r = resposta(t.id(), 2L);

        assertThat(forum.votar(r.id(), new VotoRequest(3L, false)).votos()).isEqualTo(-1);
    }

    @Test
    void votarNaPropriaRespostaLancaRegraDeNegocio() {
        TopicoResponse t = topico(1L);
        RespostaResponse r = resposta(t.id(), 2L);

        assertThatThrownBy(() -> forum.votar(r.id(), new VotoRequest(2L, true)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("propria resposta");
    }

    @Test
    void votarEmRespostaInexistenteLancaNaoEncontrado() {
        assertThatThrownBy(() -> forum.votar(987_654L, new VotoRequest(1L, true)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void autorDoTopicoPodeVotarEmRespostaDeOutro() {
        TopicoResponse t = topico(1L);
        RespostaResponse r = resposta(t.id(), 2L);

        assertThat(forum.votar(r.id(), new VotoRequest(1L, true)).votos()).isEqualTo(1);
    }

    // ------------------------------------------------ ForumFacade (contrato api)

    @Test
    void facadeResumoDeTopicoExistente() {
        TopicoResponse t = topico(1L);
        resposta(t.id(), 2L);

        var resumo = forum.buscarResumoTopico(t.id());

        assertThat(resumo).isPresent();
        assertThat(resumo.get().id()).isEqualTo(t.id());
        assertThat(resumo.get().titulo()).isEqualTo("Titulo");
        assertThat(resumo.get().autorId()).isEqualTo(1L);
        assertThat(resumo.get().status()).isEqualTo("ABERTO");
        assertThat(resumo.get().totalRespostas()).isEqualTo(1);
    }

    @Test
    void facadeResumoReflitaStatusFechado() {
        TopicoResponse t = topico(1L);
        forum.fecharTopico(t.id(), 1L);

        assertThat(forum.buscarResumoTopico(t.id()).orElseThrow().status()).isEqualTo("FECHADO");
    }

    @Test
    void facadeResumoDeTopicoInexistenteEhVazio() {
        assertThat(forum.buscarResumoTopico(987_654L)).isEmpty();
    }

    @Test
    void facadeParticipantesIncluiAutorPrimeiroESemDuplicados() {
        TopicoResponse t = topico(1L);
        resposta(t.id(), 2L);
        resposta(t.id(), 3L);
        resposta(t.id(), 2L);
        resposta(t.id(), 1L);

        List<Long> participantes = forum.listarParticipantesDoTopico(t.id());

        assertThat(participantes).hasSize(3).containsExactlyInAnyOrder(1L, 2L, 3L);
        assertThat(participantes.get(0)).isEqualTo(1L);
    }

    @Test
    void facadeParticipantesDeTopicoSemRespostasTemSoOAutor() {
        TopicoResponse t = topico(7L);

        assertThat(forum.listarParticipantesDoTopico(t.id())).containsExactly(7L);
    }

    @Test
    void facadeParticipantesDeTopicoInexistenteLancaNaoEncontrado() {
        assertThatThrownBy(() -> forum.listarParticipantesDoTopico(987_654L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void facadeContribuicoesAgregaTopicosRespostasAceitasEVotos() {
        long a = 101L, b = 102L, c = 103L, d = 104L;
        forum.criarTopico(new CriarTopicoRequest("t1", "c", a, null));
        forum.criarTopico(new CriarTopicoRequest("t2", "c", a, null));
        TopicoResponse t3 = forum.criarTopico(new CriarTopicoRequest("t3", "c", b, null));
        RespostaResponse r1 = resposta(t3.id(), a);
        RespostaResponse r2 = resposta(t3.id(), a);
        forum.votar(r1.id(), new VotoRequest(c, true));
        forum.votar(r1.id(), new VotoRequest(d, true));
        forum.votar(r2.id(), new VotoRequest(c, false));
        forum.aceitarResposta(t3.id(), r1.id(), b);

        var contrib = forum.buscarContribuicoesDoUsuario(a);

        assertThat(contrib.usuarioId()).isEqualTo(a);
        assertThat(contrib.topicosCriados()).isEqualTo(2);
        assertThat(contrib.respostasEnviadas()).isEqualTo(2);
        assertThat(contrib.respostasAceitas()).isEqualTo(1);
        assertThat(contrib.votosRecebidos()).isEqualTo(1); // +2 -1
    }

    @Test
    void facadeContribuicoesDeUsuarioSemAtividadeEhZerada() {
        var contrib = forum.buscarContribuicoesDoUsuario(424_242L);

        assertThat(contrib.topicosCriados()).isZero();
        assertThat(contrib.respostasEnviadas()).isZero();
        assertThat(contrib.respostasAceitas()).isZero();
        assertThat(contrib.votosRecebidos()).isZero();
    }
}
