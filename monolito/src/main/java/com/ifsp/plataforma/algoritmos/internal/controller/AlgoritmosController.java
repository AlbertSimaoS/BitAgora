package com.ifsp.plataforma.algoritmos.internal.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller inicial (dummy) do modulo Algoritmos (M6).
 */
@RestController
@RequestMapping("/api/algoritmos")
public class AlgoritmosController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("modulo", "algoritmos", "tipo", "dummy");
    }
}
