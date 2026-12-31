package com.mas.co.dto;

/**
 * Resultado de registrar una asistencia.
 *
 * @param yaRegistrado el usuario ya figuraba como asistente: no se registró de nuevo
 */
public record RegistroAsistenciaDto(boolean yaRegistrado, AsistenciaDto asistencia) {
}
