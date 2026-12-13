package com.ifsp.plataforma;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Garante que os endpoints do contrato v1, os de integracao, o health check
 * e o contrato OpenAPI funcionam no microsservico isolado.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ForumServiceApiTest {

    private static final String API = "/api/v1/forum";

    @Autowired MockMvc mvc;

    @Test
    void fluxoTopicoRespostaVotoEIntegracao() throws Exception {
        mvc.perform(post(API + "/topicos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"BFS\",\"conteudo\":\"Duvida\",\"autorId\":1,\"categoria\":\"grafos\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ABERTO"));

        mvc.perform(post(API + "/topicos/1/respostas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":2,\"conteudo\":\"Use fila\"}"))
                .andExpect(status().isCreated());

        mvc.perform(post(API + "/respostas/1/votos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":2,\"positivo\":true}"))
                .andExpect(status().isUnprocessableContent());

        mvc.perform(get(API + "/topicos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRespostas").value(1));

        mvc.perform(get(API + "/topicos/99")).andExpect(status().isNotFound());

        // Endpoints de integracao (ForumFacade via HTTP)
        mvc.perform(get(API + "/topicos/1/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("BFS"))
                .andExpect(jsonPath("$.totalRespostas").value(1));
        mvc.perform(get(API + "/topicos/99/resumo")).andExpect(status().isNotFound());
        mvc.perform(get(API + "/topicos/1/participantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value(1))
                .andExpect(jsonPath("$[1]").value(2));
        mvc.perform(get(API + "/usuarios/2/contribuicoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.respostasEnviadas").value(1));

        // Rota antiga (sem versao) nao existe mais
        mvc.perform(get("/api/forum/topicos")).andExpect(status().isNotFound());
    }

    @Test
    void healthEContrato() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/openapi.yaml")).andExpect(status().isOk());
    }
}
