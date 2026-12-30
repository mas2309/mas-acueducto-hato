package com.mas.co.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mas.co.dto.AsistenciaDto;
import com.mas.co.dto.InasistenteDto;
import com.mas.co.dto.RegistroAsistenciaDto;
import com.mas.co.dto.ReunionDto;
import com.mas.co.entity.Cuota;
import com.mas.co.entity.Usuario;
import com.mas.co.entity.enums.CanalRegistro;
import com.mas.co.exception.BusinessException;
import com.mas.co.exception.ValidationException;
import com.mas.co.repository.CuotaRepository;
import com.mas.co.service.ReunionService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:reuniones;MODE=PostgreSQL;INIT=CREATE SCHEMA IF NOT EXISTS acueducto",
      "spring.datasource.driver-class-name=org.h2.Driver",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "spring.jpa.show-sql=false",
      "spring.flyway.enabled=false",
      "spring.sql.init.mode=never"
    })
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ReunionServiceImpl.class)
@DisplayName("ReunionServiceImpl - Llamado a lista, quórum y multas")
class ReunionServiceImplTest {

  private static final LocalDate FECHA = LocalDate.of(2026, 12, 30);

  @Autowired private ReunionService service;
  @Autowired private CuotaRepository cuotaRepository;
  @Autowired private TestEntityManager entityManager;

  private Usuario ana;
  private Usuario beto;
  private Usuario caro;
  private Usuario dora;

  @BeforeEach
  void setUp() {
    ana = usuario("Anaa", FECHA.minusYears(1), true);
    beto = usuario("Beto", FECHA.minusYears(1), true);
    caro = usuario("Caro", FECHA.minusYears(1), true);
    dora = usuario("Dora", FECHA, true);
    // No convocados: uno inactivo y otro que se registró después de la reunión
    usuario("Inactivo", FECHA.minusYears(1), false);
    usuario("Nuevo", FECHA.plusDays(1), true);
  }

  @Test
  @DisplayName("Quórum del 50 %: con 4 convocados se necesitan 3 (mitad más uno)")
  void quorumMitadMasUno() {
    Long id = abierta(20000.0);
    escanear(id, ana);
    escanear(id, beto);

    ReunionDto conDos = service.obtenerReunion(id);
    assertEquals(4, conDos.getConvocados());
    assertEquals(3, conDos.getQuorumRequerido());
    assertFalse(conDos.isHayQuorum());

    escanear(id, caro);
    assertTrue(service.obtenerReunion(id).isHayQuorum());
  }

  @Test
  @DisplayName("El QR sirve como enlace, como token y leído con el teclado en español; repetido no duplica")
  void escaneo() {
    Long id = abierta(0.0);
    String token = ana.getTokenPortal();

    assertFalse(service.registrarPorQr(id, "https://x.co/portal/" + token, CanalRegistro.APP).yaRegistrado());
    assertTrue(service.registrarPorQr(id, token, null).yaRegistrado());
    RegistroAsistenciaDto teclado = service.registrarPorQr(
        id, "httpsÑ--x.co-portal-" + beto.getTokenPortal().replace('-', '\''), null);

    assertEquals(beto.getId(), teclado.asistencia().getUsuarioId());
    assertEquals(2, service.obtenerAsistencias(id).size());
    assertCodigo(BusinessException.RECEIPT_QR_NOT_FOUND, () -> service.registrarPorQr(id, "cualquier cosa", null));
    assertCodigo(BusinessException.RECEIPT_QR_NOT_FOUND,
        () -> service.registrarPorQr(id, "00000000-0000-0000-0000-000000000000", null));
  }

  @Test
  @DisplayName("Liquidar multa solo a los convocados sin asistencia ni excusa aprobada")
  void liquidar() {
    Long id = abierta(20000.0);
    escanear(id, ana);
    service.registrarManual(id, beto.getId(), "Olvidó el recibo", null);
    AsistenciaDto excusaCaro = service.registrarExcusa(id, caro.getId(), "Cita médica", null);
    AsistenciaDto excusaDora = service.registrarExcusa(id, dora.getId(), "Viaje", null);
    service.cerrar(id);

    assertCodigo(BusinessException.MEETING_PENDING_EXCUSES, () -> service.liquidar(id, true));
    service.revisarExcusa(id, excusaCaro.getId(), true, null);
    service.revisarExcusa(id, excusaDora.getId(), false, "Sin soporte");
    // 2 de 4 no es quórum: exige confirmarlo
    assertCodigo(BusinessException.MEETING_WITHOUT_QUORUM, () -> service.liquidar(id, false));
    assertTrue(cuotaRepository.findAll().isEmpty());

    ReunionDto liquidada = service.liquidar(id, true);

    assertEquals("LIQUIDADA", liquidada.getEstado());
    assertEquals(1, liquidada.getMultados());
    assertEquals(List.of(dora.getId()),
        service.obtenerInasistentes(id).stream().map(InasistenteDto::getUsuarioId).toList());
    Cuota multa = cuotaRepository.findByUsuarioIdAndActivoTrueOrderByIdAsc(dora.getId()).get(0);
    assertEquals(1, cuotaRepository.count());
    assertEquals("Multa reunión 30/12", multa.getDescripcion());
    assertEquals(20000.0, multa.getValorCuota());
    assertEquals(1, multa.getNumeroCuota());
    assertEquals(0, multa.getCuotaActual());
    // Repetir la liquidación no cobra dos veces
    assertCodigo(BusinessException.INVALID_MEETING_STATE, () -> service.liquidar(id, true));
    assertEquals(1, cuotaRepository.count());
  }

  @Test
  @DisplayName("Con multa en cero no se cobra nada")
  void liquidarSinMulta() {
    Long id = abierta(null);
    service.cerrar(id);

    assertEquals(0, service.liquidar(id, true).getMultados());
    assertEquals(0, cuotaRepository.count());
  }

  @Test
  @DisplayName("Quien presentó excusa y llega queda como asistente")
  void excusaYLlega() {
    Long id = abierta(0.0);
    service.registrarExcusa(id, ana.getId(), "Trabajo", null);

    assertFalse(escanear(id, ana).yaRegistrado());

    AsistenciaDto registro = service.obtenerAsistencias(id).get(0);
    assertEquals("ASISTIO", registro.getTipo());
    assertEquals(0, service.obtenerReunion(id).getExcusasPendientes());
    assertCodigo(BusinessException.MEETING_RECORD_EXISTS,
        () -> service.registrarExcusa(id, ana.getId(), "Trabajo", null));
  }

  @Test
  @DisplayName("Solo se registra asistencia con el llamado a lista abierto, y el quórum queda fijo al cerrar")
  void estados() {
    Long id = service.programar(reunion(0.0)).getId();
    assertCodigo(BusinessException.INVALID_MEETING_STATE, () -> escanear(id, ana));
    service.abrir(id);
    escanear(id, ana);
    service.cerrar(id);
    assertCodigo(BusinessException.INVALID_MEETING_STATE, () -> escanear(id, beto));
    assertCodigo(BusinessException.INVALID_MEETING_STATE, () -> service.abrir(id));

    usuario("Otro", FECHA.minusDays(1), true);
    assertEquals(4, service.obtenerReunion(id).getConvocados());

    service.cancelar(id, "No fue válida");
    assertCodigo(BusinessException.INVALID_MEETING_STATE, () -> service.liquidar(id, true));
  }

  @Test
  @DisplayName("Valida los datos obligatorios")
  void validaciones() {
    Long id = abierta(0.0);
    assertThrows(ValidationException.class, () -> service.programar(reunion(-1.0)));
    assertThrows(ValidationException.class, () -> service.programar(ReunionDto.builder().titulo("X").build()));
    assertThrows(ValidationException.class, () -> service.registrarManual(id, ana.getId(), " ", null));
  }

  private Long abierta(Double multa) {
    return service.abrir(service.programar(reunion(multa)).getId()).getId();
  }

  private static ReunionDto reunion(Double multa) {
    return ReunionDto.builder().titulo("Asamblea").fecha(FECHA).valorMulta(multa).build();
  }

  private RegistroAsistenciaDto escanear(Long id, Usuario usuario) {
    return service.registrarPorQr(id, usuario.getTokenPortal(), CanalRegistro.APP);
  }

  private static void assertCodigo(String codigo, org.junit.jupiter.api.function.Executable accion) {
    assertEquals(codigo, assertThrows(BusinessException.class, accion).getErrorCode());
  }

  private Usuario usuario(String nombre, LocalDate fechaInsert, boolean activo) {
    return entityManager.persistAndFlush(Usuario.builder()
        .nombre(nombre).apellidos("Prueba").fechaInsert(fechaInsert).activo(activo).build());
  }
}
