package com.ifsp.plataforma.gamificacao.internal.controller;

import com.ifsp.plataforma.forum.api.ForumFacade;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller inicial do modulo Gamificacao.
 * Exemplo de fronteira (P11/M4/M5): injeta apenas ForumFacade (forum.api),
 * sem acesso direto a classes de forum.internal.
 */
@RestController
@RequestMapping("/api/gamificacao")
public class GamificacaoController {

    private final ForumFacade forumFacade;

    public GamificacaoController(ForumFacade forumFacade) {
        this.forumFacade = forumFacade;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "modulo", "gamificacao",
                "forumConectado", forumFacade != null
        );
    }
}
