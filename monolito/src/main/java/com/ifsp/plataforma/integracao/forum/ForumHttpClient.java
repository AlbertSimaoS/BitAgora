package com.ifsp.plataforma.integracao.forum;

import com.ifsp.plataforma.forum.api.ContribuicoesUsuarioDto;
import com.ifsp.plataforma.forum.api.ForumFacade;
import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/** Adaptador que preserva o contrato ForumFacade e chama o forum-service via HTTP. */
@Service
public class ForumHttpClient implements ForumFacade {

    private static final ParameterizedTypeReference<List<Long>> IDS_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient client;

    public ForumHttpClient(@Value("${forum.integration.base-url:http://localhost:8081}") String baseUrl) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public Optional<TopicoResumoDto> buscarResumoTopico(Long topicoId) {
        try {
            return Optional.ofNullable(client.get()
                    .uri("/api/v1/forum/topicos/{id}/resumo", topicoId)
                    .retrieve()
                    .body(TopicoResumoDto.class));
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                return Optional.empty();
            }
            throw e;
        }
    }

    @Override
    public List<Long> listarParticipantesDoTopico(Long topicoId) {
        return client.get()
                .uri("/api/v1/forum/topicos/{id}/participantes", topicoId)
                .retrieve()
                .body(IDS_TYPE);
    }

    @Override
    public ContribuicoesUsuarioDto buscarContribuicoesDoUsuario(Long usuarioId) {
        return client.get()
                .uri("/api/v1/forum/usuarios/{id}/contribuicoes", usuarioId)
                .retrieve()
                .body(ContribuicoesUsuarioDto.class);
    }
}
