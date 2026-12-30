package com.mas.co.dto;

import com.mas.co.entity.enums.CanalRegistro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Peticiones de la API de reuniones. El canal es WEB si no se indica. */
public final class ReunionRequests {

    private ReunionRequests() {
    }

    /** @param codigo lo que leyó la cámara o el lector: el enlace del portal o solo el token */
    public record Escaneo(@NotBlank @Size(max = 500) String codigo, CanalRegistro canal) {
    }

    public record AsistenciaManual(@NotNull Long usuarioId, @NotBlank @Size(max = 500) String observacion,
                                   CanalRegistro canal) {
    }

    public record Excusa(@NotNull Long usuarioId, @NotBlank @Size(max = 500) String motivo, CanalRegistro canal) {
    }

    public record RevisionExcusa(@NotNull Boolean aprobada, @Size(max = 500) String nota) {
    }

    public record Cancelacion(@NotBlank @Size(max = 500) String motivo) {
    }
}
