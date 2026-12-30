package com.mas.co.entity;

import com.mas.co.entity.enums.EstadoReunion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Reunión del acueducto con llamado a lista, quórum y multa por inasistencia. */
@Entity
@Table(name = "reuniones", schema = "acueducto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reunion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    /** Multa por inasistencia. Cero si la reunión no multa. */
    @Column(name = "valor_multa", nullable = false)
    private Double valorMulta;

    /** Hay quórum si asiste más de este porcentaje de los convocados: 50 es la mitad más uno. */
    @Column(name = "porcentaje_quorum", nullable = false)
    private Integer porcentajeQuorum;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoReunion estado;

    @Column(name = "creada_por", length = 100)
    private String creadaPor;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "abierta_por", length = 100)
    private String abiertaPor;

    @Column(name = "fecha_apertura")
    private LocalDateTime fechaApertura;

    @Column(name = "cerrada_por", length = 100)
    private String cerradaPor;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    /** Convocados al cerrar. Nulo mientras no se haya cerrado. */
    @Column(name = "convocados_cierre")
    private Integer convocadosCierre;

    @Column(name = "asistentes_cierre")
    private Integer asistentesCierre;

    @Column(name = "liquidada_por", length = 100)
    private String liquidadaPor;

    @Column(name = "fecha_liquidacion")
    private LocalDateTime fechaLiquidacion;

    @Column(name = "cancelada_por", length = 100)
    private String canceladaPor;

    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;

    @Column(name = "motivo_cancelacion", length = 500)
    private String motivoCancelacion;

    /** Asistentes necesarios para que haya quórum: más del porcentaje de los convocados. */
    public int quorumRequerido(int convocados) {
        return convocados * porcentajeQuorum / 100 + 1;
    }
}
