package com.ifsp.plataforma.forum.api;

import java.util.List;
import java.util.Optional;

/**
 * Interface publica (fachada) do Bounded Context Forum.
 *
 * Outros modulos (Seguimento/Notificacao, Gamificacao) DEVEM se comunicar com o Forum
 * exclusivamente por esta interface e pelos DTOs deste pacote.
 *
 * Na extracao para microsservico, a implementacao local (ForumServiceImpl) sera substituida
 * por um cliente HTTP (ForumHttpClient + ACL) que implementa esta MESMA interface.
 */
public interface ForumFacade {

    /** Usado por Notificacao para validar/exibir o topico seguido. */
    Optional<TopicoResumoDto> buscarResumoTopico(Long topicoId);

    /** Usado por Notificacao para saber quem deve ser notificado (autor + quem respondeu). */
    List<Long> listarParticipantesDoTopico(Long topicoId);

    /** Usado por Gamificacao para calcular pontos do usuario. */
    ContribuicoesUsuarioDto buscarContribuicoesDoUsuario(Long usuarioId);
}
