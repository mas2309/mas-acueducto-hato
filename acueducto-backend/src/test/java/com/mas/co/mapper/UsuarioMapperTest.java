package com.mas.co.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.mas.co.config.PortalConfig;
import com.mas.co.entity.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("UsuarioMapper - enlace al portal")
class UsuarioMapperTest {

  private final Usuario usuario = Usuario.builder().id(7L).nombre("Juan").apellidos("Pérez")
      .tokenPortal("3f1c2a9e-6b7d-4c1e-9a2b-1d2e3f4a5b6c").build();

  @Test
  @DisplayName("Arma el enlace al portal con la dirección configurada")
  void armaEnlace() {
    PortalConfig config = new PortalConfig();
    config.setBaseUrl("https://acueducto.massolution.org/portal/");

    assertEquals("https://acueducto.massolution.org/portal/3f1c2a9e-6b7d-4c1e-9a2b-1d2e3f4a5b6c",
        new UsuarioMapper(config).toDto(usuario).getPortalUrl());
  }

  @Test
  @DisplayName("Sin portal configurado el usuario queda sin enlace")
  void sinPortal() {
    assertNull(new UsuarioMapper(new PortalConfig()).toDto(usuario).getPortalUrl());
    assertNull(new UsuarioMapper().toDto(usuario).getPortalUrl());
  }
}
