package com.mas.co.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.mas.co.config.TestSecurityConfig;
import com.mas.co.dto.PortalUsuarioDto;
import com.mas.co.security.CustomUserDetailsService;
import com.mas.co.security.JwtService;
import com.mas.co.service.impl.PortalService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PortalController.class)
@Import(TestSecurityConfig.class)
@DisplayName("Portal Controller Tests")
class PortalControllerTest {

  private static final String TOKEN = "3f1c2a9e-6b7d-4c1e-9a2b-1d2e3f4a5b6c";

  @Autowired private MockMvc mockMvc;

  @MockitoBean private PortalService portalService;
  @MockitoBean private JwtService jwtService;
  @MockitoBean private CustomUserDetailsService customUserDetailsService;

  @Test
  @DisplayName("Muestra el portal del usuario sin guardarlo en caché")
  void muestraPortal() throws Exception {
    PortalUsuarioDto portal = PortalUsuarioDto.builder().id(7L).nombreCompleto("Juan Pérez").activo(true)
        .facturas(List.of()).build();
    when(portalService.consultar(TOKEN)).thenReturn(Optional.of(portal));

    mockMvc.perform(get("/portal/" + TOKEN))
        .andExpect(status().isOk())
        .andExpect(view().name("portal/usuario"))
        .andExpect(model().attribute("portal", portal))
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(header().string("X-Robots-Tag", "noindex, nofollow"));
  }

  @Test
  @DisplayName("Un enlace desconocido responde 404")
  void enlaceDesconocido() throws Exception {
    when(portalService.consultar(TOKEN)).thenReturn(Optional.empty());

    mockMvc.perform(get("/portal/" + TOKEN))
        .andExpect(status().isNotFound())
        .andExpect(view().name("portal/no-encontrado"));
  }

  @Test
  @DisplayName("Descarga el PDF de la factura")
  void descargaPdf() throws Exception {
    when(portalService.pdf(TOKEN, 100L)).thenReturn(Optional.of(new byte[] {1, 2, 3}));

    mockMvc.perform(get("/portal/" + TOKEN + "/facturas/100/pdf"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_PDF))
        .andExpect(header().string("Content-Disposition", "attachment; filename=\"Factura_100.pdf\""))
        .andExpect(content().bytes(new byte[] {1, 2, 3}));
  }

  @Test
  @DisplayName("No descarga facturas ajenas o inexistentes")
  void pdfNoEncontrado() throws Exception {
    when(portalService.pdf(TOKEN, 100L)).thenReturn(Optional.empty());

    mockMvc.perform(get("/portal/" + TOKEN + "/facturas/100/pdf")).andExpect(status().isNotFound());
  }
}
