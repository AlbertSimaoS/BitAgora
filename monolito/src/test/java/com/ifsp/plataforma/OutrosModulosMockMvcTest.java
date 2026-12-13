package com.ifsp.plataforma;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Testes HTTP dos modulos que consomem o Forum (Notificacoes, Gamificacao) e dos modulos
 * ainda dummy (Moderacao, Suporte, Identidade, Algoritmos).
 * Obs.: os seguimentos ficam em memoria (singleton) e nao sofrem rollback, por isso cada teste
 * usa ids de usuario proprios.
 */
@SpringBootTest
@Transactional
class OutrosModulosMockMvcTest {

    @Autowired WebApplicationContext context;
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private long criarTopico(long autorId) throws Exception {
        String body = mvc.perform(post("/api/forum/topicos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Topico\",\"conteudo\":\"C\",\"autorId\":%d}".formatted(autorId)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long criarResposta(long topicoId, long autorId) throws Exception {
        String body = mvc.perform(post("/api/forum/topicos/{id}/respostas", topicoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":%d,\"conteudo\":\"R\"}".formatted(autorId)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    // ------------------------------------------------------------ Notificacoes

    @Test
    void seguirTopicoRetorna201ComResumo() throws Exception {
        long topicoId = criarTopico(1L);

        mvc.perform(post("/api/notificacoes/usuarios/7001/seguindo/{t}", topicoId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuarioId").value(7001))
                .andExpect(jsonPath("$.seguindo.id").value(topicoId))
                .andExpect(jsonPath("$.seguindo.status").value("ABERTO"));
    }

    @Test
    void seguirTopicoInexistenteRetorna404() throws Exception {
        mvc.perform(post("/api/notificacoes/usuarios/7002/seguindo/{t}", 987654))
                .andExpect(status().isNotFound());
    }

    @Test
    void feedMostraTopicoSeguidoComDadosAtualizadosEDepoisSomeAoDeixarDeSeguir() throws Exception {
        long topicoId = criarTopico(1L);
        mvc.perform(post("/api/notificacoes/usuarios/7003/seguindo/{t}", topicoId)).andExpect(status().isCreated());
        criarResposta(topicoId, 2L);

        mvc.perform(get("/api/notificacoes/usuarios/7003/feed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(topicoId))
                .andExpect(jsonPath("$[0].totalRespostas").value(1));

        mvc.perform(delete("/api/notificacoes/usuarios/7003/seguindo/{t}", topicoId))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/notificacoes/usuarios/7003/feed"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void notificarRetornaParticipantesDoTopico() throws Exception {
        long topicoId = criarTopico(1L);
        criarResposta(topicoId, 2L);

        mvc.perform(post("/api/notificacoes/topicos/{t}/notificar", topicoId).param("mensagem", "Olha isso"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Olha isso"))
                .andExpect(jsonPath("$.topico").value("Topico"))
                .andExpect(jsonPath("$.destinatarios", hasSize(2)));
    }

    @Test
    void notificarSemMensagemUsaTextoPadrao() throws Exception {
        long topicoId = criarTopico(1L);

        mvc.perform(post("/api/notificacoes/topicos/{t}/notificar", topicoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Novidade no topico"));
    }

    @Test
    void notificarTopicoInexistenteRetorna404() throws Exception {
        mvc.perform(post("/api/notificacoes/topicos/{t}/notificar", 987654)).andExpect(status().isNotFound());
    }

    @Test
    void alertasSaoDummyComDadoFixo() throws Exception {
        mvc.perform(get("/api/notificacoes/usuarios/1/alertas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lido").value(false));
    }

    // ------------------------------------------------------------ Gamificacao

    @Test
    void pontosDeUsuarioSemAtividadeSaoZeroEBronze() throws Exception {
        mvc.perform(get("/api/gamificacao/usuarios/8001/pontos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pontos").value(0))
                .andExpect(jsonPath("$.nivel").value("BRONZE"));
    }

    @Test
    void pontosRefletemAtividadeNoForum() throws Exception {
        long topicoId = criarTopico(8002L);           // +5
        long respostaId = criarResposta(topicoId, 8003L); // +2 para 8003
        mvc.perform(post("/api/forum/respostas/{r}/votos", respostaId).contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuarioId\":8002,\"positivo\":true}")).andExpect(status().isOk()); // +1 para 8003

        mvc.perform(get("/api/gamificacao/usuarios/8002/pontos"))
                .andExpect(jsonPath("$.pontos").value(5))
                .andExpect(jsonPath("$.contribuicoesForum.topicosCriados").value(1));

        mvc.perform(get("/api/gamificacao/usuarios/8003/pontos"))
                .andExpect(jsonPath("$.pontos").value(3))
                .andExpect(jsonPath("$.contribuicoesForum.respostasEnviadas").value(1))
                .andExpect(jsonPath("$.contribuicoesForum.votosRecebidos").value(1));
    }

    @Test
    void rankingEInsigniasSaoDummyComDadosFixos() throws Exception {
        mvc.perform(get("/api/gamificacao/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].posicao").value(1));

        mvc.perform(get("/api/gamificacao/usuarios/1/insignias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("PRIMEIRA_RESPOSTA"));
    }

    // ---------------------------------------------------------- Modulos dummy

    @Test
    void endpointsDeStatusDosModulosDummy() throws Exception {
        for (String modulo : new String[] {"algoritmos", "suporte", "identidade"}) {
            mvc.perform(get("/api/" + modulo + "/status"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.modulo").value(modulo))
                    .andExpect(jsonPath("$.tipo").value("dummy"));
        }
    }

    @Test
    void moderacaoDenunciarDevolveCorpoEnviadoComStatusPendente() throws Exception {
        mvc.perform(post("/api/moderacao/denuncias").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudoId\":10,\"motivo\":\"spam\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.dados.motivo").value("spam"));
    }

    @Test
    void moderacaoListarDevolveDenunciaFixa() throws Exception {
        mvc.perform(get("/api/moderacao/denuncias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("PENDENTE"));
    }

    @Test
    void rotaInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/nao-existe")).andExpect(status().isNotFound());
    }
}
