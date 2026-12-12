package com.ifsp.plataforma.moderacao.internal.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller DUMMY do modulo Moderacao (dados fixos, sem persistencia).
 */
@RestController
@RequestMapping("/api/moderacao")
public class ModeracaoController {

    @PostMapping("/denuncias")
    public ResponseEntity<Map<String, Object>> denunciar(@RequestBody Map<String, Object> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", 1, "status", "PENDENTE", "dados", body));
    }

    @GetMapping("/denuncias")
    public List<Map<String, Object>> listar() {
        return List.of(Map.of("id", 1, "conteudoId", 10, "tipo", "RESPOSTA", "status", "PENDENTE"));
    }
}
