package com.tripservice.tripservice;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Base de los tests de integración: aplicación completa en un puerto aleatorio y
 * base MySQL en Testcontainers. Todos los tests usan esta misma configuración, así
 * comparten un solo contexto de Spring y un solo contenedor.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfig.class)
public abstract class PruebaIntegracion {
}
