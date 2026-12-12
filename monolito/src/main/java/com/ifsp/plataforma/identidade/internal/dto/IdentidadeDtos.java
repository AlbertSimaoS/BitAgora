package com.ifsp.plataforma.identidade.internal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class IdentidadeDtos {

    private IdentidadeDtos() {
    }

    public record CadastroRequest(
            @NotBlank @Size(max = 80) String nome,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 128) String senha) {
    }

    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 128) String senha) {
    }

    public record UsuarioResponse(Long id, String nome, String email) {
    }

    public record LoginResponse(String tokenType, String accessToken, long expiresInSeconds,
                                UsuarioResponse usuario) {
    }
}
