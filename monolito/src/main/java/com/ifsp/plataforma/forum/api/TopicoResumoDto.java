package com.ifsp.plataforma.forum.api;

public record TopicoResumoDto(
        Long id,
        String titulo,
        Long autorId,
        String status,
        long totalRespostas
) {
}
