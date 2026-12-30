package com.mas.co.controller;

import com.mas.co.constants.ApiConstants;
import com.mas.co.dto.ApiResponse;
import com.mas.co.dto.AsistenciaDto;
import com.mas.co.dto.InasistenteDto;
import com.mas.co.dto.RegistroAsistenciaDto;
import com.mas.co.dto.ReunionDto;
import com.mas.co.dto.ReunionRequests;
import com.mas.co.entity.enums.EstadoReunion;
import com.mas.co.service.ReunionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API de reuniones y llamado a lista. LECTURA consulta, toma asistencia y registra excusas; el resto es de ESCRITURA. */
@RestController
@RequestMapping(ApiConstants.API_BASE_PATH + "/reuniones")
@RequiredArgsConstructor
@Tag(name = "Reuniones", description = "Llamado a lista por QR, quórum y multas por inasistencia")
public class ReunionController {

    private static final int MAX_LISTADO = 100;

    private final ReunionService reunionService;

    @PostMapping
    @Operation(summary = "Programar una reunión")
    public ResponseEntity<ApiResponse<ReunionDto>> programar(@RequestBody ReunionDto reunionDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(reunionService.programar(reunionDto), "Reunión programada"));
    }

    @GetMapping
    @Operation(summary = "Listar reuniones", description = "Con estado=ABIERTA, las que están tomando asistencia")
    public ResponseEntity<ApiResponse<List<ReunionDto>>> listar(@RequestParam(required = false) EstadoReunion estado) {
        List<ReunionDto> reuniones = estado != null
                ? reunionService.obtenerPorEstado(estado)
                : reunionService.obtenerReuniones(PageRequest.of(0, MAX_LISTADO)).getContent();
        return ResponseEntity.ok(ApiResponse.success(reuniones));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Reunión con su quórum y sus cifras")
    public ResponseEntity<ApiResponse<ReunionDto>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(reunionService.obtenerReunion(id)));
    }

    @PostMapping("/{id}/abrir")
    @Operation(summary = "Abrir el llamado a lista")
    public ResponseEntity<ApiResponse<ReunionDto>> abrir(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(reunionService.abrir(id), "Llamado a lista abierto"));
    }

    @PostMapping("/{id}/cerrar")
    @Operation(summary = "Cerrar el llamado a lista", description = "Guarda el quórum. No se reabre")
    public ResponseEntity<ApiResponse<ReunionDto>> cerrar(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(reunionService.cerrar(id), "Llamado a lista cerrado"));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar la reunión", description = "No genera multas. Solo antes de liquidar")
    public ResponseEntity<ApiResponse<ReunionDto>> cancelar(
            @PathVariable Long id, @Valid @RequestBody ReunionRequests.Cancelacion request) {
        return ResponseEntity.ok(
                ApiResponse.success(reunionService.cancelar(id, request.motivo()), "Reunión cancelada"));
    }

    @PostMapping("/{id}/liquidar")
    @Operation(summary = "Programar las multas de los inasistentes",
            description = "Sin quórum exige confirmarSinQuorum=true")
    public ResponseEntity<ApiResponse<ReunionDto>> liquidar(
            @PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmarSinQuorum) {
        return ResponseEntity.ok(
                ApiResponse.success(reunionService.liquidar(id, confirmarSinQuorum), "Reunión liquidada"));
    }

    @PostMapping("/{id}/asistencias/qr")
    @Operation(summary = "Registrar asistencia con el QR del recibo", description = "Escanear dos veces no duplica")
    public ResponseEntity<ApiResponse<RegistroAsistenciaDto>> registrarPorQr(
            @PathVariable Long id, @Valid @RequestBody ReunionRequests.Escaneo request) {
        return ResponseEntity.ok(
                ApiResponse.success(reunionService.registrarPorQr(id, request.codigo(), request.canal())));
    }

    @PostMapping("/{id}/asistencias/manual")
    @Operation(summary = "Registrar asistencia sin el recibo", description = "Exige una observación")
    public ResponseEntity<ApiResponse<RegistroAsistenciaDto>> registrarManual(
            @PathVariable Long id, @Valid @RequestBody ReunionRequests.AsistenciaManual request) {
        return ResponseEntity.ok(ApiResponse.success(reunionService.registrarManual(
                id, request.usuarioId(), request.observacion(), request.canal())));
    }

    @GetMapping("/{id}/asistencias")
    @Operation(summary = "Asistentes y excusas")
    public ResponseEntity<ApiResponse<List<AsistenciaDto>>> asistencias(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(reunionService.obtenerAsistencias(id)));
    }

    @GetMapping("/{id}/inasistentes")
    @Operation(summary = "Quienes se multarían al liquidar; ya liquidada, los multados")
    public ResponseEntity<ApiResponse<List<InasistenteDto>>> inasistentes(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(reunionService.obtenerInasistentes(id)));
    }

    @PostMapping("/{id}/excusas")
    @Operation(summary = "Registrar una excusa", description = "Queda pendiente de aprobación")
    public ResponseEntity<ApiResponse<AsistenciaDto>> registrarExcusa(
            @PathVariable Long id, @Valid @RequestBody ReunionRequests.Excusa request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                reunionService.registrarExcusa(id, request.usuarioId(), request.motivo(), request.canal()),
                "Excusa registrada"));
    }

    @PostMapping("/{id}/excusas/{asistenciaId}/revision")
    @Operation(summary = "Aprobar o rechazar una excusa")
    public ResponseEntity<ApiResponse<AsistenciaDto>> revisarExcusa(
            @PathVariable Long id, @PathVariable Long asistenciaId,
            @Valid @RequestBody ReunionRequests.RevisionExcusa request) {
        return ResponseEntity.ok(ApiResponse.success(
                reunionService.revisarExcusa(id, asistenciaId, request.aprobada(), request.nota()),
                "Excusa revisada"));
    }
}
