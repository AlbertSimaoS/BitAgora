package com.ifsp.plataforma;

import com.ifsp.plataforma.forum.api.ContribuicoesUsuarioDto;
import com.ifsp.plataforma.forum.api.ForumFacade;
import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementacao falsa do ForumFacade para testes unitarios dos modulos consumidores
 * (Gamificacao e Notificacoes). Prova que esses modulos dependem apenas do contrato.
 */
class FakeForumFacade implements ForumFacade {

    final Map<Long, TopicoResumoDto> topicos = new HashMap<>();
    final Map<Long, List<Long>> participantes = new HashMap<>();
    final Map<Long, ContribuicoesUsuarioDto> contribuicoes = new HashMap<>();

    FakeForumFacade comTopico(long id, String titulo, long autorId, String status, long totalRespostas) {
        topicos.put(id, new TopicoResumoDto(id, titulo, autorId, status, totalRespostas));
        return this;
    }

    FakeForumFacade comParticipantes(long topicoId, Long... ids) {
        participantes.put(topicoId, List.of(ids));
        return this;
    }

    FakeForumFacade comContribuicoes(long usuarioId, long topicos, long respostas, long aceitas, long votos) {
        contribuicoes.put(usuarioId, new ContribuicoesUsuarioDto(usuarioId, topicos, respostas, aceitas, votos));
        return this;
    }

    @Override
    public Optional<TopicoResumoDto> buscarResumoTopico(Long topicoId) {
        return Optional.ofNullable(topicos.get(topicoId));
    }

    @Override
    public List<Long> listarParticipantesDoTopico(Long topicoId) {
        return participantes.getOrDefault(topicoId, List.of());
    }

    @Override
    public ContribuicoesUsuarioDto buscarContribuicoesDoUsuario(Long usuarioId) {
        return contribuicoes.getOrDefault(usuarioId, new ContribuicoesUsuarioDto(usuarioId, 0, 0, 0, 0));
    }
}
