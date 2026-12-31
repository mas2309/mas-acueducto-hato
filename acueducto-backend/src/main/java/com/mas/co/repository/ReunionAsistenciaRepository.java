package com.mas.co.repository;

import com.mas.co.entity.ReunionAsistencia;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de asistencias y excusas de las reuniones. */
public interface ReunionAsistenciaRepository extends JpaRepository<ReunionAsistencia, Long> {

    List<ReunionAsistencia> findByReunionIdOrderByUsuarioNombreAscIdAsc(Long reunionId);

    Optional<ReunionAsistencia> findByReunionIdAndUsuarioId(Long reunionId, Long usuarioId);

    Optional<ReunionAsistencia> findByIdAndReunionId(Long id, Long reunionId);
}
