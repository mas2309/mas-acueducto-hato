package com.mas.co.repository;

import com.mas.co.entity.ReunionMulta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de las multas por inasistencia. */
public interface ReunionMultaRepository extends JpaRepository<ReunionMulta, Long> {

    List<ReunionMulta> findByReunionIdOrderByUsuarioNombreAscIdAsc(Long reunionId);

    long countByReunionId(Long reunionId);
}
