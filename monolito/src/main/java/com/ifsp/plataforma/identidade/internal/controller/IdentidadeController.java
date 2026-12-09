package com.ifsp.plataforma.identidade.internal.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller inicial (dummy) do modulo Identidade (M6).
 */
@RestController
@RequestMapping("/api/identidade")
public class IdentidadeController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("modulo", "identidade", "tipo", "dummy");
    }
}
