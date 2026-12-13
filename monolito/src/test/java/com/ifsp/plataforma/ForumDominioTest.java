package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;

import com.ifsp.plataforma.forum.internal.domain.Resposta;
import com.ifsp.plataforma.forum.internal.domain.StatusTopico;
import com.ifsp.plataforma.forum.internal.domain.Topico;
import com.ifsp.plataforma.forum.internal.domain.Voto;
import org.junit.jupiter.api.Test;

/** Testes unitarios puros (sem Spring) das entidades do dominio do Forum. */
class ForumDominioTest {

    @Test
    void topicoNovoNasceAbertoSemAtualizacao() {
        Topico t = new Topico("Titulo", "Conteudo", 1L, "grafos");

        assertThat(t.isAberto()).isTrue();
        assertThat(t.getStatus()).isEqualTo(StatusTopico.ABERTO);
        assertThat(t.getCriadoEm()).isNotNull();
        assertThat(t.getAtualizadoEm()).isNull();
        assertThat(t.getId()).isNull();
    }

    @Test
    void topicoEditarAlteraCamposEMarcaAtualizacao() {
        Topico t = new Topico("Antigo", "Conteudo antigo", 1L, "a");

        t.editar("Novo", "Conteudo novo", "b");

        assertThat(t.getTitulo()).isEqualTo("Novo");
        assertThat(t.getConteudo()).isEqualTo("Conteudo novo");
        assertThat(t.getCategoria()).isEqualTo("b");
        assertThat(t.getAtualizadoEm()).isNotNull();
        assertThat(t.getAutorId()).isEqualTo(1L);
    }

    @Test
    void topicoFecharMudaStatusEMarcaAtualizacao() {
        Topico t = new Topico("T", "C", 1L, null);

        t.fechar();

        assertThat(t.isAberto()).isFalse();
        assertThat(t.getStatus()).isEqualTo(StatusTopico.FECHADO);
        assertThat(t.getAtualizadoEm()).isNotNull();
    }

    @Test
    void respostaNovaNaoEhAceitaEComecaSemVotos() {
        Resposta r = new Resposta(10L, 2L, "texto");

        assertThat(r.isAceita()).isFalse();
        assertThat(r.getVotos()).isZero();
        assertThat(r.getTopicoId()).isEqualTo(10L);
        assertThat(r.getAutorId()).isEqualTo(2L);
        assertThat(r.getConteudo()).isEqualTo("texto");
        assertThat(r.getCriadoEm()).isNotNull();
    }

    @Test
    void respostaAceitarEDesmarcar() {
        Resposta r = new Resposta(1L, 2L, "x");

        r.aceitar();
        assertThat(r.isAceita()).isTrue();

        r.desmarcarAceita();
        assertThat(r.isAceita()).isFalse();
    }

    @Test
    void respostaVotarSomaESubtrai() {
        Resposta r = new Resposta(1L, 2L, "x");

        r.votar(true);
        r.votar(true);
        r.votar(false);
        assertThat(r.getVotos()).isEqualTo(1);

        r.votar(false);
        r.votar(false);
        assertThat(r.getVotos()).isEqualTo(-1);
    }

    @Test
    void votoSinalEAlteracao() {
        Voto v = new Voto(1L, 2L, true);
        assertThat(v.isPositivo()).isTrue();
        assertThat(v.sinal()).isEqualTo(1);

        v.alterar(false);
        assertThat(v.isPositivo()).isFalse();
        assertThat(v.sinal()).isEqualTo(-1);
    }
}
