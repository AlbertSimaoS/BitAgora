package com.ifsp.plataforma.forum.internal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * DTOs de entrada/saida dos endpoints REST do Forum (contrato HTTP).
 */
public final class ForumDtos {

    private ForumDtos() {
    }

    public record CriarTopicoRequest(
            @NotBlank @Size(max = 150) String titulo,
            @NotBlank @Size(max = 5000) String conteudo,
            @Size(max = 60) String categoria) {
    }

    public record AtualizarTopicoRequest(
            @NotBlank @Size(max = 150) String titulo,
            @NotBlank @Size(max = 5000) String conteudo,
            @Size(max = 60) String categoria) {
    }

    public record TopicoResponse(
            Long id, String titulo, String conteudo, Long autorId, String categoria,
            String status, long totalRespostas, LocalDateTime criadoEm, LocalDateTime atualizadoEm) {
    }

    public record CriarRespostaRequest(
            @NotBlank @Size(max = 5000) String conteudo) {
    }

    public record VotoRequest(@NotNull Boolean positivo) {
    }

    public record RespostaResponse(
            Long id, Long topicoId, Long autorId, String conteudo,
            boolean aceita, int votos, LocalDateTime criadoEm) {
    }

    public record ErroResponse(int status, String erro, String mensagem, LocalDateTime timestamp) {
    }
}
