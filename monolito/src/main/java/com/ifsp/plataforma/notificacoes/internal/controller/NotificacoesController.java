package com.ifsp.plataforma.notificacoes.internal.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller inicial (dummy) do modulo Notificacoes (M6).
 */
@RestController
@RequestMapping("/api/notificacoes")
public class NotificacoesController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("modulo", "notificacoes", "tipo", "dummy");
    }
}
