package com.ifsp.plataforma.seguranca;

import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Extrai o ID da identidade autenticada instalada pelo container ou pelo módulo de autenticação. */
public final class UsuarioAutenticado {

    private UsuarioAutenticado() {
    }

    public static Long exigirId(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação obrigatória.");
        }
        try {
            long id = Long.parseLong(principal.getName());
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identidade autenticada inválida.");
        }
    }

    public static Long exigirProprioUsuario(Long usuarioDaRota, Principal principal) {
        Long usuarioAutenticado = exigirId(principal);
        if (!usuarioAutenticado.equals(usuarioDaRota)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A operação só pode ser feita pelo próprio usuário.");
        }
        return usuarioAutenticado;
    }
}
