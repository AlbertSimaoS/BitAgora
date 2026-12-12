package com.ifsp.plataforma.notificacoes.internal.service;

import com.ifsp.plataforma.forum.api.ForumFacade;
import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Seguimento/Notificacao CHAMA o Forum pela interface publica ForumFacade:
 *  - ao seguir: valida que o topico existe (buscarResumoTopico);
 *  - ao listar feed: obtem titulo/status/total de respostas atualizados;
 *  - ao notificar: obtem os participantes do topico (listarParticipantesDoTopico).
 * Os seguimentos ficam em memoria (modulo supporting, fora do escopo de persistencia).
 */
@Service
public class SeguimentoService {

    private final ForumFacade forumFacade;
    private final Map<Long, Set<Long>> seguidosPorUsuario = new ConcurrentHashMap<>();

    public SeguimentoService(ForumFacade forumFacade) {
        this.forumFacade = forumFacade;
    }

    public Map<String, Object> seguir(Long usuarioId, Long topicoId) {
        TopicoResumoDto topico = forumFacade.buscarResumoTopico(topicoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Topico " + topicoId + " nao existe no Forum"));
        seguidosPorUsuario.computeIfAbsent(usuarioId, k -> ConcurrentHashMap.newKeySet()).add(topicoId);
        return Map.of("usuarioId", usuarioId, "seguindo", topico);
    }

    public void deixarDeSeguir(Long usuarioId, Long topicoId) {
        Set<Long> topicosSeguidos = seguidosPorUsuario.get(usuarioId);
        if (topicosSeguidos != null) {
            topicosSeguidos.remove(topicoId);
        }
    }

    public List<TopicoResumoDto> feed(Long usuarioId) {
        return seguidosPorUsuario.getOrDefault(usuarioId, Set.of()).stream()
                .map(forumFacade::buscarResumoTopico)
                .flatMap(Optional::stream)
                .toList();
    }

    public Map<String, Object> notificarParticipantes(Long topicoId, String mensagem) {
        TopicoResumoDto topico = forumFacade.buscarResumoTopico(topicoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Topico " + topicoId + " nao existe no Forum"));
        List<Long> destinatarios = forumFacade.listarParticipantesDoTopico(topicoId);
        return Map.of(
                "topico", topico.titulo(),
                "mensagem", mensagem == null ? "Novidade no topico" : mensagem,
                "destinatarios", destinatarios);
    }
}
