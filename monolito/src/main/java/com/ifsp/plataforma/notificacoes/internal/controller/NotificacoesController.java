package com.ifsp.plataforma.notificacoes.internal.controller;

import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import com.ifsp.plataforma.notificacoes.internal.service.SeguimentoService;
import com.ifsp.plataforma.seguranca.UsuarioAutenticado;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller do modulo Seguimento e Notificacao.
 * Seguir / feed / notificar -> chamam o Forum de verdade via ForumFacade.
 * /usuarios/{id}/alertas -> DUMMY.
 */
@RestController
@RequestMapping("/api/notificacoes")
public class NotificacoesController {

    private final SeguimentoService service;

    public NotificacoesController(SeguimentoService service) {
        this.service = service;
    }

    @PostMapping({"/usuarios/{usuarioId}/seguindo/{topicoId}",
            "/usuarios/{usuarioId}/topicos/{topicoId}/seguimento"})
    public ResponseEntity<Map<String, Object>> seguir(@PathVariable Long usuarioId, @PathVariable Long topicoId,
                                                      Principal principal) {
        UsuarioAutenticado.exigirProprioUsuario(usuarioId, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.seguir(usuarioId, topicoId));
    }

    @PutMapping("/usuarios/{usuarioId}/topicos/{topicoId}/seguimento")
    public ResponseEntity<Map<String, Object>> seguirLegado(@PathVariable Long usuarioId, @PathVariable Long topicoId,
                                                            Principal principal) {
        UsuarioAutenticado.exigirProprioUsuario(usuarioId, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.seguir(usuarioId, topicoId));
    }

    @DeleteMapping({"/usuarios/{usuarioId}/seguindo/{topicoId}",
            "/usuarios/{usuarioId}/topicos/{topicoId}/seguimento"})
    public ResponseEntity<Void> deixarDeSeguir(@PathVariable Long usuarioId, @PathVariable Long topicoId,
                                               Principal principal) {
        UsuarioAutenticado.exigirProprioUsuario(usuarioId, principal);
        service.deixarDeSeguir(usuarioId, topicoId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usuarios/{usuarioId}/feed")
    public List<TopicoResumoDto> feed(@PathVariable Long usuarioId, Principal principal) {
        UsuarioAutenticado.exigirProprioUsuario(usuarioId, principal);
        return service.feed(usuarioId);
    }

    @PostMapping("/topicos/{topicoId}/notificar")
    public Map<String, Object> notificar(@PathVariable Long topicoId,
                                         @RequestParam(required = false) String mensagem, Principal principal) {
        UsuarioAutenticado.exigirId(principal);
        return service.notificarParticipantes(topicoId, mensagem);
    }

    @GetMapping("/usuarios/{usuarioId}/alertas")
    public List<Map<String, Object>> alertas(@PathVariable Long usuarioId, Principal principal) {
        UsuarioAutenticado.exigirProprioUsuario(usuarioId, principal);
        return List.of(Map.of("id", 1, "texto", "Alerta de exemplo (dummy)", "lido", false));
    }
}
