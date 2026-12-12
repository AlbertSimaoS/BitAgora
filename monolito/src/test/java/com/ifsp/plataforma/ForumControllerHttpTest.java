package com.ifsp.plataforma;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ForumControllerHttpTest {

    @Autowired MockMvc mvc;

    @Test
    void criarTopicoExigePrincipalEUsaIdentidadeAutenticada() throws Exception {
        String body = "{\"titulo\":\"Grafos\",\"conteudo\":\"Como aplicar Dijkstra?\",\"categoria\":\"algoritmos\"}";

        mvc.perform(post("/api/forum/topicos").contentType("application/json").content(body))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/forum/topicos").principal(() -> "410")
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.autorId").value(410));
    }

    @Test
    void usuarioNaoPodeEditarTopicoDeOutroAutor() throws Exception {
        long topicoId = criarTopico("11", "Original", "programacao");
        mvc.perform(put("/api/forum/topicos/{id}", topicoId).principal(() -> "22")
                        .contentType("application/json")
                        .content("{\"titulo\":\"Alterado\",\"conteudo\":\"Texto\",\"categoria\":\"programacao\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void votosRepetidosSaoIdempotentesEAlteracaoAtualizaSaldo() throws Exception {
        long topicoId = criarTopico("1", "Votos", "grafos");
        MvcResult resposta = mvc.perform(post("/api/forum/topicos/{id}/respostas", topicoId)
                        .principal(() -> "2").contentType("application/json")
                        .content("{\"conteudo\":\"Resposta útil\"}"))
                .andExpect(status().isCreated()).andReturn();
        Number respostaIdNumero = com.jayway.jsonpath.JsonPath.read(
                resposta.getResponse().getContentAsString(), "$.id");
        long respostaId = respostaIdNumero.longValue();
        String votoPositivo = "{\"positivo\":true}";
        String votoNegativo = "{\"positivo\":false}";

        mvc.perform(post("/api/forum/respostas/{id}/votos", respostaId).principal(() -> "3")
                        .contentType("application/json").content(votoPositivo))
                .andExpect(status().isOk()).andExpect(jsonPath("$.votos").value(1));
        mvc.perform(post("/api/forum/respostas/{id}/votos", respostaId).principal(() -> "3")
                        .contentType("application/json").content(votoPositivo))
                .andExpect(status().isOk()).andExpect(jsonPath("$.votos").value(1));
        mvc.perform(post("/api/forum/respostas/{id}/votos", respostaId).principal(() -> "3")
                        .contentType("application/json").content(votoNegativo))
                .andExpect(status().isOk()).andExpect(jsonPath("$.votos").value(-1));
        mvc.perform(post("/api/forum/respostas/{id}/votos", respostaId).principal(() -> "3")
                        .contentType("application/json").content(votoNegativo))
                .andExpect(status().isOk()).andExpect(jsonPath("$.votos").value(-1));
    }

    @Test
    void remocaoDeSeguimentoAusenteEhIdempotenteEAliasLegadoFunciona() throws Exception {
        mvc.perform(delete("/api/notificacoes/usuarios/77/seguindo/9").principal(() -> "77"))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/notificacoes/usuarios/77/seguindo/9").principal(() -> "77"))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/notificacoes/usuarios/77/topicos/9/seguimento").principal(() -> "77"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/notificacoes/usuarios/77/feed").principal(() -> "77"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().json("[]"));

        long topicoId = criarTopico("77", "Seguido", "grafos");
        mvc.perform(put("/api/notificacoes/usuarios/77/topicos/{id}/seguimento", topicoId)
                        .principal(() -> "77"))
                .andExpect(status().isCreated());
    }

    @Test
    void statusFiltrosEEventoLegadoContinuamDisponiveis() throws Exception {
        mvc.perform(get("/api/forum/status")).andExpect(status().isOk())
                .andExpect(jsonPath("$.modulo").value("forum"));
        long topicoId = criarTopico("51", "Evento", "grafos");
        mvc.perform(get("/api/forum/topicos").param("categoria", "grafos").param("autorId", "51"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(topicoId));
        mvc.perform(post("/api/notificacoes/usuarios/51/topicos/{id}/seguimento", topicoId)
                        .principal(() -> "51"))
                .andExpect(status().isCreated());
        String evento = "{\"tipoEvento\":\"TOPICO_CRIADO\",\"topicoId\":" + topicoId + "}";
        mvc.perform(post("/api/gamificacao/eventos-forum").principal(() -> "51")
                        .contentType("application/json").content(evento))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(51))
                .andExpect(jsonPath("$.tipoEvento").value("TOPICO_CRIADO"))
                .andExpect(jsonPath("$.pontos").value(10));
    }

    @Test
    void excluirTopicoApagaRespostasEVotosAssociados() throws Exception {
        long topicoId = criarTopico("61", "Remover", "grafos");
        MvcResult resposta = mvc.perform(post("/api/forum/topicos/{id}/respostas", topicoId)
                        .principal(() -> "62").contentType("application/json")
                        .content("{\"conteudo\":\"Resposta\"}"))
                .andExpect(status().isCreated()).andReturn();
        Number respostaIdNumero = com.jayway.jsonpath.JsonPath.read(
                resposta.getResponse().getContentAsString(), "$.id");
        mvc.perform(post("/api/forum/respostas/{id}/votos", respostaIdNumero.longValue())
                        .principal(() -> "63").contentType("application/json")
                        .content("{\"positivo\":true}"))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/forum/topicos/{id}", topicoId).principal(() -> "61"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/forum/topicos/{id}", topicoId)).andExpect(status().isNotFound());
    }

    private long criarTopico(String principal, String titulo, String categoria) throws Exception {
        String body = "{\"titulo\":\"" + titulo + "\",\"conteudo\":\"Conteúdo de teste\",\"categoria\":\""
                + categoria + "\"}";
        MvcResult result = mvc.perform(post("/api/forum/topicos").principal(() -> principal)
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated()).andReturn();
        Number topicoId = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return topicoId.longValue();
    }
}
