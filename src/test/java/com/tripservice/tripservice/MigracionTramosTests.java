package com.tripservice.tripservice;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.mysql.MySQLContainer;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * V9 (Fase 3, paso 3c) sobre una base con viajes: en los demás tests corre con las tablas
 * vacías. Usa una base aparte del mismo contenedor, la migra hasta V8, carga un viaje con
 * chofer y otro sin chofer, y aplica V9.
 */
class MigracionTramosTests extends PruebaIntegracion {

    private static final String BASE = "migracion_v9";

    @Autowired
    private MySQLContainer mysql;

    private JdbcTemplate root;
    private JdbcTemplate jdbc;
    private String url;

    @BeforeEach
    void migrarHastaV8ConViajes() {
        root = new JdbcTemplate(new DriverManagerDataSource(mysql.getJdbcUrl(), "root", mysql.getPassword()));
        root.execute("DROP DATABASE IF EXISTS " + BASE);
        root.execute("CREATE DATABASE " + BASE);
        url = mysql.getJdbcUrl().replace("/" + mysql.getDatabaseName(), "/" + BASE);
        jdbc = new JdbcTemplate(new DriverManagerDataSource(url, "root", mysql.getPassword()));
        migrarHasta("8");

        jdbc.execute("INSERT INTO SISTEMA (IDSISTEMA, NOMBRE, ESTADO) VALUES (1, 'AGENCIA 1', TRUE)");
        jdbc.execute("INSERT INTO PERSONAS (NOMBRES, APELLIDOS, DNI, IDSISTEMA) VALUES ('Chofer', 'Uno', '111', 1), ('Pasajero', 'Dos', '222', 1)");
        jdbc.execute("INSERT INTO CHOFERES (PERSONA, SALDO, IDSISTEMA) VALUES (1, 0, 1)");
        jdbc.execute("INSERT INTO CLIENTES (PERSONA, IDSISTEMA) VALUES (2, 1)");
        jdbc.execute("""
                INSERT INTO VIAJES (CHOFER, CLIENTE, CLIENTEPAGADOR, IMPORTE, COMISION, FECHA, HORABUSQUEDA,
                                    FECHAHORACREACION, FECHAHORAACTUALIZACION, IDSISTEMA) VALUES
                (1, 1, 1, 151000, 30200, '2026-06-15', '10:00', NOW(), NOW(), 1),
                (NULL, 1, 1, NULL, NULL, '2026-06-16', '22:30', NOW(), NOW(), 1)""");
        migrarHasta("9");
    }

    @AfterEach
    void borrarLaBase() {
        root.execute("DROP DATABASE IF EXISTS " + BASE);
    }

    private void migrarHasta(String version) {
        Flyway.configure()
                .dataSource(url, "root", mysql.getPassword())
                .locations("classpath:db/migration")
                .target(version)
                .load()
                .migrate();
    }

    @Test
    void elViajeConChoferQuedaConUnTramoConTodo() {
        Map<String, Object> tramo = jdbc.queryForMap("SELECT * FROM TRAMOS WHERE VIAJE = 1");

        assertThat(tramo.get("ORDEN")).isEqualTo(1);
        assertThat(tramo.get("CHOFER")).isEqualTo(1L);
        assertThat((BigDecimal) tramo.get("IMPORTE")).isEqualByComparingTo("151000");
        assertThat((BigDecimal) tramo.get("COMISION")).isEqualByComparingTo("30200");
        assertThat(tramo.get("PAGADO")).isEqualTo(false);
        assertThat(tramo.get("ZONAORIGEN")).isNull();
    }

    @Test
    void elViajeSinChoferQuedaConUnTramoSinChofer() {
        Map<String, Object> tramo = jdbc.queryForMap("SELECT * FROM TRAMOS WHERE VIAJE = 2");

        assertThat(tramo.get("CHOFER")).isNull();
        assertThat(tramo.get("IMPORTE")).isNull();
    }

    @Test
    void elViajeYaNoTieneChofer() {
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND LOWER(TABLE_NAME) = 'viajes' AND COLUMN_NAME = 'CHOFER'""",
                Integer.class)).isZero();
    }
}
