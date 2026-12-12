package com.ifsp.plataforma.gamificacao.internal.service;

import com.ifsp.plataforma.forum.api.ContribuicoesUsuarioDto;
import com.ifsp.plataforma.forum.api.ForumFacade;
import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import com.ifsp.plataforma.gamificacao.internal.dto.EventoForumRequest;
import com.ifsp.plataforma.gamificacao.internal.dto.PontuacaoForumDto;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Gamificacao CHAMA o Forum pela interface publica ForumFacade (sincrono, consulta).
 * Regra simples: topico = 5 pts, resposta = 2 pts, resposta aceita = 15 pts, voto = 1 pt.
 */
@Service
public class GamificacaoService {

    private static final Map<String, Integer> PONTOS_POR_EVENTO = Map.of(
            "TOPICO_CRIADO", 10,
            "RESPOSTA_PUBLICADA", 5,
            "RESPOSTA_ACEITA", 15);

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

    public PontuacaoForumDto registrarEvento(EventoForumRequest request, Long usuarioId) {
        String tipoEvento = request.tipoEvento().trim().toUpperCase();
        Integer pontos = PONTOS_POR_EVENTO.get(tipoEvento);
        if (pontos == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de evento do Fórum não reconhecido.");
        }
        TopicoResumoDto topico = forumFacade.buscarResumoTopico(request.topicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Tópico do Fórum não encontrado."));
        return new PontuacaoForumDto(usuarioId, topico.id(), topico.titulo(), tipoEvento, pontos);
    }
}
