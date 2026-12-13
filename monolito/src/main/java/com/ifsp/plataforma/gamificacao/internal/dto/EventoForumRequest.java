package com.ifsp.plataforma.gamificacao.internal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EventoForumRequest(
        @NotBlank String tipoEvento,
        @NotNull @Positive Long topicoId
) {
}
