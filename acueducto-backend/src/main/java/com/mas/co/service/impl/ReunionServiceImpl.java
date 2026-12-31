package com.mas.co.service.impl;

import com.mas.co.dto.AsistenciaDto;
import com.mas.co.dto.InasistenteDto;
import com.mas.co.dto.RegistroAsistenciaDto;
import com.mas.co.dto.ReunionDto;
import com.mas.co.entity.Cuota;
import com.mas.co.entity.Reunion;
import com.mas.co.entity.ReunionAsistencia;
import com.mas.co.entity.ReunionMulta;
import com.mas.co.entity.Usuario;
import com.mas.co.entity.enums.CanalRegistro;
import com.mas.co.entity.enums.EstadoExcusa;
import com.mas.co.entity.enums.EstadoReunion;
import com.mas.co.entity.enums.MetodoRegistro;
import com.mas.co.entity.enums.TipoAsistencia;
import com.mas.co.exception.BusinessException;
import com.mas.co.exception.ValidationException;
import com.mas.co.repository.CuotaRepository;
import com.mas.co.repository.ReunionAsistenciaRepository;
import com.mas.co.repository.ReunionMultaRepository;
import com.mas.co.repository.ReunionRepository;
import com.mas.co.repository.UsuarioRepository;
import com.mas.co.service.ReunionService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implementación del servicio de reuniones. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReunionServiceImpl implements ReunionService {

    static final int QUORUM_POR_DEFECTO = 50;
    private static final int MAX_TITULO = 150;
    private static final int MAX_TEXTO = 500;

    /**
     * Token del portal dentro de lo escaneado. Admite cualquier separador entre los grupos: un lector USB con el
     * teclado en español escribe otro carácter en lugar del guion.
     */
    private static final Pattern TOKEN = Pattern.compile(
            "([0-9a-f]{8})[^0-9a-f]([0-9a-f]{4})[^0-9a-f]([0-9a-f]{4})[^0-9a-f]([0-9a-f]{4})[^0-9a-f]([0-9a-f]{12})");

    /** La descripción de una cuota admite 20 caracteres: "Multa reunión 30/12" ocupa 19. */
    private static final DateTimeFormatter FORMATO_MULTA = DateTimeFormatter.ofPattern("'Multa reunión 'dd/MM");

    private final ReunionRepository reunionRepository;
    private final ReunionAsistenciaRepository asistenciaRepository;
    private final ReunionMultaRepository multaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CuotaRepository cuotaRepository;

    @Override
    @Transactional
    public ReunionDto programar(ReunionDto dto) {
        double multa = dto.getValorMulta() == null ? 0.0 : dto.getValorMulta();
        int quorum = dto.getPorcentajeQuorum() == null ? QUORUM_POR_DEFECTO : dto.getPorcentajeQuorum();
        if (dto.getFecha() == null) {
            throw new ValidationException("La fecha de la reunión es obligatoria");
        }
        if (!Double.isFinite(multa) || multa < 0) {
            throw new ValidationException("La multa no puede ser negativa");
        }
        if (quorum < 0 || quorum > 99) {
            throw new ValidationException("El porcentaje de quórum debe estar entre 0 y 99");
        }
        Reunion reunion = reunionRepository.save(Reunion.builder()
                .titulo(texto(dto.getTitulo(), MAX_TITULO, "El título"))
                .fecha(dto.getFecha())
                .valorMulta(multa)
                .porcentajeQuorum(quorum)
                .estado(EstadoReunion.PROGRAMADA)
                .creadaPor(usuarioActual())
                .fechaCreacion(LocalDateTime.now())
                .build());
        log.info("Reunión {} programada para {}", reunion.getId(), reunion.getFecha());
        return toDto(reunion);
    }

    @Override
    public Page<ReunionDto> obtenerReuniones(Pageable pageable) {
        return reunionRepository.findAllByOrderByFechaDescIdDesc(pageable).map(this::toDto);
    }

    @Override
    public List<ReunionDto> obtenerPorEstado(EstadoReunion estado) {
        return reunionRepository.findByEstadoOrderByFechaDescIdDesc(estado).stream().map(this::toDto).toList();
    }

    @Override
    public ReunionDto obtenerReunion(Long id) {
        return toDto(buscar(id));
    }

    @Override
    @Transactional
    public ReunionDto abrir(Long id) {
        Reunion reunion = bloquear(id);
        exigirEstado(reunion, EstadoReunion.PROGRAMADA, "Solo se puede abrir una reunión programada");
        reunion.setEstado(EstadoReunion.ABIERTA);
        reunion.setAbiertaPor(usuarioActual());
        reunion.setFechaApertura(LocalDateTime.now());
        log.info("Llamado a lista abierto para la reunión {}", id);
        return toDto(reunionRepository.save(reunion));
    }

    @Override
    @Transactional
    public ReunionDto cerrar(Long id) {
        Reunion reunion = bloquear(id);
        exigirEstado(reunion, EstadoReunion.ABIERTA, "Solo se puede cerrar una reunión abierta");
        List<Usuario> convocados = convocados(reunion);
        reunion.setConvocadosCierre(convocados.size());
        reunion.setAsistentesCierre(contarAsistentes(convocados, asistencias(id)));
        reunion.setEstado(EstadoReunion.CERRADA);
        reunion.setCerradaPor(usuarioActual());
        reunion.setFechaCierre(LocalDateTime.now());
        log.info("Reunión {} cerrada con {} asistentes de {} convocados", id, reunion.getAsistentesCierre(),
                reunion.getConvocadosCierre());
        return toDto(reunionRepository.save(reunion));
    }

    @Override
    @Transactional
    public ReunionDto cancelar(Long id, String motivo) {
        Reunion reunion = bloquear(id);
        exigirSinTerminar(reunion);
        reunion.setMotivoCancelacion(texto(motivo, MAX_TEXTO, "El motivo"));
        reunion.setEstado(EstadoReunion.CANCELADA);
        reunion.setCanceladaPor(usuarioActual());
        reunion.setFechaCancelacion(LocalDateTime.now());
        log.info("Reunión {} cancelada", id);
        return toDto(reunionRepository.save(reunion));
    }

    @Override
    @Transactional
    public ReunionDto liquidar(Long id, boolean confirmarSinQuorum) {
        Reunion reunion = bloquear(id);
        exigirEstado(reunion, EstadoReunion.CERRADA, "Cierre el llamado a lista antes de liquidar la reunión");
        List<ReunionAsistencia> asistencias = asistencias(id);
        long pendientes = contarExcusas(asistencias, EstadoExcusa.PENDIENTE);
        if (pendientes > 0) {
            throw BusinessException.meetingWithPendingExcuses(pendientes);
        }
        if (!confirmarSinQuorum
                && reunion.getAsistentesCierre() < reunion.quorumRequerido(reunion.getConvocadosCierre())) {
            throw BusinessException.meetingWithoutQuorum();
        }

        List<Usuario> inasistentes = inasistentes(reunion, asistencias);
        if (reunion.getValorMulta() > 0) {
            inasistentes.forEach(usuario -> multar(reunion, usuario));
        }
        reunion.setEstado(EstadoReunion.LIQUIDADA);
        reunion.setLiquidadaPor(usuarioActual());
        reunion.setFechaLiquidacion(LocalDateTime.now());
        log.info("Reunión {} liquidada: {} inasistentes, multa {}", id, inasistentes.size(), reunion.getValorMulta());
        return toDto(reunionRepository.save(reunion));
    }

    @Override
    @Transactional
    public RegistroAsistenciaDto registrarPorQr(Long id, String codigo, CanalRegistro canal) {
        Reunion reunion = bloquear(id);
        exigirAbierta(reunion);
        Usuario usuario = usuarioRepository.findByTokenPortal(extraerToken(codigo))
                .orElseThrow(BusinessException::receiptQrNotFound);
        return registrarAsistencia(reunion, usuario, MetodoRegistro.QR, null, canal);
    }

    @Override
    @Transactional
    public RegistroAsistenciaDto registrarManual(Long id, Long usuarioId, String observacion, CanalRegistro canal) {
        Reunion reunion = bloquear(id);
        exigirAbierta(reunion);
        String nota = texto(observacion, MAX_TEXTO, "La observación");
        return registrarAsistencia(reunion, buscarUsuario(usuarioId), MetodoRegistro.MANUAL, nota, canal);
    }

    @Override
    @Transactional
    public AsistenciaDto registrarExcusa(Long id, Long usuarioId, String motivo, CanalRegistro canal) {
        Reunion reunion = bloquear(id);
        exigirSinTerminar(reunion);
        Usuario usuario = buscarUsuario(usuarioId);
        exigirActivo(usuario);
        asistenciaRepository.findByReunionIdAndUsuarioId(id, usuario.getId()).ifPresent(existente -> {
            throw BusinessException.meetingRecordExists(existente.getUsuarioNombre(), existente.isAsistio());
        });
        ReunionAsistencia excusa = nuevoRegistro(reunion, usuario);
        excusa.setTipo(TipoAsistencia.EXCUSA);
        excusa.setEstadoExcusa(EstadoExcusa.PENDIENTE);
        registrar(excusa, MetodoRegistro.MANUAL, texto(motivo, MAX_TEXTO, "El motivo de la excusa"), canal);
        return toDto(asistenciaRepository.save(excusa));
    }

    @Override
    @Transactional
    public AsistenciaDto revisarExcusa(Long id, Long asistenciaId, boolean aprobada, String nota) {
        exigirSinTerminar(bloquear(id));
        ReunionAsistencia excusa = asistenciaRepository.findByIdAndReunionId(asistenciaId, id)
                .filter(registro -> !registro.isAsistio())
                .orElseThrow(() -> BusinessException.excuseNotFound(asistenciaId));
        excusa.setEstadoExcusa(aprobada ? EstadoExcusa.APROBADA : EstadoExcusa.RECHAZADA);
        excusa.setNotaRevision(nota == null || nota.isBlank() ? null : texto(nota, MAX_TEXTO, "La nota"));
        excusa.setRevisadaPor(usuarioActual());
        excusa.setFechaRevision(LocalDateTime.now());
        return toDto(asistenciaRepository.save(excusa));
    }

    @Override
    public List<AsistenciaDto> obtenerAsistencias(Long id) {
        buscar(id);
        return asistencias(id).stream().map(this::toDto).toList();
    }

    @Override
    public List<InasistenteDto> obtenerInasistentes(Long id) {
        Reunion reunion = buscar(id);
        if (reunion.getEstado() == EstadoReunion.LIQUIDADA && reunion.getValorMulta() > 0) {
            return multaRepository.findByReunionIdOrderByUsuarioNombreAscIdAsc(id).stream()
                    .map(multa -> new InasistenteDto(multa.getUsuario().getId(), multa.getUsuarioNombre()))
                    .toList();
        }
        return inasistentes(reunion, asistencias(id)).stream()
                .map(usuario -> new InasistenteDto(usuario.getId(), usuario.getNombreCompleto()))
                .toList();
    }

    private RegistroAsistenciaDto registrarAsistencia(Reunion reunion, Usuario usuario, MetodoRegistro metodo,
                                                      String observacion, CanalRegistro canal) {
        exigirActivo(usuario);
        Optional<ReunionAsistencia> existente =
                asistenciaRepository.findByReunionIdAndUsuarioId(reunion.getId(), usuario.getId());
        if (existente.filter(ReunionAsistencia::isAsistio).isPresent()) {
            return new RegistroAsistenciaDto(true, toDto(existente.get()));
        }
        // Quien había presentado excusa y llegó queda como asistente: la excusa deja de importar
        ReunionAsistencia registro = existente.orElseGet(() -> nuevoRegistro(reunion, usuario));
        registro.setTipo(TipoAsistencia.ASISTIO);
        registro.setEstadoExcusa(null);
        registro.setRevisadaPor(null);
        registro.setFechaRevision(null);
        registro.setNotaRevision(null);
        registrar(registro, metodo, observacion, canal);
        return new RegistroAsistenciaDto(false, toDto(asistenciaRepository.save(registro)));
    }

    private static ReunionAsistencia nuevoRegistro(Reunion reunion, Usuario usuario) {
        return ReunionAsistencia.builder()
                .reunion(reunion)
                .usuario(usuario)
                .usuarioNombre(usuario.getNombreCompleto())
                .build();
    }

    private static void registrar(ReunionAsistencia registro, MetodoRegistro metodo, String observacion,
                                  CanalRegistro canal) {
        registro.setMetodo(metodo);
        registro.setObservacion(observacion);
        registro.setCanal(canal == null ? CanalRegistro.WEB : canal);
        registro.setRegistradaPor(usuarioActual());
        registro.setFechaRegistro(LocalDateTime.now());
    }

    /** La multa es una cuota de un solo pago: la trae la próxima factura del usuario. */
    private void multar(Reunion reunion, Usuario usuario) {
        Cuota cuota = cuotaRepository.save(Cuota.builder()
                .descripcion(reunion.getFecha().format(FORMATO_MULTA))
                .valorTotal(reunion.getValorMulta())
                .valorCuota(reunion.getValorMulta())
                .numeroCuota(1)
                .cuotaActual(0)
                .usuario(usuario)
                .build());
        multaRepository.save(ReunionMulta.builder()
                .reunion(reunion)
                .usuario(usuario)
                .usuarioNombre(usuario.getNombreCompleto())
                .valor(reunion.getValorMulta())
                .cuotaId(cuota.getId())
                .build());
    }

    /** Usuarios activos que ya estaban registrados el día de la reunión: a uno posterior no se le puede multar. */
    private List<Usuario> convocados(Reunion reunion) {
        return usuarioRepository.findByActivoTrueAndFechaInsertLessThanEqualOrderByNombreAscApellidosAsc(
                reunion.getFecha());
    }

    private List<Usuario> inasistentes(Reunion reunion, List<ReunionAsistencia> asistencias) {
        Set<Long> eximidos = asistencias.stream()
                .filter(ReunionAsistencia::eximeDeMulta)
                .map(registro -> registro.getUsuario().getId())
                .collect(Collectors.toSet());
        return convocados(reunion).stream().filter(usuario -> !eximidos.contains(usuario.getId())).toList();
    }

    private static int contarAsistentes(List<Usuario> convocados, List<ReunionAsistencia> asistencias) {
        Set<Long> ids = convocados.stream().map(Usuario::getId).collect(Collectors.toSet());
        return (int) asistencias.stream()
                .filter(ReunionAsistencia::isAsistio)
                .filter(registro -> ids.contains(registro.getUsuario().getId()))
                .count();
    }

    private static long contarExcusas(List<ReunionAsistencia> asistencias, EstadoExcusa estado) {
        return asistencias.stream().filter(registro -> registro.getEstadoExcusa() == estado).count();
    }

    private List<ReunionAsistencia> asistencias(Long id) {
        return asistenciaRepository.findByReunionIdOrderByUsuarioNombreAscIdAsc(id);
    }

    private Reunion buscar(Long id) {
        return reunionRepository.findById(id).orElseThrow(() -> BusinessException.meetingNotFound(id));
    }

    private Reunion bloquear(Long id) {
        return reunionRepository.findByIdParaActualizar(id).orElseThrow(() -> BusinessException.meetingNotFound(id));
    }

    private Usuario buscarUsuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new ValidationException("El usuario es obligatorio");
        }
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> BusinessException.userNotFound(usuarioId));
    }

    private static void exigirActivo(Usuario usuario) {
        if (!usuario.isActivo()) {
            throw BusinessException.userNotActive(usuario.getNombreCompleto());
        }
    }

    private static void exigirAbierta(Reunion reunion) {
        exigirEstado(reunion, EstadoReunion.ABIERTA, "El llamado a lista de esta reunión no está abierto");
    }

    private static void exigirSinTerminar(Reunion reunion) {
        if (reunion.getEstado() == EstadoReunion.LIQUIDADA || reunion.getEstado() == EstadoReunion.CANCELADA) {
            throw BusinessException.invalidMeetingState("La reunión ya fue liquidada o cancelada");
        }
    }

    private static void exigirEstado(Reunion reunion, EstadoReunion estado, String mensaje) {
        if (reunion.getEstado() != estado) {
            throw BusinessException.invalidMeetingState(mensaje);
        }
    }

    private static String extraerToken(String codigo) {
        Matcher matcher = TOKEN.matcher(codigo == null ? "" : codigo.toLowerCase(Locale.ROOT));
        if (!matcher.find()) {
            throw BusinessException.receiptQrNotFound();
        }
        return String.join("-", matcher.group(1), matcher.group(2), matcher.group(3), matcher.group(4),
                matcher.group(5));
    }

    private static String texto(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidationException(campo + " no puede estar en blanco");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new ValidationException(campo + " admite máximo " + maximo + " caracteres");
        }
        return limpio;
    }

    private static String usuarioActual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return autenticacion == null ? null : autenticacion.getName();
    }

    private ReunionDto toDto(Reunion reunion) {
        List<ReunionAsistencia> asistencias = asistencias(reunion.getId());
        int convocados;
        int asistentes;
        if (reunion.getConvocadosCierre() != null) {
            convocados = reunion.getConvocadosCierre();
            asistentes = reunion.getAsistentesCierre();
        } else {
            List<Usuario> usuarios = convocados(reunion);
            convocados = usuarios.size();
            asistentes = contarAsistentes(usuarios, asistencias);
        }
        int requerido = reunion.quorumRequerido(convocados);
        return ReunionDto.builder()
                .id(reunion.getId())
                .titulo(reunion.getTitulo())
                .fecha(reunion.getFecha())
                .valorMulta(reunion.getValorMulta())
                .porcentajeQuorum(reunion.getPorcentajeQuorum())
                .estado(reunion.getEstado().name())
                .creadaPor(reunion.getCreadaPor())
                .fechaApertura(reunion.getFechaApertura())
                .fechaCierre(reunion.getFechaCierre())
                .fechaLiquidacion(reunion.getFechaLiquidacion())
                .motivoCancelacion(reunion.getMotivoCancelacion())
                .convocados(convocados)
                .asistentes(asistentes)
                .quorumRequerido(requerido)
                .hayQuorum(asistentes >= requerido)
                .excusasPendientes((int) contarExcusas(asistencias, EstadoExcusa.PENDIENTE))
                .excusasAprobadas((int) contarExcusas(asistencias, EstadoExcusa.APROBADA))
                .excusasRechazadas((int) contarExcusas(asistencias, EstadoExcusa.RECHAZADA))
                .multados((int) multaRepository.countByReunionId(reunion.getId()))
                .build();
    }

    private AsistenciaDto toDto(ReunionAsistencia registro) {
        return AsistenciaDto.builder()
                .id(registro.getId())
                .usuarioId(registro.getUsuario().getId())
                .usuarioNombre(registro.getUsuarioNombre())
                .tipo(registro.getTipo().name())
                .metodo(registro.getMetodo().name())
                .canal(registro.getCanal().name())
                .observacion(registro.getObservacion())
                .estadoExcusa(registro.getEstadoExcusa() == null ? null : registro.getEstadoExcusa().name())
                .notaRevision(registro.getNotaRevision())
                .registradaPor(registro.getRegistradaPor())
                .fechaRegistro(registro.getFechaRegistro())
                .build();
    }
}
