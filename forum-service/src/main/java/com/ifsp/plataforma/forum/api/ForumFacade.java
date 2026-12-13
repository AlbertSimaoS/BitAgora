package com.ifsp.plataforma.forum.api;

import java.util.List;
import java.util.Optional;

//facade = fachada
//Outros modulos (Seguimento/Notificacao, Gamificacao) se comunicam com o Forum por esta interface e por seus DTOs
public interface ForumFacade {

    Optional<TopicoResumoDto> buscarResumoTopico(Long topicoId);

    List<Long> listarParticipantesDoTopico(Long topicoId);

    ContribuicoesUsuarioDto buscarContribuicoesDoUsuario(Long usuarioId);
}
