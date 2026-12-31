package com.mas.co.service;

import com.mas.co.dto.AsistenciaDto;
import com.mas.co.dto.InasistenteDto;
import com.mas.co.dto.RegistroAsistenciaDto;
import com.mas.co.dto.ReunionDto;
import com.mas.co.entity.enums.CanalRegistro;
import com.mas.co.entity.enums.EstadoReunion;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Reuniones con llamado a lista por QR, quórum y multa por inasistencia. */
public interface ReunionService {

    /** Programa la reunión con su multa (puede ser cero) y su porcentaje de quórum (50 si no se indica). */
    ReunionDto programar(ReunionDto reunionDto);

    /** De la más reciente a la más antigua. */
    Page<ReunionDto> obtenerReuniones(Pageable pageable);

    /** De la más reciente a la más antigua. La app consulta las abiertas. */
    List<ReunionDto> obtenerPorEstado(EstadoReunion estado);

    ReunionDto obtenerReunion(Long id);

    /** Habilita el llamado a lista. */
    ReunionDto abrir(Long id);

    /** Termina el llamado a lista y deja guardado el quórum. No se reabre. */
    ReunionDto cerrar(Long id);

    /** La reunión no fue válida: no genera multas. Solo antes de liquidarla. */
    ReunionDto cancelar(Long id, String motivo);

    /**
     * Programa la multa en la próxima factura de cada inasistente. Exige la reunión cerrada y sin excusas pendientes.
     *
     * @param confirmarSinQuorum obligatorio en {@code true} si la reunión no tuvo quórum
     */
    ReunionDto liquidar(Long id, boolean confirmarSinQuorum);

    /** Asistencia con el QR del recibo. Escanear dos veces no duplica: devuelve el registro que ya había. */
    RegistroAsistenciaDto registrarPorQr(Long id, String codigo, CanalRegistro canal);

    /** Asistencia sin el recibo: exige una observación. */
    RegistroAsistenciaDto registrarManual(Long id, Long usuarioId, String observacion, CanalRegistro canal);

    /** Excusa, pendiente de aprobación. Se recibe hasta antes de liquidar. */
    AsistenciaDto registrarExcusa(Long id, Long usuarioId, String motivo, CanalRegistro canal);

    /** Aprueba o rechaza una excusa. Se puede cambiar hasta antes de liquidar. */
    AsistenciaDto revisarExcusa(Long id, Long asistenciaId, boolean aprobada, String nota);

    List<AsistenciaDto> obtenerAsistencias(Long id);

    /**
     * Quienes se multarían si se liquidara ahora (una excusa pendiente cuenta como inasistencia). Ya liquidada con
     * multa, los multados.
     */
    List<InasistenteDto> obtenerInasistentes(Long id);
}
