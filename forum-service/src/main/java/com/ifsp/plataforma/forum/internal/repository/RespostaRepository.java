package com.ifsp.plataforma.forum.internal.repository;

import com.ifsp.plataforma.forum.internal.domain.Resposta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RespostaRepository extends JpaRepository<Resposta, Long> {

    List<Resposta> findByTopicoIdOrderByCriadoEmAsc(Long topicoId);

    long countByTopicoId(Long topicoId);

    long countByAutorId(Long autorId);

    long countByAutorIdAndAceitaTrue(Long autorId);

    @Query("select coalesce(sum(r.votos), 0) from Resposta r where r.autorId = :autorId")
    long somarVotosDoAutor(Long autorId);

    @Query("select distinct r.autorId from Resposta r where r.topicoId = :topicoId")
    List<Long> autoresDoTopico(Long topicoId);

    void deleteByTopicoId(Long topicoId);
}
