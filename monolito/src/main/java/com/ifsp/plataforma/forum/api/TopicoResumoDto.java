package com.ifsp.plataforma.forum.api;

/**
 * DTO publico exposto pelo modulo Forum para outros Bounded Contexts.
 */
public record TopicoResumoDto(
        Long id,
        String titulo,
        Long autorId,
        String status,
        long totalRespostas
) {
}
