package com.tripservice.tripservice;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Base de los tests de integración: aplicación completa en un puerto aleatorio y
 * base MySQL en Testcontainers. Todos los tests usan esta misma configuración, así
 * comparten un solo contexto de Spring y un solo contenedor.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "jwt.clave=" + PruebaIntegracion.CLAVE_JWT)
@Import(TestcontainersConfig.class)
public abstract class PruebaIntegracion {

    /** Clave de firma solo para los tests (Base64 de 47 bytes); la real sale de JWT_CLAVE. */
    protected static final String CLAVE_JWT = "Y2xhdmUtZGUtZmlybWEtc29sby1wYXJhLXRlc3RzLWRlLXRyaXBzZXJ2aWNlISE=";
}
