package com.ifsp.plataforma.gamificacao.internal.service;

import com.ifsp.plataforma.forum.api.ContribuicoesUsuarioDto;
import com.ifsp.plataforma.forum.api.ForumFacade;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Gamificacao CHAMA o Forum pela interface publica ForumFacade (sincrono, consulta).
 * Regra simples: topico = 5 pts, resposta = 2 pts, resposta aceita = 15 pts, voto = 1 pt.
 */
@Service
public class GamificacaoService {

    private final ForumFacade forumFacade;

    public GamificacaoService(ForumFacade forumFacade) {
        this.forumFacade = forumFacade;
    }

    public Map<String, Object> calcularPontuacao(Long usuarioId) {
        ContribuicoesUsuarioDto c = forumFacade.buscarContribuicoesDoUsuario(usuarioId);
        long pontos = c.topicosCriados() * 5 + c.respostasEnviadas() * 2
                + c.respostasAceitas() * 15 + c.votosRecebidos();
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("usuarioId", usuarioId);
        r.put("pontos", pontos);
        r.put("nivel", pontos >= 100 ? "OURO" : pontos >= 30 ? "PRATA" : "BRONZE");
        r.put("contribuicoesForum", c);
        return r;
    }
}
