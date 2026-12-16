package com.mas.co.service.impl;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.mas.co.dto.PortalUsuarioDto;
import com.mas.co.entity.Factura;
import com.mas.co.entity.Usuario;
import com.mas.co.repository.FacturaRepository;
import com.mas.co.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests para PortalService")
class PortalServiceTest {

  private static final String TOKEN = "3f1c2a9e-6b7d-4c1e-9a2b-1d2e3f4a5b6c";
  private static final String OTRO_TOKEN = "00000000-0000-4000-8000-000000000000";

  @Mock private UsuarioRepository usuarioRepository;
  @Mock private FacturaRepository facturaRepository;
  @Mock private EstadoFacturaService estadoFacturaService;
  @Mock private FacturaPdfService facturaPdfService;

  @InjectMocks private PortalService portalService;

  private Usuario usuario;

  @BeforeEach
  void setUp() {
    usuario = Usuario.builder().id(7L).nombre("Juan").apellidos("Pérez").activo(true).tokenPortal(TOKEN).build();
  }

  @Test
  @DisplayName("Un token con formato inválido no consulta la base de datos")
  void tokenInvalido() {
    assertTrue(portalService.consultar("1").isEmpty());
    assertTrue(portalService.consultar(null).isEmpty());
    assertTrue(portalService.pdf("../admin", 1L).isEmpty());

    verifyNoInteractions(usuarioRepository, facturaRepository, facturaPdfService);
  }

  @Test
  @DisplayName("Un token que no existe no muestra nada")
  void tokenDesconocido() {
    when(usuarioRepository.findByTokenPortal(OTRO_TOKEN)).thenReturn(Optional.empty());

    assertTrue(portalService.consultar(OTRO_TOKEN).isEmpty());
  }

  @Test
  @DisplayName("Muestra los datos del usuario y su historial, limitado y con el estado de cada factura")
  void consultaHistorial() {
    List<Factura> facturas = IntStream.range(0, PortalService.MAX_FACTURAS + 6)
        .mapToObj(i -> factura(100L + i, usuario)).toList();
    when(usuarioRepository.findByTokenPortal(TOKEN)).thenReturn(Optional.of(usuario));
    when(facturaRepository.findUltimaLecturaPorUsuario(7L)).thenReturn(facturas);
    when(estadoFacturaService.calcularEstado(anyBoolean(), anyBoolean(), anyString(), any())).thenReturn("NO_PAGO");

    PortalUsuarioDto portal = portalService.consultar(TOKEN).orElseThrow();

    assertEquals(7L, portal.getId());
    assertEquals("Juan Pérez", portal.getNombreCompleto());
    assertEquals(PortalService.MAX_FACTURAS, portal.getFacturas().size());
    assertEquals(100L, portal.getUltimaFactura().getId());
    assertEquals("$ 45.000", portal.getUltimaFactura().getValorTotal());
    assertFalse(portal.getUltimaFactura().isPagada());
  }

  @Test
  @DisplayName("Descarga el PDF de una factura del dueño del token")
  void pdfPropio() {
    when(facturaRepository.findById(100L)).thenReturn(Optional.of(factura(100L, usuario)));
    when(facturaPdfService.generarPdf(100L)).thenReturn(new byte[] {1, 2, 3});

    assertArrayEquals(new byte[] {1, 2, 3}, portalService.pdf(TOKEN, 100L).orElseThrow());
  }

  @Test
  @DisplayName("No entrega el PDF de una factura de otro usuario")
  void pdfAjeno() {
    when(facturaRepository.findById(100L)).thenReturn(Optional.of(factura(100L, usuario)));

    assertTrue(portalService.pdf(OTRO_TOKEN, 100L).isEmpty());
    verify(facturaPdfService, never()).generarPdf(any());
  }

  private static Factura factura(Long id, Usuario usuario) {
    return Factura.builder().id(id).usuario(usuario).mes("Enero").anio(2026)
        .lecturaAnterior(100).lecturaActual(120).consumo(20).valorTotal(45000.0).build();
  }
}
