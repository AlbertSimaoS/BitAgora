package com.ifsp.plataforma;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
 * Testa a camada HTTP do Forum (status codes, validacao, corpo de erro) de ponta a ponta,
 * incluindo o ForumExceptionHandler. MockMvc montado manualmente a partir do contexto.
 */
@SpringBootTest
@Transactional
class ForumApiMockMvcTest {

    @Autowired WebApplicationContext context;
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    // --------------------------------------------------------------- helpers

    private long criarTopico(long autorId) throws Exception {
        String body = mvc.perform(post("/api/forum/topicos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Titulo","conteudo":"Conteudo","autorId":%d,"categoria":"http-teste"}
                                """.formatted(autorId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long criarResposta(long topicoId, long autorId) throws Exception {
        String body = mvc.perform(post("/api/forum/topicos/{id}/respostas", topicoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":%d,\"conteudo\":\"Resposta\"}".formatted(autorId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    // ---------------------------------------------------------------- topicos

    @Test
    void postTopicoRetorna201ComCorpoCompleto() throws Exception {
        mvc.perform(post("/api/forum/topicos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Dijkstra\",\"conteudo\":\"Duvida\",\"autorId\":1,\"categoria\":\"grafos\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Dijkstra"))
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andExpect(jsonPath("$.totalRespostas").value(0))
                .andExpect(jsonPath("$.categoria").value("grafos"));
    }

    @Test
    void postTopicoInvalidoRetorna400ListandoOsCampos() throws Exception {
        mvc.perform(post("/api/forum/topicos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"conteudo\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Bad Request"))
                .andExpect(jsonPath("$.mensagem").value(containsString("titulo")))
                .andExpect(jsonPath("$.mensagem").value(containsString("autorId")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void postTopicoComJsonMalFormadoRetorna400() throws Exception {
        mvc.perform(post("/api/forum/topicos").contentType(MediaType.APPLICATION_JSON).content("{nao-eh-json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postTopicoSemContentTypeJsonRetorna415() throws Exception {
        mvc.perform(post("/api/forum/topicos").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void getTopicoInexistenteRetorna404ComCorpoPadronizado() throws Exception {
        mvc.perform(get("/api/forum/topicos/{id}", 987654))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Not Found"))
                .andExpect(jsonPath("$.mensagem").value(containsString("987654")));
    }

    @Test
    void getTopicoComIdNaoNumericoRetorna400() throws Exception {
        mvc.perform(get("/api/forum/topicos/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void getTopicosFiltraPorCategoria() throws Exception {
        criarTopico(1L);
        criarTopico(2L);

        mvc.perform(get("/api/forum/topicos").param("categoria", "HTTP-TESTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].categoria").value("http-teste"));

        mvc.perform(get("/api/forum/topicos").param("categoria", "inexistente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void putTopicoPeloAutorRetorna200() throws Exception {
        long id = criarTopico(1L);

        mvc.perform(put("/api/forum/topicos/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Novo\",\"conteudo\":\"Novo c\",\"autorId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Novo"))
                .andExpect(jsonPath("$.atualizadoEm").isNotEmpty());
    }

    @Test
    void putTopicoPorNaoAutorRetorna403() throws Exception {
        long id = criarTopico(1L);

        mvc.perform(put("/api/forum/topicos/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Novo\",\"conteudo\":\"Novo c\",\"autorId\":2}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("Forbidden"));
    }

    @Test
    void deleteTopicoPeloAutorRetorna204EDepoisGetRetorna404() throws Exception {
        long id = criarTopico(1L);

        mvc.perform(delete("/api/forum/topicos/{id}", id).param("autorId", "1"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/forum/topicos/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void deleteTopicoPorNaoAutorRetorna403() throws Exception {
        long id = criarTopico(1L);

        mvc.perform(delete("/api/forum/topicos/{id}", id).param("autorId", "2"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteTopicoSemAutorIdRetorna400() throws Exception {
        long id = criarTopico(1L);

        mvc.perform(delete("/api/forum/topicos/{id}", id)).andExpect(status().isBadRequest());
    }

    @Test
    void patchFecharRetorna200EDepoisRespostaRetorna422() throws Exception {
        long id = criarTopico(1L);

        mvc.perform(patch("/api/forum/topicos/{id}/fechar", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FECHADO"));

        mvc.perform(post("/api/forum/topicos/{id}/respostas", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":2,\"conteudo\":\"tarde demais\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.mensagem").value(containsString("fechado")));
    }

    @Test
    void patchFecharDuasVezesRetorna422() throws Exception {
        long id = criarTopico(1L);
        String json = "{\"autorId\":1}";

        mvc.perform(patch("/api/forum/topicos/{id}/fechar", id).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
        mvc.perform(patch("/api/forum/topicos/{id}/fechar", id).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void patchFecharPorNaoAutorRetorna403() throws Exception {
        long id = criarTopico(1L);

        mvc.perform(patch("/api/forum/topicos/{id}/fechar", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":9}"))
                .andExpect(status().isForbidden());
    }

    // -------------------------------------------------------------- respostas

    @Test
    void postRespostaRetorna201EListagemRefleteOTotal() throws Exception {
        long id = criarTopico(1L);
        criarResposta(id, 2L);
        criarResposta(id, 3L);

        mvc.perform(get("/api/forum/topicos/{id}/respostas", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].aceita").value(false))
                .andExpect(jsonPath("$[0].votos").value(0));

        mvc.perform(get("/api/forum/topicos/{id}", id))
                .andExpect(jsonPath("$.totalRespostas").value(2));
    }

    @Test
    void postRespostaInvalidaRetorna400() throws Exception {
        long id = criarTopico(1L);

        mvc.perform(post("/api/forum/topicos/{id}/respostas", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(containsString("conteudo")));
    }

    @Test
    void postRespostaEmTopicoInexistenteRetorna404() throws Exception {
        mvc.perform(post("/api/forum/topicos/{id}/respostas", 987654).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":2,\"conteudo\":\"x\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getRespostasDeTopicoInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/forum/topicos/{id}/respostas", 987654)).andExpect(status().isNotFound());
    }

    @Test
    void patchAceitarRetorna200EPorNaoAutorRetorna403() throws Exception {
        long id = criarTopico(1L);
        long respostaId = criarResposta(id, 2L);

        mvc.perform(patch("/api/forum/topicos/{id}/respostas/{r}/aceitar", id, respostaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"autorId\":2}"))
                .andExpect(status().isForbidden());

        mvc.perform(patch("/api/forum/topicos/{id}/respostas/{r}/aceitar", id, respostaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"autorId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aceita").value(true));
    }

    @Test
    void patchAceitarRespostaDeOutroTopicoRetorna422() throws Exception {
        long t1 = criarTopico(1L);
        long t2 = criarTopico(1L);
        long respostaDeT2 = criarResposta(t2, 2L);

        mvc.perform(patch("/api/forum/topicos/{id}/respostas/{r}/aceitar", t1, respostaDeT2)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"autorId\":1}"))
                .andExpect(status().isUnprocessableContent());
    }

    // ------------------------------------------------------------------ votos

    @Test
    void postVotoRetorna200EAtualizaPlacar() throws Exception {
        long id = criarTopico(1L);
        long respostaId = criarResposta(id, 2L);

        mvc.perform(post("/api/forum/respostas/{r}/votos", respostaId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":3,\"positivo\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.votos").value(1));

        mvc.perform(post("/api/forum/respostas/{r}/votos", respostaId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":4,\"positivo\":false}"))
                .andExpect(jsonPath("$.votos").value(0));
    }

    @Test
    void postVotoNaPropriaRespostaRetorna422() throws Exception {
        long id = criarTopico(1L);
        long respostaId = criarResposta(id, 2L);

        mvc.perform(post("/api/forum/respostas/{r}/votos", respostaId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":2,\"positivo\":true}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value(containsString("propria resposta")));
    }

    @Test
    void postVotoSemDirecaoRetorna400() throws Exception {
        long id = criarTopico(1L);
        long respostaId = criarResposta(id, 2L);

        mvc.perform(post("/api/forum/respostas/{r}/votos", respostaId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value(containsString("positivo")));
    }

    @Test
    void postVotoEmRespostaInexistenteRetorna404() throws Exception {
        mvc.perform(post("/api/forum/respostas/{r}/votos", 987654).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":3,\"positivo\":true}"))
                .andExpect(status().isNotFound());
    }
}
