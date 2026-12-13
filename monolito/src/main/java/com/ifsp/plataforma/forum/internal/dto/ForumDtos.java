package com.ifsp.plataforma.forum.internal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class ForumDtos {

    private ForumDtos() {
    }

    public record CriarTopicoRequest(
            @NotBlank @Size(max = 150) String titulo,
            @NotBlank @Size(max = 5000) String conteudo,
            @NotNull Long autorId,
            @Size(max = 60) String categoria) {
    }

    public record AtualizarTopicoRequest(
            @NotBlank @Size(max = 150) String titulo,
            @NotBlank @Size(max = 5000) String conteudo,
            @NotNull Long autorId,
            @Size(max = 60) String categoria) {
    }

    public record FecharTopicoRequest(
            @NotNull Long autorId) {
    }

    public record TopicoResponse(
            Long id,
            String titulo,
            String conteudo,
            Long autorId,
            String categoria,
            String status,
            long totalRespostas,
            LocalDateTime criadoEm,
            LocalDateTime atualizadoEm) {
    }

    public record CriarRespostaRequest(
            @NotNull Long autorId,
            @NotBlank @Size(max = 5000) String conteudo) {
    }

    public record AceitarRespostaRequest(
            @NotNull Long autorId) {
    }

    public record VotoRequest(
            @NotNull Long usuarioId,
            @NotNull Boolean positivo) {
    }

    public record RespostaResponse(
            Long id,
            Long topicoId,
            Long autorId,
            String conteudo,
            boolean aceita,
            int votos,
            LocalDateTime criadoEm) {
    }

    public record ErroResponse(
            int status,
            String erro,
            String mensagem,
            LocalDateTime timestamp) {
    }
}
