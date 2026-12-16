package com.mas.co.web;

import com.mas.co.service.impl.PortalService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Portal público del usuario, al que lleva el QR del recibo impreso. No pide sesión: el token del enlace es la
 * credencial. Las respuestas no se guardan en caché ni se indexan porque traen datos personales.
 */
@Controller
@RequestMapping("/portal")
@RequiredArgsConstructor
public class PortalController {

    private static final String NO_INDEXAR = "noindex, nofollow";

    private final PortalService portalService;

    @GetMapping("/{token}")
    public String portal(@PathVariable String token, Model model, HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, CacheControl.noStore().getHeaderValue());
        response.setHeader("X-Robots-Tag", NO_INDEXAR);
        return portalService.consultar(token)
                .map(portal -> {
                    model.addAttribute("portal", portal);
                    model.addAttribute("token", token);
                    return "portal/usuario";
                })
                .orElseGet(() -> {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    return "portal/no-encontrado";
                });
    }

    @GetMapping("/{token}/facturas/{facturaId}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable String token, @PathVariable Long facturaId) {
        return portalService.pdf(token, facturaId)
                .map(pdf -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                                .filename("Factura_" + facturaId + ".pdf").build().toString())
                        .cacheControl(CacheControl.noStore())
                        .header("X-Robots-Tag", NO_INDEXAR)
                        .body(pdf))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
