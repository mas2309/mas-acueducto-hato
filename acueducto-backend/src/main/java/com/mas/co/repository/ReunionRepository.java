package com.mas.co.repository;

import com.mas.co.entity.Reunion;
import com.mas.co.entity.enums.EstadoReunion;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repositorio de reuniones. */
public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    Page<Reunion> findAllByOrderByFechaDescIdDesc(Pageable pageable);

    List<Reunion> findByEstadoOrderByFechaDescIdDesc(EstadoReunion estado);

    /**
     * La reunión bloqueada hasta el fin de la transacción: registrar asistencia, cerrar y liquidar no se cruzan.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Reunion r WHERE r.id = :id")
    Optional<Reunion> findByIdParaActualizar(@Param("id") Long id);
}
