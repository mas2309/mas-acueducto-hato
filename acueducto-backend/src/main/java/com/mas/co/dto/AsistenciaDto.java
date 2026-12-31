package com.mas.co.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Asistencia o excusa de un usuario en una reunión. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsistenciaDto {

    private Long id;
    private Long usuarioId;
    private String usuarioNombre;
    /** ASISTIO o EXCUSA. */
    private String tipo;
    /** QR o MANUAL. */
    private String metodo;
    /** WEB o APP. */
    private String canal;
    private String observacion;
    /** PENDIENTE, APROBADA o RECHAZADA. Nulo si asistió. */
    private String estadoExcusa;
    private String notaRevision;
    private String registradaPor;
    private LocalDateTime fechaRegistro;
}
