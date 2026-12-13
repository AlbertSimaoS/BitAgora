package com.ifsp.plataforma.forum.internal.controller;

import com.ifsp.plataforma.forum.api.ContribuicoesUsuarioDto;
import com.ifsp.plataforma.forum.api.ForumFacade;
import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import com.ifsp.plataforma.forum.internal.exception.ForumExceptions.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints de integracao que expoem, via HTTP, os metodos da ForumFacade.
 * Serao consumidos pelo ForumHttpClient do monolito (Notificacao e Gamificacao).
 */
@RestController
@RequestMapping("/api/v1/forum")
public class ForumInternoController {

    private final ForumFacade facade;

    public ForumInternoController(ForumFacade facade) {
        this.facade = facade;
    }

    @GetMapping("/topicos/{id}/resumo")
    public TopicoResumoDto resumo(@PathVariable Long id) {
        return facade.buscarResumoTopico(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Topico " + id + " nao encontrado"));
    }

    @GetMapping("/topicos/{id}/participantes")
    public List<Long> participantes(@PathVariable Long id) {
        return facade.listarParticipantesDoTopico(id);
    }

    @GetMapping("/usuarios/{id}/contribuicoes")
    public ContribuicoesUsuarioDto contribuicoes(@PathVariable Long id) {
        return facade.buscarContribuicoesDoUsuario(id);
    }
}
