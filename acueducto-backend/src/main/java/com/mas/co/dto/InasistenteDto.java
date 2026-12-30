package com.mas.co.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Usuario convocado que no asistió ni tiene excusa aprobada. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InasistenteDto {

    private Long usuarioId;
    private String usuarioNombre;
}
