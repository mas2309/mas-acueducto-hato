package com.mas.co.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

/** Lo que ve un usuario en su portal: sus datos básicos y su historial de facturas, de la más reciente a la más antigua. */
@Value
@Builder
public class PortalUsuarioDto {

    Long id;
    String nombreCompleto;
    boolean activo;
    List<PortalFacturaDto> facturas;

    /** @return la factura más reciente; null si aún no tiene */
    public PortalFacturaDto getUltimaFactura() {
        return facturas.isEmpty() ? null : facturas.get(0);
    }
}
