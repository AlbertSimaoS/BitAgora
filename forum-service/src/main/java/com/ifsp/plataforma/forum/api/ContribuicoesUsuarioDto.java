package com.ifsp.plataforma.forum.api;

public record ContribuicoesUsuarioDto(
        Long usuarioId,
        long topicosCriados,
        long respostasEnviadas,
        long respostasAceitas,
        long votosRecebidos
) {
}
