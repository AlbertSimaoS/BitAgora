package com.ifsp.plataforma.gamificacao.internal.dto;

public record PontuacaoForumDto(
        Long usuarioId,
        Long topicoId,
        String tituloTopico,
        String tipoEvento,
        int pontos) {
}
