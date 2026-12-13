package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;

import com.ifsp.plataforma.forum.internal.dto.ForumDtos.*;
import com.ifsp.plataforma.gamificacao.internal.dto.EventoForumRequest;
import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.CadastroRequest;
import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.LoginRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Testes da Bean Validation dos DTOs de entrada (sem subir o Spring). */
class DtosValidacaoTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private <T> Set<String> camposInvalidos(T dto) {
        return validator.validate(dto).stream()
                .map(ConstraintViolation::getPropertyPath).map(Object::toString)
                .collect(Collectors.toSet());
    }

    // ------------------------------------------------------------------ Forum

    @Test
    void criarTopicoValidoNaoTemViolacoes() {
        assertThat(camposInvalidos(new CriarTopicoRequest("Titulo", "Conteudo", 1L, "cat"))).isEmpty();
    }

    @Test
    void criarTopicoCategoriaOpcional() {
        assertThat(camposInvalidos(new CriarTopicoRequest("Titulo", "Conteudo", 1L, null))).isEmpty();
    }

    @Test
    void criarTopicoComCamposEmBrancoOuNulos() {
        assertThat(camposInvalidos(new CriarTopicoRequest("  ", "", null, null)))
                .containsExactlyInAnyOrder("titulo", "conteudo", "autorId");
    }

    @Test
    void criarTopicoRespeitaLimitesDeTamanho() {
        var req = new CriarTopicoRequest("t".repeat(151), "c".repeat(5001), 1L, "x".repeat(61));

        assertThat(camposInvalidos(req)).containsExactlyInAnyOrder("titulo", "conteudo", "categoria");
    }

    @Test
    void criarTopicoAceitaExatamenteOsLimites() {
        var req = new CriarTopicoRequest("t".repeat(150), "c".repeat(5000), 1L, "x".repeat(60));

        assertThat(camposInvalidos(req)).isEmpty();
    }

    @Test
    void atualizarTopicoValidaIgualACriar() {
        assertThat(camposInvalidos(new AtualizarTopicoRequest("", "", null, null)))
                .containsExactlyInAnyOrder("titulo", "conteudo", "autorId");
    }

    @Test
    void fecharEAceitarExigemAutorId() {
        assertThat(camposInvalidos(new FecharTopicoRequest(null))).containsExactly("autorId");
        assertThat(camposInvalidos(new AceitarRespostaRequest(null))).containsExactly("autorId");
        assertThat(camposInvalidos(new FecharTopicoRequest(1L))).isEmpty();
    }

    @Test
    void criarRespostaExigeAutorEConteudo() {
        assertThat(camposInvalidos(new CriarRespostaRequest(null, " ")))
                .containsExactlyInAnyOrder("autorId", "conteudo");
        assertThat(camposInvalidos(new CriarRespostaRequest(1L, "c".repeat(5001)))).containsExactly("conteudo");
    }

    @Test
    void votoExigeUsuarioEDirecao() {
        assertThat(camposInvalidos(new VotoRequest(null, null)))
                .containsExactlyInAnyOrder("usuarioId", "positivo");
        assertThat(camposInvalidos(new VotoRequest(1L, false))).isEmpty();
    }

    // -------------------------------------------------------------- Identidade

    @Test
    void cadastroValido() {
        assertThat(camposInvalidos(new CadastroRequest("Albert", "albert@ifsp.edu.br", "senha-segura"))).isEmpty();
    }

    @Test
    void cadastroComEmailInvalidoESenhaCurta() {
        assertThat(camposInvalidos(new CadastroRequest("Albert", "nao-eh-email", "curta")))
                .containsExactlyInAnyOrder("email", "senha");
    }

    @Test
    void cadastroRespeitaLimitesDeNomeESenha() {
        assertThat(camposInvalidos(new CadastroRequest("n".repeat(81), "a@b.com", "s".repeat(129))))
                .containsExactlyInAnyOrder("nome", "senha");
        assertThat(camposInvalidos(new CadastroRequest("n".repeat(80), "a@b.com", "s".repeat(8)))).isEmpty();
    }

    @Test
    void cadastroComCamposEmBranco() {
        assertThat(camposInvalidos(new CadastroRequest("", "", "")))
                .contains("nome", "email", "senha");
    }

    @Test
    void loginExigeEmailValidoESenha() {
        assertThat(camposInvalidos(new LoginRequest("x", ""))).containsExactlyInAnyOrder("email", "senha");
        assertThat(camposInvalidos(new LoginRequest("a@b.com", "qualquer"))).isEmpty();
    }

    // ------------------------------------------------------------ Gamificacao

    @Test
    void eventoForumExigeTipoETopicoPositivo() {
        assertThat(camposInvalidos(new EventoForumRequest("", null)))
                .containsExactlyInAnyOrder("tipoEvento", "topicoId");
        assertThat(camposInvalidos(new EventoForumRequest("RESPOSTA", 0L))).containsExactly("topicoId");
        assertThat(camposInvalidos(new EventoForumRequest("RESPOSTA", -3L))).containsExactly("topicoId");
        assertThat(camposInvalidos(new EventoForumRequest("RESPOSTA", 1L))).isEmpty();
    }
}
