package com.mas.co.service.impl;

import com.mas.co.dto.PortalFacturaDto;
import com.mas.co.dto.PortalUsuarioDto;
import com.mas.co.entity.Factura;
import com.mas.co.repository.FacturaRepository;
import com.mas.co.repository.UsuarioRepository;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Portal del usuario: con el token del QR de su recibo consulta su historial de facturas y las descarga, sin
 * iniciar sesión. El token es lo único que da acceso, así que cada consulta se limita a las facturas de su dueño.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortalService {

    /** Dos años de historial: suficiente para el usuario y la página sigue siendo liviana en un celular. */
    static final int MAX_FACTURAS = 24;

    private static final Pattern FORMATO_TOKEN = Pattern.compile("[0-9a-fA-F-]{36}");

    private final UsuarioRepository usuarioRepository;
    private final FacturaRepository facturaRepository;
    private final EstadoFacturaService estadoFacturaService;
    private final FacturaPdfService facturaPdfService;

    /** @return el portal del usuario dueño del token; vacío si el token no existe */
    public Optional<PortalUsuarioDto> consultar(String token) {
        if (!esTokenValido(token)) {
            return Optional.empty();
        }
        return usuarioRepository.findByTokenPortal(token).map(usuario -> PortalUsuarioDto.builder()
                .id(usuario.getId())
                .nombreCompleto(usuario.getNombreCompleto())
                .activo(usuario.isActivo())
                .facturas(facturaRepository.findUltimaLecturaPorUsuario(usuario.getId()).stream()
                        .limit(MAX_FACTURAS)
                        .map(this::toPortal)
                        .toList())
                .build());
    }

    /** @return el PDF de la factura si pertenece al dueño del token; vacío en otro caso, sin decir si la factura existe */
    public Optional<byte[]> pdf(String token, Long facturaId) {
        if (!esTokenValido(token) || facturaId == null) {
            return Optional.empty();
        }
        return facturaRepository.findById(facturaId)
                .filter(factura -> token.equals(factura.getUsuario().getTokenPortal()))
                .map(factura -> facturaPdfService.generarPdf(factura.getId()));
    }

    private PortalFacturaDto toPortal(Factura factura) {
        return PortalFacturaDto.builder()
                .id(factura.getId())
                .mes(factura.getMes())
                .anio(factura.getAnio())
                .lecturaAnterior(factura.getLecturaAnterior())
                .lecturaActual(factura.getLecturaActual())
                .consumo(factura.getConsumo())
                .valorTotal(formatoPesos(factura.getValorTotal()))
                .estado(estadoFacturaService.calcularEstado(
                        Boolean.TRUE.equals(factura.getPago()), Boolean.TRUE.equals(factura.getPagoBanco()),
                        factura.getMes(), factura.getAnio()))
                .fechaPago(factura.getFechaPago())
                .build();
    }

    private static boolean esTokenValido(String token) {
        return token != null && FORMATO_TOKEN.matcher(token).matches();
    }

    private static String formatoPesos(Double valor) {
        DecimalFormat formato = new DecimalFormat("$ #,##0", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-CO")));
        return formato.format(valor == null ? 0 : valor);
    }
}
