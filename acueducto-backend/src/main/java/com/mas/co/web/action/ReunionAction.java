package com.mas.co.web.action;

import com.mas.co.dto.AsistenciaDto;
import com.mas.co.dto.InasistenteDto;
import com.mas.co.dto.RegistroAsistenciaDto;
import com.mas.co.dto.ReunionDto;
import com.mas.co.dto.UsuarioDto;
import com.mas.co.entity.enums.CanalRegistro;
import com.mas.co.service.ReunionService;
import com.mas.co.service.UsuarioService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

/** Reuniones: programarlas, tomar lista con el lector de QR o a mano, resolver excusas y liquidar las multas. */
@Component("reunionAction")
@Scope("prototype")
public class ReunionAction extends BaseAction {

    @Autowired
    private ReunionService reunionService;

    @Autowired
    private UsuarioService usuarioService;

    private Long id;
    private ReunionDto reunion;
    private List<ReunionDto> reuniones;
    private List<AsistenciaDto> asistencias;
    private List<InasistenteDto> inasistentes;
    private List<UsuarioDto> usuariosSinAsistencia;

    // Formulario de la reunión. La fecha y la multa llegan como texto: Struts las convertiría según el idioma
    private String titulo;
    private String fecha;
    private String valorMulta;
    private Integer porcentajeQuorum = 50;

    // Llamado a lista y cierre
    private String codigo;
    private Long usuarioId;
    private String observacion;
    private Long asistenciaId;
    private boolean aprobada;
    private String motivo;
    private boolean confirmarSinQuorum;

    private int page = 0;
    private int size = 10;
    private int totalPages;
    private long totalElements;

    public String listar() {
        Page<ReunionDto> resultado = reunionService.obtenerReuniones(PageRequest.of(page, size));
        reuniones = resultado.getContent();
        totalPages = resultado.getTotalPages();
        totalElements = resultado.getTotalElements();
        return SUCCESS;
    }

    public String formulario() {
        return SUCCESS;
    }

    public String guardar() {
        try {
            id = reunionService.programar(ReunionDto.builder()
                    .titulo(titulo)
                    .fecha(parsearFecha(fecha))
                    .valorMulta(parsearMulta(valorMulta))
                    .porcentajeQuorum(porcentajeQuorum)
                    .build()).getId();
            flashExito("Reunión programada. Abra el llamado a lista el día de la reunión.");
        } catch (Exception e) {
            flashError(e.getMessage());
            return INPUT;
        }
        return SUCCESS;
    }

    public String detalle() {
        try {
            reunion = reunionService.obtenerReunion(id);
            asistencias = reunionService.obtenerAsistencias(id);
            inasistentes = reunionService.obtenerInasistentes(id);
            Set<Long> asistieron = asistencias.stream()
                    .filter(asistencia -> "ASISTIO".equals(asistencia.getTipo()))
                    .map(AsistenciaDto::getUsuarioId)
                    .collect(Collectors.toSet());
            usuariosSinAsistencia = usuarioService.obtenerUsuariosActivos().stream()
                    .filter(usuario -> !asistieron.contains(usuario.getId()))
                    .toList();
        } catch (Exception e) {
            flashError(e.getMessage());
            return ERROR;
        }
        return SUCCESS;
    }

    public String abrir() {
        return ejecutar(() -> {
            reunionService.abrir(id);
            return "Llamado a lista abierto. Ya se puede registrar la asistencia.";
        });
    }

    public String cerrar() {
        return ejecutar(() -> {
            ReunionDto cerrada = reunionService.cerrar(id);
            return "Llamado a lista cerrado. " + (cerrada.isHayQuorum() ? "Hubo quórum" : "No hubo quórum") + ": "
                    + cerrada.getAsistentes() + " de " + cerrada.getConvocados() + " convocados.";
        });
    }

    public String cancelar() {
        return ejecutar(() -> {
            reunionService.cancelar(id, motivo);
            return "Reunión cancelada. No se generan multas.";
        });
    }

    public String liquidar() {
        return ejecutar(() -> "Reunión liquidada. Multas programadas para la próxima factura: "
                + reunionService.liquidar(id, confirmarSinQuorum).getMultados() + ".");
    }

    public String registrarQr() {
        return ejecutar(() -> mensaje(reunionService.registrarPorQr(id, codigo, CanalRegistro.WEB)));
    }

    public String registrarManual() {
        return ejecutar(() -> mensaje(
                reunionService.registrarManual(id, usuarioId, observacion, CanalRegistro.WEB)));
    }

    public String registrarExcusa() {
        return ejecutar(() -> "Excusa registrada, pendiente de aprobación: "
                + reunionService.registrarExcusa(id, usuarioId, observacion, CanalRegistro.WEB).getUsuarioNombre());
    }

    public String revisarExcusa() {
        return ejecutar(() -> {
            AsistenciaDto excusa = reunionService.revisarExcusa(id, asistenciaId, aprobada, null);
            return "Excusa " + (aprobada ? "aprobada: " : "rechazada: ") + excusa.getUsuarioNombre();
        });
    }

    /** Ejecuta la operación y deja su mensaje, o el del error, para mostrarlo en el detalle. */
    private String ejecutar(Supplier<String> operacion) {
        try {
            flashExito(operacion.get());
        } catch (Exception e) {
            flashError(e.getMessage());
        }
        return SUCCESS;
    }

    private static String mensaje(RegistroAsistenciaDto registro) {
        String nombre = registro.asistencia().getUsuarioNombre();
        return registro.yaRegistrado() ? nombre + " ya estaba registrado." : "Asistencia registrada: " + nombre;
    }

    private static LocalDate parsearFecha(String texto) {
        try {
            return texto == null || texto.isBlank() ? null : LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha de la reunión no es válida");
        }
    }

    private static Double parsearMulta(String texto) {
        try {
            return LecturaAction.parsearMonto(texto);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("El valor de la multa no es válido: " + texto);
        }
    }

    // Getters y Setters

    public ReunionDto getReunion() {
        return reunion;
    }

    public List<ReunionDto> getReuniones() {
        return reuniones;
    }

    public List<AsistenciaDto> getAsistencias() {
        return asistencias;
    }

    public List<InasistenteDto> getInasistentes() {
        return inasistentes;
    }

    public List<UsuarioDto> getUsuariosSinAsistencia() {
        return usuariosSinAsistencia;
    }

    public Long getId() {
        return id;
    }

    @StrutsParameter
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    @StrutsParameter
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getFecha() {
        return fecha;
    }

    @StrutsParameter
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getValorMulta() {
        return valorMulta;
    }

    @StrutsParameter
    public void setValorMulta(String valorMulta) {
        this.valorMulta = valorMulta;
    }

    public Integer getPorcentajeQuorum() {
        return porcentajeQuorum;
    }

    @StrutsParameter
    public void setPorcentajeQuorum(Integer porcentajeQuorum) {
        this.porcentajeQuorum = porcentajeQuorum;
    }

    @StrutsParameter
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    @StrutsParameter
    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    @StrutsParameter
    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    @StrutsParameter
    public void setAsistenciaId(Long asistenciaId) {
        this.asistenciaId = asistenciaId;
    }

    @StrutsParameter
    public void setAprobada(boolean aprobada) {
        this.aprobada = aprobada;
    }

    @StrutsParameter
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    @StrutsParameter
    public void setConfirmarSinQuorum(boolean confirmarSinQuorum) {
        this.confirmarSinQuorum = confirmarSinQuorum;
    }

    public int getPage() {
        return page;
    }

    @StrutsParameter
    public void setPage(int page) {
        this.page = page;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public long getTotalElements() {
        return totalElements;
    }
}
