package com.ifsp.plataforma.forum.internal.controller;

import com.ifsp.plataforma.forum.internal.dto.ForumDtos.*;
import com.ifsp.plataforma.forum.internal.service.ForumServiceImpl;
import jakarta.validation.Valid;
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

    @PostMapping("/topicos")
    public ResponseEntity<TopicoResponse> criarTopico(@Valid @RequestBody CriarTopicoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarTopico(req));
    }

    @GetMapping("/topicos")
    public List<TopicoResponse> listarTopicos(@RequestParam(required = false) String categoria) {
        return service.listarTopicos(categoria);
    }

    @GetMapping("/topicos/{id}")
    public TopicoResponse buscarTopico(@PathVariable Long id) {
        return service.buscarTopico(id);
    }

    @PutMapping("/topicos/{id}")
    public TopicoResponse atualizarTopico(@PathVariable Long id, @Valid @RequestBody AtualizarTopicoRequest req) {
        return service.atualizarTopico(id, req);
    }

    @DeleteMapping("/topicos/{id}")
    public ResponseEntity<Void> excluirTopico(@PathVariable Long id, @RequestParam Long autorId) {
        service.excluirTopico(id, autorId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/topicos/{id}/fechar")
    public TopicoResponse fecharTopico(@PathVariable Long id, @Valid @RequestBody FecharTopicoRequest req) {
        return service.fecharTopico(id, req.autorId());
    }

    @PostMapping("/topicos/{id}/respostas")
    public ResponseEntity<RespostaResponse> responder(@PathVariable Long id, @Valid @RequestBody CriarRespostaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.responder(id, req));
    }

    @GetMapping("/topicos/{id}/respostas")
    public List<RespostaResponse> listarRespostas(@PathVariable Long id) {
        return service.listarRespostas(id);
    }

    @PatchMapping("/topicos/{id}/respostas/{respostaId}/aceitar")
    public RespostaResponse aceitarResposta(@PathVariable Long id, @PathVariable Long respostaId,
                                            @Valid @RequestBody AceitarRespostaRequest req) {
        return service.aceitarResposta(id, respostaId, req.autorId());
    }

    @PostMapping("/respostas/{respostaId}/votos")
    public RespostaResponse votar(@PathVariable Long respostaId, @Valid @RequestBody VotoRequest req) {
        return service.votar(respostaId, req);
    }
}
