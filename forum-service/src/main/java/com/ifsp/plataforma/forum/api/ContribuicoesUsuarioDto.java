package com.ifsp.plataforma.forum.api;

/**
 * DTO publico: contribuicoes de um usuario no Forum (consumido pela Gamificacao).
 */
public record ContribuicoesUsuarioDto(
        Long usuarioId,
        long topicosCriados,
        long respostasEnviadas,
        long respostasAceitas,
        long votosRecebidos
) {
}
