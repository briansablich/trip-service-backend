package com.tripservice.tripservice.Config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Configuración de los tokens (D22, D25).
 *
 * @param clave          clave de firma en Base64, de al menos 32 bytes. Sale de la variable
 *                       de entorno {@code JWT_CLAVE}; nunca va en el repositorio.
 * @param duracionAcceso cuánto vale un token de acceso.
 * @param duracionSesion cuánto vale una sesión desde el login; renovar no la extiende.
 */
@ConfigurationProperties("jwt")
public record PropiedadesJwt(
        String clave,
        @DefaultValue("30m") Duration duracionAcceso,
        @DefaultValue("90d") Duration duracionSesion) {
}
