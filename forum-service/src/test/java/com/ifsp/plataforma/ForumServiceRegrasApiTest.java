package com.ifsp.plataforma;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ForumServiceRegrasApiTest {

    private static final String API = "/api/v1/forum";

    @Autowired
    MockMvc mvc;

    @Test
    void rejeitaTopicoInvalidoComDetalhesDeValidacao() throws Exception {
        mvc.perform(post(API + "/topicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"conteudo\":\"\",\"autorId\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isString());
    }

    @Test
    void somenteAutorPodeEditarFecharEExcluirTopico() throws Exception {
        long topicoId = criarTopico();

        mvc.perform(put(API + "/topicos/" + topicoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Novo\",\"conteudo\":\"Texto\",\"autorId\":99}"))
                .andExpect(status().isForbidden());

        mvc.perform(patch(API + "/topicos/" + topicoId + "/fechar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":99}"))
                .andExpect(status().isForbidden());

        mvc.perform(delete(API + "/topicos/" + topicoId + "?autorId=99"))
                .andExpect(status().isForbidden());
    }

    @Test
    void topicoFechadoNaoAceitaEdicaoNemNovaResposta() throws Exception {
        long topicoId = criarTopico();

        mvc.perform(patch(API + "/topicos/" + topicoId + "/fechar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FECHADO"));

        mvc.perform(put(API + "/topicos/" + topicoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Novo\",\"conteudo\":\"Texto\",\"autorId\":1}"))
                .andExpect(status().isUnprocessableContent());

        mvc.perform(post(API + "/topicos/" + topicoId + "/respostas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":2,\"conteudo\":\"Resposta\"}"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void autorDaRespostaNaoPodeVotarNaPropriaResposta() throws Exception {
        long topicoId = criarTopico();
        long respostaId = criarResposta(topicoId);

        mvc.perform(post(API + "/respostas/" + respostaId + "/votos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":2,\"positivo\":true}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.mensagem").value("Usuario nao pode votar na propria resposta"));
    }

    @Test
    void autorDoTopicoPodeAceitarRespostaEListarRespostas() throws Exception {
        long topicoId = criarTopico();
        long respostaId = criarResposta(topicoId);

        mvc.perform(patch(API + "/topicos/" + topicoId + "/respostas/" + respostaId + "/aceitar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aceita").value(true));

        mvc.perform(get(API + "/topicos/" + topicoId + "/respostas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].conteudo").value("Resposta"))
                .andExpect(jsonPath("$[0].aceita").value(true));
    }

    private long criarTopico() throws Exception {
        MvcResult result = mvc.perform(post(API + "/topicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"BFS\",\"conteudo\":\"Duvida\",\"autorId\":1,\"categoria\":\"grafos\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return idFrom(result);
    }

    private long criarResposta(long topicoId) throws Exception {
        MvcResult result = mvc.perform(post(API + "/topicos/" + topicoId + "/respostas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"autorId\":2,\"conteudo\":\"Resposta\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return idFrom(result);
    }

    private long idFrom(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString();
        String id = body.replaceFirst(".*\\\"id\\\":([0-9]+).*", "$1");
        return Long.parseLong(id);
    }
}
