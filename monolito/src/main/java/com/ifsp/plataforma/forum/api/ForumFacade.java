package com.ifsp.plataforma.forum.api;

import java.util.Optional;

/**
 * Interface publica (fachada) do Bounded Context Forum.
 *
 * Outros modulos do monolito DEVEM se comunicar com o Forum exclusivamente por esta interface
 * e pelos DTOs deste pacote (nunca acessando entities, repositories ou services de forum.internal).
 *
 * Na Fase 3 (Extracao para Microsservico), a implementacao local sera substituida por um
 * cliente HTTP + ACL mantendo esta mesma interface para os consumidores.
 */
public interface ForumFacade {

    Optional<TopicoResumoDto> buscarResumoTopico(Long topicoId);
}
