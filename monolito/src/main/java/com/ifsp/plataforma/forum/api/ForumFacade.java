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

    Optional<TopicoResumoDto> buscarResumoTopico(Long topicoId);

    List<Long> listarParticipantesDoTopico(Long topicoId);

    ContribuicoesUsuarioDto buscarContribuicoesDoUsuario(Long usuarioId);
}
