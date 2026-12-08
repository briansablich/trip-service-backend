package com.tripservice.tripservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;

/**
 * Base MySQL descartable para los tests. Reemplaza la conexión de
 * application.properties, así que los tests no tocan la base local.
 * Flyway crea el esquema al levantar el contexto.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {

    @Bean
    @ServiceConnection
    MySQLContainer mysqlContainer() {
        return new MySQLContainer("mysql:8.4")
                // Las entidades usan el esquema tripservicedb.
                .withDatabaseName("tripservicedb")
                // El SQL crea las tablas en mayúsculas y las entidades las piden en
                // minúsculas. Igual que en Windows, se ignoran mayúsculas en los nombres
                // hasta unificarlas (pendiente en docs/pendientes.md).
                .withCommand("--lower-case-table-names=1");
    }
}
