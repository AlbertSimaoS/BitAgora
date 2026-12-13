package com.ifsp.plataforma.forum.internal.repository;

import com.ifsp.plataforma.forum.internal.domain.Voto;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VotoRepository extends JpaRepository<Voto, Long> {
    Optional<Voto> findByRespostaIdAndUsuarioId(Long respostaId, Long usuarioId);

    void deleteByRespostaIdIn(Collection<Long> respostaIds);
}
