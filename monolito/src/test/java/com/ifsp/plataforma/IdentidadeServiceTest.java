package com.ifsp.plataforma;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.CadastroRequest;
import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.LoginResponse;
import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.UsuarioResponse;
import com.ifsp.plataforma.identidade.internal.service.IdentidadeService;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Testes unitarios do IdentidadeService (autenticacao didatica em memoria).
 * Observacao: o servico ainda nao esta exposto por nenhum controller, entao so e testavel direto.
 */
class IdentidadeServiceTest {

    IdentidadeService service;

    @BeforeEach
    void setUp() {
        service = new IdentidadeService();
    }

    private UsuarioResponse cadastrar(String email) {
        return service.cadastrar(new CadastroRequest("Albert", email, "senha-segura"));
    }

    private void assertStatus(Throwable e, HttpStatus esperado) {
        assertThat(e).isInstanceOfSatisfying(ResponseStatusException.class,
                ex -> assertThat(ex.getStatusCode()).isEqualTo(esperado));
    }

    // --------------------------------------------------------------- cadastro

    @Test
    void cadastrarRetornaUsuarioSemExporSenha() {
        UsuarioResponse u = service.cadastrar(new CadastroRequest("  Albert  ", "albert@ifsp.edu.br", "senha-segura"));

        assertThat(u.id()).isNotNull();
        assertThat(u.nome()).isEqualTo("Albert");
        assertThat(u.email()).isEqualTo("albert@ifsp.edu.br");
        assertThat(u.toString()).doesNotContain("senha-segura");
    }

    @Test
    void idsSaoSequenciaisAPartirDe1001() {
        assertThat(cadastrar("a@x.com").id()).isEqualTo(1001L);
        assertThat(cadastrar("b@x.com").id()).isEqualTo(1002L);
    }

    @Test
    void emailEhNormalizadoParaMinusculoESemEspacos() {
        UsuarioResponse u = cadastrar("  Albert@IFSP.edu.br ");

        assertThat(u.email()).isEqualTo("albert@ifsp.edu.br");
    }

    @Test
    void emailDuplicadoLanca409IgnorandoCaixa() {
        cadastrar("albert@ifsp.edu.br");

        assertThatThrownBy(() -> cadastrar("ALBERT@ifsp.edu.br"))
                .satisfies(e -> assertStatus(e, HttpStatus.CONFLICT));
    }

    @Test
    void buscarUsuarioRetornaOCadastrado() {
        UsuarioResponse criado = cadastrar("a@x.com");

        assertThat(service.buscarUsuario(criado.id())).isEqualTo(criado);
    }

    @Test
    void buscarUsuarioInexistenteLanca401() {
        assertThatThrownBy(() -> service.buscarUsuario(42L))
                .satisfies(e -> assertStatus(e, HttpStatus.UNAUTHORIZED));
    }

    // ------------------------------------------------------------------ login

    @Test
    void loginComCredenciaisCorretasRetornaTokenBearer() {
        UsuarioResponse u = cadastrar("a@x.com");

        LoginResponse r = service.entrar("a@x.com", "senha-segura");

        assertThat(r.tokenType()).isEqualTo("Bearer");
        assertThat(r.accessToken()).isNotBlank().doesNotContain("=").hasSizeGreaterThanOrEqualTo(43);
        assertThat(r.expiresInSeconds()).isEqualTo(8 * 60 * 60);
        assertThat(r.usuario()).isEqualTo(u);
    }

    @Test
    void loginAceitaEmailEmOutraCaixa() {
        cadastrar("a@x.com");

        assertThat(service.entrar(" A@X.COM ", "senha-segura").accessToken()).isNotBlank();
    }

    @Test
    void loginComSenhaErradaLanca401() {
        cadastrar("a@x.com");

        assertThatThrownBy(() -> service.entrar("a@x.com", "errada"))
                .satisfies(e -> assertStatus(e, HttpStatus.UNAUTHORIZED));
    }

    @Test
    void senhaEhSensivelACaixa() {
        cadastrar("a@x.com");

        assertThatThrownBy(() -> service.entrar("a@x.com", "SENHA-SEGURA"))
                .satisfies(e -> assertStatus(e, HttpStatus.UNAUTHORIZED));
    }

    @Test
    void loginComEmailInexistenteLanca401ComMesmaMensagemDaSenhaErrada() {
        cadastrar("a@x.com");

        Throwable semConta = org.assertj.core.api.Assertions.catchThrowable(() -> service.entrar("x@x.com", "qualquer"));
        Throwable senhaErrada = org.assertj.core.api.Assertions.catchThrowable(() -> service.entrar("a@x.com", "errada"));

        assertStatus(semConta, HttpStatus.UNAUTHORIZED);
        // nao permite enumerar quais e-mails existem
        assertThat(semConta.getMessage()).isEqualTo(senhaErrada.getMessage());
    }

    @Test
    void cadaLoginGeraTokenDiferente() {
        cadastrar("a@x.com");
        Set<String> tokens = new HashSet<>();

        for (int i = 0; i < 5; i++) {
            tokens.add(service.entrar("a@x.com", "senha-segura").accessToken());
        }

        assertThat(tokens).hasSize(5);
    }

    // ----------------------------------------------------------------- tokens

    @Test
    void resolverTokenValidoRetornaOIdDoUsuario() {
        UsuarioResponse u = cadastrar("a@x.com");
        String token = service.entrar("a@x.com", "senha-segura").accessToken();

        assertThat(service.resolverToken(token)).contains(u.id());
    }

    @Test
    void resolverTokenInvalidoNuloOuEmBrancoRetornaVazio() {
        assertThat(service.resolverToken("token-que-nao-existe")).isEmpty();
        assertThat(service.resolverToken(null)).isEmpty();
        assertThat(service.resolverToken("")).isEmpty();
        assertThat(service.resolverToken("   ")).isEmpty();
    }

    @Test
    void tokensDeUsuariosDiferentesResolvemParaSeusDonos() {
        UsuarioResponse a = cadastrar("a@x.com");
        UsuarioResponse b = cadastrar("b@x.com");
        String tokenA = service.entrar("a@x.com", "senha-segura").accessToken();
        String tokenB = service.entrar("b@x.com", "senha-segura").accessToken();

        assertThat(service.resolverToken(tokenA)).contains(a.id());
        assertThat(service.resolverToken(tokenB)).contains(b.id());
    }

    @Test
    void sessoesNaoSaoCompartilhadasEntreInstancias() {
        cadastrar("a@x.com");
        String token = service.entrar("a@x.com", "senha-segura").accessToken();

        assertThat(new IdentidadeService().resolverToken(token)).isEmpty();
    }
}
