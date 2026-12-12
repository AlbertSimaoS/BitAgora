package com.ifsp.plataforma.forum.internal.service;

import com.ifsp.plataforma.forum.api.ContribuicoesUsuarioDto;
import com.ifsp.plataforma.forum.api.ForumFacade;
import com.ifsp.plataforma.forum.api.TopicoResumoDto;
import com.ifsp.plataforma.forum.internal.domain.Resposta;
import com.ifsp.plataforma.forum.internal.domain.Topico;
import com.ifsp.plataforma.forum.internal.domain.Voto;
import com.ifsp.plataforma.forum.internal.dto.ForumDtos.*;
import com.ifsp.plataforma.forum.internal.exception.ForumExceptions.*;
import com.ifsp.plataforma.forum.internal.repository.RespostaRepository;
import com.ifsp.plataforma.forum.internal.repository.TopicoRepository;
import com.ifsp.plataforma.forum.internal.repository.VotoRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Camada de servico (regras de negocio) do Forum.
 * Implementa tambem a fachada publica ForumFacade usada pelos outros modulos.
 */
@Service
@Transactional
public class ForumServiceImpl implements ForumFacade {

    private final TopicoRepository topicoRepository;
    private final RespostaRepository respostaRepository;
    private final VotoRepository votoRepository;

    public ForumServiceImpl(TopicoRepository topicoRepository, RespostaRepository respostaRepository,
                            VotoRepository votoRepository) {
        this.topicoRepository = topicoRepository;
        this.respostaRepository = respostaRepository;
        this.votoRepository = votoRepository;
    }

    // ===================== Topicos =====================

    public TopicoResponse criarTopico(CriarTopicoRequest req, Long autorId) {
        Topico t = topicoRepository.save(new Topico(req.titulo().trim(), req.conteudo(), autorId, req.categoria()));
        return toResponse(t);
    }

    @Transactional(readOnly = true)
    public List<TopicoResponse> listarTopicos(String categoria, Long autorId) {
        boolean filtrarCategoria = categoria != null && !categoria.isBlank();
        List<Topico> topicos = filtrarCategoria
                ? (autorId == null ? topicoRepository.findByCategoriaIgnoreCaseOrderByCriadoEmDesc(categoria)
                : topicoRepository.findByAutorIdAndCategoriaIgnoreCaseOrderByCriadoEmDesc(autorId, categoria))
                : (autorId == null ? topicoRepository.findAllByOrderByCriadoEmDesc()
                : topicoRepository.findByAutorIdOrderByCriadoEmDesc(autorId));
        return topicos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TopicoResponse buscarTopico(Long id) {
        return toResponse(getTopico(id));
    }

    public TopicoResponse atualizarTopico(Long id, AtualizarTopicoRequest req, Long autorId) {
        Topico t = getTopico(id);
        exigirAutor(t, autorId);
        if (!t.isAberto()) {
            throw new RegraNegocioException("Topico fechado nao pode ser editado");
        }
        t.editar(req.titulo().trim(), req.conteudo(), req.categoria());
        return toResponse(t);
    }

    public void excluirTopico(Long id, Long autorId) {
        Topico t = getTopico(id);
        exigirAutor(t, autorId);
        List<Long> respostaIds = respostaRepository.findByTopicoIdOrderByCriadoEmAsc(id).stream()
                .map(Resposta::getId).toList();
        if (!respostaIds.isEmpty()) votoRepository.deleteByRespostaIdIn(respostaIds);
        respostaRepository.deleteByTopicoId(id);
        topicoRepository.delete(t);
    }

    public TopicoResponse fecharTopico(Long id, Long autorId) {
        Topico t = getTopico(id);
        exigirAutor(t, autorId);
        if (!t.isAberto()) {
            throw new RegraNegocioException("Topico ja esta fechado");
        }
        t.fechar();
        return toResponse(t);
    }

    // ===================== Respostas =====================

    public RespostaResponse responder(Long topicoId, CriarRespostaRequest req, Long autorId) {
        Topico t = getTopico(topicoId);
        if (!t.isAberto()) {
            throw new RegraNegocioException("Nao e possivel responder um topico fechado");
        }
        Resposta r = respostaRepository.save(new Resposta(topicoId, autorId, req.conteudo()));
        return toResponse(r);
    }

    @Transactional(readOnly = true)
    public List<RespostaResponse> listarRespostas(Long topicoId) {
        getTopico(topicoId);
        return respostaRepository.findByTopicoIdOrderByCriadoEmAsc(topicoId).stream().map(this::toResponse).toList();
    }

    public RespostaResponse aceitarResposta(Long topicoId, Long respostaId, Long autorId) {
        Topico t = getTopico(topicoId);
        exigirAutor(t, autorId);
        Resposta r = getResposta(respostaId);
        if (!r.getTopicoId().equals(topicoId)) {
            throw new RegraNegocioException("Resposta nao pertence ao topico informado");
        }
        // Apenas uma resposta aceita por topico
        respostaRepository.findByTopicoIdOrderByCriadoEmAsc(topicoId).forEach(Resposta::desmarcarAceita);
        r.aceitar();
        return toResponse(r);
    }

    public RespostaResponse votar(Long respostaId, Long usuarioId, VotoRequest req) {
        Resposta r = getResposta(respostaId);
        if (r.getAutorId().equals(usuarioId)) {
            throw new RegraNegocioException("Usuario nao pode votar na propria resposta");
        }
        Voto voto = votoRepository.findByRespostaIdAndUsuarioId(respostaId, usuarioId).orElse(null);
        if (voto == null) {
            votoRepository.save(new Voto(respostaId, usuarioId, req.positivo()));
            r.ajustarVotos(req.positivo() ? 1 : -1);
        } else if (voto.isPositivo() != req.positivo()) {
            int delta = req.positivo() ? 2 : -2;
            voto.alterar(req.positivo());
            r.ajustarVotos(delta);
        }
        return toResponse(respostaRepository.save(r));
    }

    // ===================== ForumFacade (interface publica) =====================

    @Override
    @Transactional(readOnly = true)
    public Optional<TopicoResumoDto> buscarResumoTopico(Long topicoId) {
        return topicoRepository.findById(topicoId).map(t -> new TopicoResumoDto(
                t.getId(), t.getTitulo(), t.getAutorId(), t.getStatus().name(),
                respostaRepository.countByTopicoId(t.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> listarParticipantesDoTopico(Long topicoId) {
        Topico t = getTopico(topicoId);
        Set<Long> ids = new LinkedHashSet<>();
        ids.add(t.getAutorId());
        ids.addAll(respostaRepository.autoresDoTopico(topicoId));
        return List.copyOf(ids);
    }

    @Override
    @Transactional(readOnly = true)
    public ContribuicoesUsuarioDto buscarContribuicoesDoUsuario(Long usuarioId) {
        return new ContribuicoesUsuarioDto(
                usuarioId,
                topicoRepository.countByAutorId(usuarioId),
                respostaRepository.countByAutorId(usuarioId),
                respostaRepository.countByAutorIdAndAceitaTrue(usuarioId),
                respostaRepository.somarVotosDoAutor(usuarioId));
    }

    // ===================== auxiliares =====================

    private Topico getTopico(Long id) {
        return topicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Topico " + id + " nao encontrado"));
    }

    private Resposta getResposta(Long id) {
        return respostaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Resposta " + id + " nao encontrada"));
    }

    private void exigirAutor(Topico t, Long autorId) {
        if (autorId == null || !t.getAutorId().equals(autorId)) {
            throw new AcessoNegadoException("Apenas o autor do topico pode realizar esta operacao");
        }
    }

    private TopicoResponse toResponse(Topico t) {
        long total = t.getId() == null ? 0 : respostaRepository.countByTopicoId(t.getId());
        return new TopicoResponse(t.getId(), t.getTitulo(), t.getConteudo(), t.getAutorId(), t.getCategoria(),
                t.getStatus().name(), total, t.getCriadoEm(), t.getAtualizadoEm());
    }

    private RespostaResponse toResponse(Resposta r) {
        return new RespostaResponse(r.getId(), r.getTopicoId(), r.getAutorId(), r.getConteudo(),
                r.isAceita(), r.getVotos(), r.getCriadoEm());
    }
}
