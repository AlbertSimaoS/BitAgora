package com.ifsp.plataforma.suporte.internal.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller inicial (dummy) do modulo Suporte (M6).
 */
@RestController
@RequestMapping("/api/suporte")
public class SuporteController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("modulo", "suporte", "tipo", "dummy");
    }
}
