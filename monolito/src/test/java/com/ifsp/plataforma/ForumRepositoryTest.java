package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ifsp.plataforma.forum.internal.domain.Resposta;
import com.ifsp.plataforma.forum.internal.domain.Topico;
import com.ifsp.plataforma.forum.internal.domain.Voto;
import com.ifsp.plataforma.forum.internal.repository.RespostaRepository;
import com.ifsp.plataforma.forum.internal.repository.TopicoRepository;
import com.ifsp.plataforma.forum.internal.repository.VotoRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

/** Testa as queries derivadas/JPQL e as constraints do schema gerado pelo Hibernate no H2. */
@SpringBootTest
@Transactional
class ForumRepositoryTest {

    @Autowired TopicoRepository topicos;
    @Autowired RespostaRepository respostas;
    @Autowired VotoRepository votos;

    @Test
    void findByCategoriaIgnoreCaseEncontraIndependenteDaCaixa() {
        topicos.save(new Topico("A", "c", 1L, "Redes-Repo"));
        topicos.save(new Topico("B", "c", 1L, "outra"));

        assertThat(topicos.findByCategoriaIgnoreCaseOrderByCriadoEmDesc("redes-repo"))
                .extracting(Topico::getTitulo).containsExactly("A");
    }

    @Test
    void countByAutorIdContaSomenteOsTopicosDoAutor() {
        topicos.save(new Topico("A", "c", 555L, null));
        topicos.save(new Topico("B", "c", 555L, null));
        topicos.save(new Topico("C", "c", 556L, null));

        assertThat(topicos.countByAutorId(555L)).isEqualTo(2);
        assertThat(topicos.countByAutorId(999_999L)).isZero();
    }

    @Test
    void somarVotosDoAutorUsaCoalesceERetornaZeroSemRespostas() {
        assertThat(respostas.somarVotosDoAutor(777_001L)).isZero();
    }

    @Test
    void somarVotosDoAutorSomaVotosPositivosENegativos() {
        Resposta r1 = new Resposta(1L, 888L, "a");
        r1.votar(true);
        r1.votar(true);
        Resposta r2 = new Resposta(2L, 888L, "b");
        r2.votar(false);
        Resposta outroAutor = new Resposta(1L, 889L, "c");
        outroAutor.votar(true);
        respostas.saveAll(List.of(r1, r2, outroAutor));

        assertThat(respostas.somarVotosDoAutor(888L)).isEqualTo(1);
    }

    @Test
    void autoresDoTopicoRetornaAutoresDistintos() {
        respostas.save(new Resposta(910031L, 1L, "a"));
        respostas.save(new Resposta(910031L, 2L, "b"));
        respostas.save(new Resposta(910031L, 2L, "c"));
        respostas.save(new Resposta(910032L, 3L, "outro topico"));

        assertThat(respostas.autoresDoTopico(910031L)).containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    void countsDeRespostasPorTopicoAutorEAceitas() {
        Resposta aceita = new Resposta(910041L, 9L, "a");
        aceita.aceitar();
        respostas.saveAll(List.of(aceita, new Resposta(910041L, 9L, "b"), new Resposta(910042L, 9L, "c")));

        assertThat(respostas.countByTopicoId(910041L)).isEqualTo(2);
        assertThat(respostas.countByAutorId(9L)).isEqualTo(3);
        assertThat(respostas.countByAutorIdAndAceitaTrue(9L)).isEqualTo(1);
    }

    @Test
    void findByTopicoIdOrderByCriadoEmAscRetornaSomenteDoTopico() {
        respostas.save(new Resposta(910051L, 1L, "a"));
        respostas.save(new Resposta(910051L, 2L, "b"));
        respostas.save(new Resposta(910052L, 3L, "c"));

        assertThat(respostas.findByTopicoIdOrderByCriadoEmAsc(910051L)).hasSize(2);
    }

    @Test
    void deleteByTopicoIdApagaSomenteRespostasDoTopico() {
        respostas.save(new Resposta(910061L, 1L, "a"));
        respostas.save(new Resposta(910061L, 2L, "b"));
        respostas.save(new Resposta(910062L, 3L, "c"));

        respostas.deleteByTopicoId(910061L);

        assertThat(respostas.countByTopicoId(910061L)).isZero();
        assertThat(respostas.countByTopicoId(910062L)).isEqualTo(1);
    }

    @Test
    void votoUnicoPorRespostaEUsuarioEhGarantidoPeloBanco() {
        votos.saveAndFlush(new Voto(71L, 1L, true));

        assertThatThrownBy(() -> votos.saveAndFlush(new Voto(71L, 1L, false)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void votosDeUsuariosDiferentesNaMesmaRespostaSaoPermitidos() {
        votos.saveAndFlush(new Voto(72L, 1L, true));
        votos.saveAndFlush(new Voto(72L, 2L, false));

        assertThat(votos.findByRespostaIdAndUsuarioId(72L, 1L)).isPresent();
        assertThat(votos.findByRespostaIdAndUsuarioId(72L, 2L).orElseThrow().isPositivo()).isFalse();
        assertThat(votos.findByRespostaIdAndUsuarioId(72L, 3L)).isEmpty();
    }

    @Test
    void deleteByRespostaIdInApagaVotosDasRespostasInformadas() {
        votos.save(new Voto(81L, 1L, true));
        votos.save(new Voto(82L, 1L, true));
        votos.save(new Voto(83L, 1L, true));

        votos.deleteByRespostaIdIn(List.of(81L, 82L));

        assertThat(votos.findByRespostaIdAndUsuarioId(81L, 1L)).isEmpty();
        assertThat(votos.findByRespostaIdAndUsuarioId(82L, 1L)).isEmpty();
        assertThat(votos.findByRespostaIdAndUsuarioId(83L, 1L)).isPresent();
    }

    @Test
    void topicoPersistidoGravaDatasEStatusPadrao() {
        Topico salvo = topicos.saveAndFlush(new Topico("T", "C", 1L, null));

        Topico lido = topicos.findById(salvo.getId()).orElseThrow();
        assertThat(lido.getCriadoEm()).isNotNull();
        assertThat(lido.isAberto()).isTrue();
    }
}
