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
 * Garante que os endpoints do contrato funcionam no microsservico isolado.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ForumServiceApiTest {

    @Autowired MockMvc mvc;

    @Test
    void fluxoTopicoRespostaVoto() throws Exception {
        mvc.perform(post("/api/forum/topicos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"BFS\",\"conteudo\":\"Duvida\",\"autorId\":1,\"categoria\":\"grafos\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ABERTO"));

        mvc.perform(post("/api/forum/topicos/1/respostas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":2,\"conteudo\":\"Use fila\"}"))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/forum/respostas/1/votos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":2,\"positivo\":true}"))
                .andExpect(status().isUnprocessableContent());

        mvc.perform(get("/api/forum/topicos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRespostas").value(1));

        mvc.perform(get("/api/forum/topicos/99")).andExpect(status().isNotFound());
    }
}
