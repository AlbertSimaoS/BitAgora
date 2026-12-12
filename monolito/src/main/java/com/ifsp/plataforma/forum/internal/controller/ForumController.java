package com.ifsp.plataforma.forum.internal.controller;

import com.ifsp.plataforma.forum.internal.dto.ForumDtos.*;
import com.ifsp.plataforma.forum.internal.service.ForumServiceImpl;
import com.ifsp.plataforma.seguranca.UsuarioAutenticado;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Camada de apresentacao (Controller REST) do Bounded Context Forum.
 */
@RestController
@RequestMapping("/api/forum")
public class ForumController {

    private final ForumServiceImpl service;

    public ForumController(ForumServiceImpl service) {
        this.service = service;
    }

    @GetMapping("/status")
    public java.util.Map<String, String> status() {
        return java.util.Map.of("modulo", "forum", "status", "implementado");
    }

    @PostMapping("/topicos")
    public ResponseEntity<TopicoResponse> criarTopico(@Valid @RequestBody CriarTopicoRequest req, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.criarTopico(req, UsuarioAutenticado.exigirId(principal)));
    }

    @GetMapping("/topicos")
    public List<TopicoResponse> listarTopicos(@RequestParam(required = false) String categoria,
                                              @RequestParam(required = false) Long autorId) {
        return service.listarTopicos(categoria, autorId);
    }

    @GetMapping("/topicos/{id}")
    public TopicoResponse buscarTopico(@PathVariable Long id) {
        return service.buscarTopico(id);
    }

    @PutMapping("/topicos/{id}")
    public TopicoResponse atualizarTopico(@PathVariable Long id, @Valid @RequestBody AtualizarTopicoRequest req,
                                          Principal principal) {
        return service.atualizarTopico(id, req, UsuarioAutenticado.exigirId(principal));
    }

    @DeleteMapping("/topicos/{id}")
    public ResponseEntity<Void> excluirTopico(@PathVariable Long id, Principal principal) {
        service.excluirTopico(id, UsuarioAutenticado.exigirId(principal));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/topicos/{id}/fechar")
    public TopicoResponse fecharTopico(@PathVariable Long id, Principal principal) {
        return service.fecharTopico(id, UsuarioAutenticado.exigirId(principal));
    }

    @PostMapping("/topicos/{id}/respostas")
    public ResponseEntity<RespostaResponse> responder(@PathVariable Long id, @Valid @RequestBody CriarRespostaRequest req,
                                                      Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.responder(id, req, UsuarioAutenticado.exigirId(principal)));
    }

    @GetMapping("/topicos/{id}/respostas")
    public List<RespostaResponse> listarRespostas(@PathVariable Long id) {
        return service.listarRespostas(id);
    }

    @PatchMapping("/topicos/{id}/respostas/{respostaId}/aceitar")
    public RespostaResponse aceitarResposta(@PathVariable Long id, @PathVariable Long respostaId, Principal principal) {
        return service.aceitarResposta(id, respostaId, UsuarioAutenticado.exigirId(principal));
    }

    @PostMapping("/respostas/{respostaId}/votos")
    public RespostaResponse votar(@PathVariable Long respostaId, @Valid @RequestBody VotoRequest req, Principal principal) {
        return service.votar(respostaId, UsuarioAutenticado.exigirId(principal), req);
    }
}