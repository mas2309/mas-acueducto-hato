package com.mas.co.dto;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

/** Una factura del historial del portal. Clase con getters y no record: las JSP (EL 5) no leen records. */
@Value
@Builder
public class PortalFacturaDto {

    Long id;
    String mes;
    Integer anio;
    Integer lecturaAnterior;
    Integer lecturaActual;
    Integer consumo;
    String valorTotal;
    /** EFECTIVO, BANCO, NO_PAGO o VENCIDA. */
    String estado;
    LocalDate fechaPago;

    public boolean isPagada() {
        return "EFECTIVO".equals(estado) || "BANCO".equals(estado);
    }

    public boolean isVencida() {
        return "VENCIDA".equals(estado);
    }
}
