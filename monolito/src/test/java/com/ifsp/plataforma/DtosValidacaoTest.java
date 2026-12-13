package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;

import com.ifsp.plataforma.gamificacao.internal.dto.EventoForumRequest;
import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.CadastroRequest;
import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.LoginRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Testes dos DTOs que permanecem no monólito após a extração do fórum. */
class DtosValidacaoTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private <T> Set<String> camposInvalidos(T dto) {
        return validator.validate(dto).stream()
                .map(ConstraintViolation::getPropertyPath).map(Object::toString)
                .collect(Collectors.toSet());
    }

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

    @Test
    void eventoForumExigeTipoETopicoPositivo() {
        assertThat(camposInvalidos(new EventoForumRequest("", null)))
                .containsExactlyInAnyOrder("tipoEvento", "topicoId");
        assertThat(camposInvalidos(new EventoForumRequest("RESPOSTA", 0L))).containsExactly("topicoId");
        assertThat(camposInvalidos(new EventoForumRequest("RESPOSTA", -3L))).containsExactly("topicoId");
        assertThat(camposInvalidos(new EventoForumRequest("RESPOSTA", 1L))).isEmpty();
    }
}
