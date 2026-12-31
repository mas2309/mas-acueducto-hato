package com.mas.co.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Reunión con las cifras de su llamado a lista. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Reunión con llamado a lista. Al crearla solo se usan título, fecha, multa y porcentaje de quórum")
public class ReunionDto {

    private Long id;

    @Schema(example = "Asamblea ordinaria", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titulo;

    @Schema(example = "2027-01-20", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fecha;

    @Schema(description = "Multa por inasistencia. Vacía o cero si no se multa", example = "20000")
    private Double valorMulta;

    @Schema(description = "Hay quórum si asiste más de este porcentaje de los convocados (0 a 99)", example = "50")
    private Integer porcentajeQuorum;

    @Schema(description = "PROGRAMADA, ABIERTA, CERRADA, LIQUIDADA o CANCELADA")
    private String estado;

    private String creadaPor;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaCierre;
    private LocalDateTime fechaLiquidacion;
    private String motivoCancelacion;

    @Schema(description = "Usuarios activos registrados hasta la fecha de la reunión")
    private int convocados;
    private int asistentes;
    @Schema(description = "Asistentes necesarios para que haya quórum")
    private int quorumRequerido;
    private boolean hayQuorum;

    private int excusasPendientes;
    private int excusasAprobadas;
    private int excusasRechazadas;
    @Schema(description = "Multas programadas al liquidar")
    private int multados;

    @JsonIgnore
    public String getMultaFormateada() {
        DecimalFormat formato =
                new DecimalFormat("$ #,##0", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-CO")));
        return formato.format(valorMulta == null ? 0 : valorMulta);
    }
}
