package com.ifsp.plataforma.gamificacao.internal.controller;

import com.ifsp.plataforma.gamificacao.internal.service.GamificacaoService;
import com.ifsp.plataforma.gamificacao.internal.dto.EventoForumRequest;
import com.ifsp.plataforma.gamificacao.internal.dto.PontuacaoForumDto;
import com.ifsp.plataforma.seguranca.UsuarioAutenticado;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

/**
 * Controller do modulo Gamificacao.
 * /usuarios/{id}/pontos -> fluxo REAL que consome o Forum via ForumFacade.
 * /ranking e /insignias -> DUMMY (dados fixos).
 */
@RestController
@RequestMapping("/api/gamificacao")
public class GamificacaoController {

    private final GamificacaoService service;

    public GamificacaoController(GamificacaoService service) {
        this.service = service;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of("modulo", "gamificacao", "tipo", "dummy", "integracaoForum", "ativa");
    }

    @GetMapping("/usuarios/{usuarioId}/pontos")
    public Map<String, Object> pontos(@PathVariable Long usuarioId, Principal principal) {
        UsuarioAutenticado.exigirProprioUsuario(usuarioId, principal);
        return service.calcularPontuacao(usuarioId);
    }

    @PostMapping("/eventos-forum")
    public PontuacaoForumDto registrarEventoForum(@Valid @RequestBody EventoForumRequest request, Principal principal) {
        return service.registrarEvento(request, UsuarioAutenticado.exigirId(principal));
    }

    @GetMapping("/ranking")
    public List<Map<String, Object>> ranking() {
        return List.of(
                Map.of("posicao", 1, "usuarioId", 1, "pontos", 120),
                Map.of("posicao", 2, "usuarioId", 2, "pontos", 80));
    }

    @GetMapping("/usuarios/{usuarioId}/insignias")
    public List<Map<String, Object>> insignias(@PathVariable Long usuarioId, Principal principal) {
        UsuarioAutenticado.exigirProprioUsuario(usuarioId, principal);
        return List.of(Map.of("codigo", "PRIMEIRA_RESPOSTA", "descricao", "Respondeu pela primeira vez"));
    }
}
