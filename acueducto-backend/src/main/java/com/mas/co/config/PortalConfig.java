package com.mas.co.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** Portal donde cada usuario consulta sus facturas con el enlace del QR de su recibo. */
@Configuration
@ConfigurationProperties(prefix = "acueducto.portal")
@Getter
@Setter
public class PortalConfig {

    /** Dirección pública del portal, p. ej. https://acueducto.massolution.org/portal. Vacía: sin portal ni QR. */
    private String baseUrl = "";

    /** @return el enlace al portal del usuario; null si el portal no está configurado o el usuario no tiene token */
    public String enlacePara(String token) {
        if (baseUrl == null || baseUrl.isBlank() || token == null || token.isBlank()) {
            return null;
        }
        return baseUrl.replaceAll("/+$", "") + "/" + token;
    }
}
