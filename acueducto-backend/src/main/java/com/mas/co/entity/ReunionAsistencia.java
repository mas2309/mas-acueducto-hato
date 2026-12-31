package com.mas.co.entity;

import com.mas.co.entity.enums.CanalRegistro;
import com.mas.co.entity.enums.EstadoExcusa;
import com.mas.co.entity.enums.MetodoRegistro;
import com.mas.co.entity.enums.TipoAsistencia;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Lo que consta de un usuario en una reunión: asistió o presentó excusa. Hay uno por usuario y reunión. */
@Entity
@Table(name = "reunion_asistencias", schema = "acueducto",
        uniqueConstraints = @UniqueConstraint(name = "uk_reunion_asistencias_usuario",
                columnNames = {"reunion_id", "usuario_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReunionAsistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reunion_id", nullable = false)
    private Reunion reunion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /** Nombre del usuario el día de la reunión: el acta no cambia si después se corrige. */
    @Column(name = "usuario_nombre", nullable = false, length = 100)
    private String usuarioNombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoAsistencia tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo", nullable = false, length = 20)
    private MetodoRegistro metodo;

    @Enumerated(EnumType.STRING)
    @Column(name = "canal", nullable = false, length = 20)
    private CanalRegistro canal;

    @Column(name = "observacion", length = 500)
    private String observacion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_excusa", length = 20)
    private EstadoExcusa estadoExcusa;

    @Column(name = "revisada_por", length = 100)
    private String revisadaPor;

    @Column(name = "fecha_revision")
    private LocalDateTime fechaRevision;

    @Column(name = "nota_revision", length = 500)
    private String notaRevision;

    @Column(name = "registrada_por", length = 100)
    private String registradaPor;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    public boolean isAsistio() {
        return tipo == TipoAsistencia.ASISTIO;
    }

    /** No se multa: asistió o tiene la excusa aprobada. */
    public boolean eximeDeMulta() {
        return isAsistio() || estadoExcusa == EstadoExcusa.APROBADA;
    }
}
