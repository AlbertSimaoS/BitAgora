package com.ifsp.plataforma.forum.internal.repository;

import com.ifsp.plataforma.forum.internal.domain.Topico;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicoRepository extends JpaRepository<Topico, Long> {

    List<Topico> findByCategoriaIgnoreCaseOrderByCriadoEmDesc(String categoria);

    List<Topico> findByAutorIdOrderByCriadoEmDesc(Long autorId);

    List<Topico> findByAutorIdAndCategoriaIgnoreCaseOrderByCriadoEmDesc(Long autorId, String categoria);

    List<Topico> findAllByOrderByCriadoEmDesc();

    long countByAutorId(Long autorId);
}
