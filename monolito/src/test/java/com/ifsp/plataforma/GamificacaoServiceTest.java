package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;

import com.ifsp.plataforma.forum.api.ContribuicoesUsuarioDto;
import com.ifsp.plataforma.gamificacao.internal.service.GamificacaoService;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Testes unitarios do GamificacaoService usando um ForumFacade falso:
 * prova que o modulo depende somente do contrato forum.api.
 * Regra: topico = 5, resposta = 2, aceita = 15, voto = 1. BRONZE < 30 <= PRATA < 100 <= OURO.
 */
class GamificacaoServiceTest {

    @ParameterizedTest(name = "t={0} r={1} a={2} v={3} -> {4} pts ({5})")
    @CsvSource({
            "0,  0, 0,  0,   0, BRONZE",
            "0,  0, 1,  0,  15, BRONZE",
            "1,  1, 1,  1,  23, BRONZE",
            "5,  2, 0,  0,  29, BRONZE",
            "6,  0, 0,  0,  30, PRATA",
            "2,  3, 1,  4,  35, PRATA",
            "19, 2, 0,  0,  99, PRATA",
            "20, 0, 0,  0, 100, OURO",
            "10, 10, 5, 5, 150, OURO",
            "0,  0, 0, -5,  -5, BRONZE"
    })
    void calculaPontosENivel(long topicos, long respostas, long aceitas, long votos, long pontos, String nivel) {
        var forum = new FakeForumFacade().comContribuicoes(1L, topicos, respostas, aceitas, votos);

        Map<String, Object> r = new GamificacaoService(forum).calcularPontuacao(1L);

        assertThat(r.get("pontos")).isEqualTo(pontos);
        assertThat(r.get("nivel")).isEqualTo(nivel);
    }

    @Test
    void respostaInclueIdEContribuicoesDoForum() {
        var forum = new FakeForumFacade().comContribuicoes(7L, 1, 2, 1, 3);

        Map<String, Object> r = new GamificacaoService(forum).calcularPontuacao(7L);

        assertThat(r.get("usuarioId")).isEqualTo(7L);
        assertThat(r.get("contribuicoesForum")).isEqualTo(new ContribuicoesUsuarioDto(7L, 1, 2, 1, 3));
        assertThat(r.keySet()).containsExactly("usuarioId", "pontos", "nivel", "contribuicoesForum");
    }

    @Test
    void usuarioSemAtividadeTemZeroPontosENivelBronze() {
        Map<String, Object> r = new GamificacaoService(new FakeForumFacade()).calcularPontuacao(99L);

        assertThat(r.get("pontos")).isEqualTo(0L);
        assertThat(r.get("nivel")).isEqualTo("BRONZE");
    }
}
