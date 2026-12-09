package com.ifsp.plataforma.forum.internal.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST do Bounded Context Forum.
 * TODO (M2/M3): implementar os endpoints completos definidos no contrato da API (P10).
 */
@RestController
@RequestMapping("/api/forum")
public class ForumController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("modulo", "forum", "status", "estrutura-inicial");
    }
}
