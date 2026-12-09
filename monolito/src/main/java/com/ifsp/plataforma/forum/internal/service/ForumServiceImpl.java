package com.ifsp.plataforma.forum.internal.service;

import com.ifsp.plataforma.forum.api.ForumFacade;
import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Implementacao interna da fachada do Forum no monolito modular.
 * Sera conectada ao repositorio/entidades na tarefa M2.
 */
@Service
class ForumServiceImpl implements ForumFacade {

    @Override
    public Optional<TopicoResumoDto> buscarResumoTopico(Long topicoId) {
        // TODO (M2): buscar topico real no repositorio do Forum
        return Optional.empty();
    }
}
